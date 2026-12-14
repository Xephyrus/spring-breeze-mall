-- =============================================================================
-- 评价表补子订单维度（Flyway 迁移版，幂等）
--
-- 背景
--   breeze_member_evaluation 只有 order_no（订单号），没有 order_item_sn（子订单编号）。
--   而评价的唯一单位是「子订单」：一个订单买三件商品，应该有三条评价、每条对应一个子订单。
--   缺这一列导致：
--     1) 数据库无法约束「一个子订单只能评一次」，只能靠代码里
--        order_item.comment_status 的条件更新保护（见 SECURITY-ADVISORIES §6.10）；
--     2) 按子订单查评价、退款时按子订单找评价都得靠 order_no + goods_id + sku_id 反推。
--   本迁移补列 + 回填 + 加唯一索引。
--
-- 三步
--   1) 加列 order_item_sn（可空：历史数据里无法唯一匹配的保持 NULL）
--   2) 回填：按 order_no + goods_id + sku_id 反查 breeze_order_item，
--      只有能唯一定位到一个子订单时才回填（避免把一个订单里同款多规格的错配）
--   3) 加唯一索引 uk_member_evaluation_order_item_sn
--      （MySQL 唯一索引允许多个 NULL，所以历史未回填的行不会互相冲突）
--
-- 关于重复数据
--   如果历史数据里同一子订单已被评价多次（第五/六节修掉的那个并发问题可能留下这种数据），
--   唯一索引加不上去，迁移会 SIGNAL 45000 并报出重复组数。先跑
--   backend/DB/2026-12-05-unique-business-keys-audit.sql 里 2.7 的查询定位，
--   人工确认保留哪一条（其余标记关闭或删除）后重跑。
-- =============================================================================

-- 临时存储过程：列不存在时才加。迁移结束会 DROP。
DROP PROCEDURE IF EXISTS `breeze_flyway_add_column`;

DELIMITER $$
CREATE PROCEDURE `breeze_flyway_add_column`(
  IN p_table VARCHAR(64),
  IN p_column VARCHAR(64),
  IN p_definition VARCHAR(255)
)
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = p_table
      AND column_name = p_column
  ) THEN
    SET @ddl = CONCAT('ALTER TABLE `', p_table, '` ADD COLUMN `', p_column, '` ', p_definition);
    PREPARE stmt FROM @ddl;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END IF;
END$$
DELIMITER ;

-- 临时存储过程：唯一索引不存在且无重复数据时才创建（与 V13 同一套写法）。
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

-- 第一步：加列
CALL breeze_flyway_add_column('breeze_member_evaluation', 'order_item_sn',
        "varchar(255) NULL COMMENT '子订单编号（评价的唯一单位）'");

-- 第二步：回填
--   只用「能唯一定位到一个子订单」的映射：同订单同商品同规格出现多个子订单时跳过，
--   宁可留空也不猜（留空的行不会被唯一索引约束，但新评价都会带上正确的子订单号）。
DROP TEMPORARY TABLE IF EXISTS `tmp_eval_order_item_backfill`;
CREATE TEMPORARY TABLE `tmp_eval_order_item_backfill` (
  eval_id BIGINT NOT NULL PRIMARY KEY,
  order_item_sn VARCHAR(255) NOT NULL
);

INSERT INTO `tmp_eval_order_item_backfill` (eval_id, order_item_sn)
SELECT e.id, MIN(i.sn)
FROM breeze_member_evaluation e
JOIN breeze_order_item i
  ON i.order_sn = e.order_no
 AND i.goods_id = e.goods_id
 AND i.sku_id = e.sku_id
WHERE e.order_item_sn IS NULL
GROUP BY e.id
HAVING COUNT(DISTINCT i.sn) = 1;

UPDATE breeze_member_evaluation e
JOIN `tmp_eval_order_item_backfill` t ON t.eval_id = e.id
SET e.order_item_sn = t.order_item_sn
WHERE e.order_item_sn IS NULL;

DROP TEMPORARY TABLE IF EXISTS `tmp_eval_order_item_backfill`;

-- 第三步：唯一索引。一个子订单只能有一条评价。
CALL breeze_flyway_add_unique_index('breeze_member_evaluation', 'uk_member_evaluation_order_item_sn',
        '`order_item_sn`', '`order_item_sn` IS NOT NULL');

DROP PROCEDURE IF EXISTS `breeze_flyway_add_column`;
DROP PROCEDURE IF EXISTS `breeze_flyway_add_unique_index`;
