-- 拼团/砍价枚举值改名：PINTUAN -> GROUP_BUY，KANJIA -> BARGAIN
--
-- 背景：这三个枚举（PromotionTypeEnum / CartTypeEnum / OrderPromotionTypeEnum）的名字
-- 会落库（订单促销类型、装修页 JSON 的 promotionsType/type），改名必须同步存量数据。
--
-- 注意：breeze_order 上的列名是 order_promotion_type（不是 promotion_type）；
--       历史错误写法会导致 Unknown column 并使 Flyway 记一条 success=0，后续启动全挂。

-- 1. 订单促销类型
UPDATE breeze_order
SET order_promotion_type = 'GROUP_BUY'
WHERE order_promotion_type = 'PINTUAN';

UPDATE breeze_order
SET order_promotion_type = 'BARGAIN'
WHERE order_promotion_type = 'KANJIA';

-- 2. 订单行促销类型
UPDATE breeze_order_item
SET promotion_type = 'GROUP_BUY'
WHERE promotion_type = 'PINTUAN';

UPDATE breeze_order_item
SET promotion_type = 'BARGAIN'
WHERE promotion_type = 'KANJIA';

-- 3. 促销商品工具类型
UPDATE breeze_promotion_goods
SET promotion_type = 'GROUP_BUY'
WHERE promotion_type = 'PINTUAN';

UPDATE breeze_promotion_goods
SET promotion_type = 'BARGAIN'
WHERE promotion_type = 'KANJIA';

-- 4. 店铺流水上的订单促销类型（若有）
UPDATE breeze_store_flow
SET order_promotion_type = 'GROUP_BUY'
WHERE order_promotion_type = 'PINTUAN';

UPDATE breeze_store_flow
SET order_promotion_type = 'BARGAIN'
WHERE order_promotion_type = 'KANJIA';

-- 5. 装修页 JSON（breeze_page_data.page_data 存整页 JSON，里面有 "promotionsType": "PINTUAN"）
UPDATE breeze_page_data
SET page_data = REPLACE(page_data, '"PINTUAN"', '"GROUP_BUY"')
WHERE page_data LIKE '%"PINTUAN"%';

UPDATE breeze_page_data
SET page_data = REPLACE(page_data, '"KANJIA"', '"BARGAIN"')
WHERE page_data LIKE '%"KANJIA"%';

-- 校验（手工）：
-- SELECT COUNT(*) FROM breeze_order WHERE order_promotion_type IN ('PINTUAN', 'KANJIA');
-- SELECT COUNT(*) FROM breeze_order_item WHERE promotion_type IN ('PINTUAN', 'KANJIA');
-- SELECT COUNT(*) FROM breeze_promotion_goods WHERE promotion_type IN ('PINTUAN', 'KANJIA');
-- SELECT COUNT(*) FROM breeze_page_data WHERE page_data LIKE '%"PINTUAN"%' OR page_data LIKE '%"KANJIA"%';
