-- 拼团/砍价枚举值改名：PINTUAN -> GROUP_BUY，KANJIA -> BARGAIN
--
-- 背景：这三个枚举（PromotionTypeEnum / CartTypeEnum / OrderPromotionTypeEnum）的名字
-- 会落库（订单促销类型、装修页 JSON 的 promotionsType/type），改名必须同步存量数据。
-- 迁移后残量必须为 0，见文件末尾的校验。

-- 1. 订单促销类型
UPDATE li_order SET promotion_type = 'GROUP_BUY' WHERE promotion_type = 'PINTUAN';
UPDATE li_order SET promotion_type = 'BARGAIN' WHERE promotion_type = 'KANJIA';

-- 2. 装修页 JSON（li_page_data.page_data 存整页 JSON，里面有 "promotionsType": "PINTUAN"）
UPDATE li_page_data
SET page_data = REPLACE(page_data, '"PINTUAN"', '"GROUP_BUY"')
WHERE page_data LIKE '%"PINTUAN"%';

UPDATE li_page_data
SET page_data = REPLACE(page_data, '"KANJIA"', '"BARGAIN"')
WHERE page_data LIKE '%"KANJIA"%';

-- 3. 迁移校验：下面两条在有残留时会返回非 0 行，需人工确认后再上线
-- SELECT COUNT(*) AS legacy_order FROM li_order WHERE promotion_type IN ('PINTUAN', 'KANJIA');
-- SELECT COUNT(*) AS legacy_page  FROM li_page_data WHERE page_data LIKE '%"PINTUAN"%' OR page_data LIKE '%"KANJIA"%';
