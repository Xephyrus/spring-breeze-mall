-- 2026-11-30 热表二级索引补丁
--
-- 背景：下列表只有主键，没有二级索引；而查询/关联几乎都按这些外键型字段做过滤，
-- 数据量一上来就是全表扫描（当前 breeze_category 已有 919 行，商品/订单上去后更明显）。
--
-- 约定：
--   * 索引命名 idx_<表简称>_<列名>，便于后续对照；
--   * 只在确认该列会被 where / join / order by 使用时才加（避免写多读少的表多付维护成本）；
--   * 幂等：MySQL 的 ADD INDEX 不支持 IF NOT EXISTS，本文件按「一次执行」设计，
--     重复执行会报 Duplicate key name —— 先执行 SHOW INDEX 确认即可跳过。
--
-- 执行：mysql -h127.0.0.1 -uroot -p -D breeze < backend/DB/2026-11-30-index-hot-tables.sql

-- 分类：按父级查子分类（左侧类目树、分类页）
ALTER TABLE `breeze_category` ADD INDEX `idx_category_parent_id` (`parent_id`);

-- 商品 SKU：按商品查规格（商品详情）、按店铺查商品（店铺页/商家端）
ALTER TABLE `breeze_goods_sku` ADD INDEX `idx_goods_sku_goods_id` (`goods_id`),
                          ADD INDEX `idx_goods_sku_store_id` (`store_id`);

-- 商品相册：按商品查图（商品详情、装修选品）
ALTER TABLE `breeze_goods_gallery` ADD INDEX `idx_goods_gallery_goods_id` (`goods_id`);

-- 商品收藏：按会员查收藏列表、按 sku 统计收藏数
ALTER TABLE `breeze_goods_collection` ADD INDEX `idx_goods_collection_member_id` (`member_id`),
                                   ADD INDEX `idx_goods_collection_sku_id` (`sku_id`);

-- 文章：按分类列文章（帮助中心/公告）
-- breeze_article 是 COMPACT 行格式 + utf8mb4，索引键上限 767 字节；category_id 是 varchar(255)=1020 字节，
-- 因此用前缀索引（等值查询用得到，且体积更小）。
-- 顺带记一笔：这张表的行格式是历史遗留（其余表都是 DYNAMIC），后续可单独 ALTER 成 DYNAMIC。
ALTER TABLE `breeze_article` ADD INDEX `idx_article_category_id` (`category_id`(191));

-- 菜单：按父级查子菜单（管理端动态路由、商家端菜单）
ALTER TABLE `breeze_menu` ADD INDEX `idx_menu_parent_id` (`parent_id`);

-- 商家菜单授权：按角色 / 店铺 / 菜单查授权（登录后加载菜单必查）
ALTER TABLE `breeze_store_menu_role` ADD INDEX `idx_store_menu_role_role_id` (`role_id`),
                                  ADD INDEX `idx_store_menu_role_store_id` (`store_id`),
                                  ADD INDEX `idx_store_menu_role_menu_id` (`menu_id`);

-- 站内消息：按店铺 / 消息 / 状态查（商家端消息列表）
ALTER TABLE `breeze_store_message` ADD INDEX `idx_store_message_store_id` (`store_id`),
                                ADD INDEX `idx_store_message_message_id` (`message_id`);
