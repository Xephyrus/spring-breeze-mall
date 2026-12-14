-- =============================================================================
-- 热表二级索引（Flyway 迁移版，幂等）
--
-- 来源：backend/DB/2026-11-30-index-hot-tables.sql
-- 背景：下列表只有主键、没有二级索引，而查询/关联几乎都按这些外键型字段过滤，
--       数据量一上来就是全表扫描。
--
-- 为什么不用 ALTER TABLE ... ADD INDEX 直接写：
--   MySQL 的 ADD INDEX 不支持 IF NOT EXISTS，重复执行会报 Duplicate key name。
--   作为 Flyway 迁移，它必须对「新库（无索引）」和「已经手工跑过旧脚本的库（有索引）」
--   两种状态都安全，否则升级时应用会起不来。所以这里用 information_schema 查重 +
--   动态 SQL 的方式加索引，重复执行为空操作。
--
-- 索引命名统一 idx_<表简称>_<列名>，便于后续对照。
-- =============================================================================

-- 临时存储过程：索引不存在时才创建。
-- 迁移结束会 DROP，不在库里留对象。
--
-- 首次执行时 Flyway 会打一行 WARN：
--   DB: PROCEDURE breeze.breeze_flyway_add_index does not exist (Error Code: 1305)
-- 这是 MySQL 对「DROP PROCEDURE IF EXISTS 但过程本来就不存在」的正常告警，不是失败。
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

-- 分类：按父级查子分类（左侧类目树、分类页）
CALL breeze_flyway_add_index('breeze_category', 'idx_category_parent_id', '`parent_id`');

-- 商品 SKU：按商品查规格（商品详情）、按店铺查商品（店铺页/商家端）
CALL breeze_flyway_add_index('breeze_goods_sku', 'idx_goods_sku_goods_id', '`goods_id`');
CALL breeze_flyway_add_index('breeze_goods_sku', 'idx_goods_sku_store_id', '`store_id`');

-- 商品相册：按商品查图（商品详情、装修选品）
CALL breeze_flyway_add_index('breeze_goods_gallery', 'idx_goods_gallery_goods_id', '`goods_id`');

-- 商品收藏：按会员查收藏列表、按 sku 统计收藏数
CALL breeze_flyway_add_index('breeze_goods_collection', 'idx_goods_collection_member_id', '`member_id`');
CALL breeze_flyway_add_index('breeze_goods_collection', 'idx_goods_collection_sku_id', '`sku_id`');

-- 文章：按分类列文章（帮助中心/公告）
-- breeze_article 是 COMPACT 行格式 + utf8mb4，索引键上限 767 字节；category_id 是
-- varchar(255)=1020 字节，因此用前缀索引（等值查询用得到，且体积更小）。
CALL breeze_flyway_add_index('breeze_article', 'idx_article_category_id', '`category_id`(191)');

-- 菜单：按父级查子菜单（管理端动态路由、商家端菜单）
CALL breeze_flyway_add_index('breeze_menu', 'idx_menu_parent_id', '`parent_id`');

-- 商家菜单授权：按角色 / 店铺 / 菜单查授权（登录后加载菜单必查）
CALL breeze_flyway_add_index('breeze_store_menu_role', 'idx_store_menu_role_role_id', '`role_id`');
CALL breeze_flyway_add_index('breeze_store_menu_role', 'idx_store_menu_role_store_id', '`store_id`');
CALL breeze_flyway_add_index('breeze_store_menu_role', 'idx_store_menu_role_menu_id', '`menu_id`');

-- 站内消息：按店铺 / 消息 / 状态查（商家端消息列表）
CALL breeze_flyway_add_index('breeze_store_message', 'idx_store_message_store_id', '`store_id`');
CALL breeze_flyway_add_index('breeze_store_message', 'idx_store_message_message_id', '`message_id`');

DROP PROCEDURE IF EXISTS `breeze_flyway_add_index`;
