-- 拼团/砍价：列名去拼音（PINTUAN -> GROUP_BUY，KANJIA -> BARGAIN）
--
-- 表名已在 V6 改过，这里用新表名。列名同时是 Jackson 的 JSON 字段名来源，
-- 所以本迁移必须与后端实体字段、前端读取同批上线（本项目未上线，不保留别名）。

ALTER TABLE breeze_group_buy RENAME COLUMN pintuan_rule TO group_buy_rule;

ALTER TABLE breeze_bargain_activity RENAME COLUMN kanjia_activity_goods_id TO bargain_activity_goods_id;

ALTER TABLE breeze_bargain_activity_log
    RENAME COLUMN kanjia_activity_id TO bargain_activity_id,
    RENAME COLUMN kanjia_price TO bargain_price,
    RENAME COLUMN kanjia_member_id TO bargain_member_id,
    RENAME COLUMN kanjia_member_name TO bargain_member_name,
    RENAME COLUMN kanjia_member_face TO bargain_member_face;

ALTER TABLE breeze_bill
    RENAME COLUMN kanjia_settlement_price TO bargain_settlement_price,
    RENAME COLUMN kanjia_refund_settlement_price TO bargain_refund_settlement_price;

ALTER TABLE breeze_store_flow RENAME COLUMN kanjia_settlement_price TO bargain_settlement_price;

-- 校验：以下查询应返回 0 行
-- SELECT table_name, column_name FROM information_schema.columns
--  WHERE table_schema = DATABASE()
--    AND (column_name LIKE 'kanjia%' OR column_name LIKE 'pintuan%');
