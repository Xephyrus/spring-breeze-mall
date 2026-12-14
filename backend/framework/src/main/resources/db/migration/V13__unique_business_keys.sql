-- =============================================================================
-- 业务唯一键约束（Flyway 迁移版，幂等）
--
-- 背景
--   这轮并发审计修掉的问题里，绝大多数是「读 → 判断 → 无条件写」。
--   代码层已经补了条件更新 / 行锁 / 分布式锁，但根因是这些业务键在数据库层
--   根本没有唯一约束，所以任何漏网路径都会静默写出重复行：
--     * breeze_bill 同一店铺同一结算周期可能生成两张结算单（= 结算两次）；
--     * breeze_order / breeze_order_item / breeze_trade / breeze_after_sale / breeze_recharge 的 sn
--       只靠雪花 ID 保证唯一，没有数据库兜底；
--     * breeze_member_evaluation 缺 order_item_sn 列，无法用唯一索引约束「一单一评」，
--       所以评价重复只能靠代码里的 comment_status 条件更新保护（见 6.10）。
--
-- 为什么用存储过程
--   MySQL 的 ADD INDEX 不支持 IF NOT EXISTS，重复执行会报 Duplicate key name。
--   迁移必须对「新库」和「已经手工跑过的库」都安全，所以用 information_schema
--   查重 + 动态 SQL。和 V3__index_hot_tables.sql 同一套做法。
--
-- 遇到重复数据时迁移会失败（SIGNAL 45000）
--   这是有意的：业务键重复意味着数据已经错了，唯一索引加不上去。
--   先执行 backend/DB/2026-12-05-unique-business-keys-audit.sql 定位重复行，
--   按里面的说明清理后重跑迁移。不要为了「让迁移过去」而删掉这段检查。
-- =============================================================================

-- 临时存储过程：唯一索引不存在且无重复数据时才创建。
-- 迁移结束会 DROP，不在库里留对象。
DROP PROCEDURE IF EXISTS `breeze_flyway_add_unique_index`;

DELIMITER $$
CREATE PROCEDURE `breeze_flyway_add_unique_index`(
  IN p_table VARCHAR(64),
  IN p_index VARCHAR(64),
  IN p_columns VARCHAR(255),
  IN p_not_null VARCHAR(255)
)
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = p_table
      AND index_name = p_index
  ) THEN
    -- 先确认没有重复数据（只统计业务键非空的组合：MySQL 唯一索引允许多个 NULL）
    SET @dup_sql = CONCAT(
      'SELECT COUNT(*) INTO @dup_groups FROM (SELECT 1 FROM `', p_table,
      '` WHERE ', p_not_null, ' GROUP BY ', p_columns, ' HAVING COUNT(*) > 1) d'
    );
    PREPARE dup_stmt FROM @dup_sql;
    EXECUTE dup_stmt;
    DEALLOCATE PREPARE dup_stmt;

    IF @dup_groups > 0 THEN
      SET @msg = CONCAT('唯一索引创建失败：', p_table, ' 有 ', @dup_groups, ' 组重复数据，请先清理（见 DB 审计脚本）');
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = @msg;
    END IF;

    SET @ddl = CONCAT('ALTER TABLE `', p_table, '` ADD UNIQUE INDEX `', p_index, '` (', p_columns, ')');
    PREPARE stmt FROM @ddl;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END IF;
END$$
DELIMITER ;

-- 普通（非唯一）索引：给「按业务键查列表」的查询补索引，同样幂等。
DROP PROCEDURE IF EXISTS `breeze_flyway_add_index`;

DELIMITER $$
CREATE PROCEDURE `breeze_flyway_add_index`(
  IN p_table VARCHAR(64),
  IN p_index VARCHAR(64),
  IN p_columns VARCHAR(255)
)
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = p_table
      AND index_name = p_index
  ) THEN
    SET @ddl = CONCAT('ALTER TABLE `', p_table, '` ADD INDEX `', p_index, '` (', p_columns, ')');
    PREPARE stmt FROM @ddl;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END IF;
END$$
DELIMITER ;

-- -----------------------------------------------------------------------------
-- 一、业务单号唯一
-- 这些 sn 在代码里都用 getBySn / selectOne 读取，重复会让查询直接抛 TooManyResults，
-- 更常见的是重复入账（同一单被结算/退款两次）。
-- -----------------------------------------------------------------------------

-- 订单号：breeze_order.sn（varchar(255) utf8mb3，768 字节，Dynamic 行格式下可用全列索引）
CALL breeze_flyway_add_unique_index('breeze_order', 'uk_order_sn', '`sn`', '`sn` IS NOT NULL');

-- 子订单号：状态流转、库存回退、评价都按它定位
CALL breeze_flyway_add_unique_index('breeze_order_item', 'uk_order_item_sn', '`sn`', '`sn` IS NOT NULL');

-- 交易号：payTrade / 支付回调按它定位整笔交易
CALL breeze_flyway_add_unique_index('breeze_trade', 'uk_trade_sn', '`sn`', '`sn` IS NOT NULL');

-- 售后单号：审核、退款、冲回都按它定位
CALL breeze_flyway_add_unique_index('breeze_after_sale', 'uk_after_sale_sn', '`sn`', '`sn` IS NOT NULL');

-- 充值单号：paySuccess 按它定位并加余额
CALL breeze_flyway_add_unique_index('breeze_recharge', 'uk_recharge_sn', '`recharge_sn`', '`recharge_sn` IS NOT NULL');

-- 结算周期：同一店铺 + 同一周期起点只能有一张结算单（本次重复结算问题的根因）
CALL breeze_flyway_add_unique_index('breeze_bill', 'uk_bill_store_start', '`store_id`, `start_time`',
        '`store_id` IS NOT NULL AND `start_time` IS NOT NULL');

-- -----------------------------------------------------------------------------
-- 二、查询索引（非唯一）
-- 都是「先查后写」里被频繁执行、但表上没有二级索引的查询条件。
-- -----------------------------------------------------------------------------

-- 礼包领取标记：按「活动 + 会员」查是否领过（每次领取都会查，活动页高频）
CALL breeze_flyway_add_index('breeze_member_coupon_sign', 'idx_member_coupon_sign_activity_member',
        '`coupon_activity_id`, `member_id`');

-- 评价：按订单查评价列表；按会员查「我的评价」
CALL breeze_flyway_add_index('breeze_member_evaluation', 'idx_member_evaluation_order_no', '`order_no`');
CALL breeze_flyway_add_index('breeze_member_evaluation', 'idx_member_evaluation_member_id', '`member_id`');

-- 售后：按子订单查售后记录（退款/冲回按 order_item_sn 找）
CALL breeze_flyway_add_index('breeze_after_sale', 'idx_after_sale_order_item_sn', '`order_item_sn`');

-- 充值：按会员查充值记录
CALL breeze_flyway_add_index('breeze_recharge', 'idx_recharge_member_id', '`member_id`');

DROP PROCEDURE IF EXISTS `breeze_flyway_add_unique_index`;
DROP PROCEDURE IF EXISTS `breeze_flyway_add_index`;
