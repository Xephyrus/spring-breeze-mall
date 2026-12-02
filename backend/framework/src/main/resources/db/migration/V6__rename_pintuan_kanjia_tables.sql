-- 拼团/砍价：表名去拼音（PINTUAN -> GROUP_BUY，KANJIA -> BARGAIN）
--
-- 只改表名；列名与实体字段留给下一切片（列名改会同时影响 JSON 字段，需要前后端同批）。
-- V1__baseline_schema.sql 不改：Flyway 校验和必须与历史迁移一致，存量改动用本迁移表达。

RENAME TABLE li_pintuan TO li_group_buy;
RENAME TABLE li_kanjia_activity TO li_bargain_activity;
RENAME TABLE li_kanjia_activity_goods TO li_bargain_activity_goods;
RENAME TABLE li_kanjia_activity_log TO li_bargain_activity_log;

-- 校验：下面查询应返回 0 行（旧表名已不存在）
-- SELECT table_name FROM information_schema.tables
--  WHERE table_schema = DATABASE()
--    AND table_name IN ('li_pintuan','li_kanjia_activity','li_kanjia_activity_goods','li_kanjia_activity_log');
