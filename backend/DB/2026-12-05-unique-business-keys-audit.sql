-- =============================================================================
-- 上线前检查：业务唯一键是否已经有重复数据
--
-- 用途
--   V13__unique_business_keys.sql 会在这些业务键上加唯一索引。如果线上库已有重复行，
--   迁移会失败（SIGNAL 45000）并给出表名与重复组数。
--   本脚本是只读的：在发布前跑一遍，确认全部「0 组重复」再上线。
--
-- 怎么跑
--   把 $DB 换成目标库名后：
--     mysql -u<user> -p --default-character-set=utf8mb4 <DB> \
--       < backend/DB/2026-12-05-unique-business-keys-audit.sql
--   或直接复制下面的 SELECT 到客户端逐条执行。
--
-- 出现重复怎么办
--   1) 先用对应的「定位重复行」查询看清楚是谁、什么时候写进来的；
--   2) 按业务含义合并/作废，**不要**直接删数据（订单、结算单、售后都有关联流水）；
--   3) 清理后重跑本脚本，直到所有检查返回 0；
--   4) 再启动应用，Flyway 会补上唯一索引。
--
--   如果迁移已经失败过一次，flyway_schema_history 里会留一条 success=0 的记录，
--   清理完数据后先删掉它再重启：
--     DELETE FROM flyway_schema_history WHERE version = '13' AND success = 0;
-- =============================================================================

-- -----------------------------------------------------------------------------
-- 一、汇总视图：所有业务键的重复组数（期望全部为 0）
-- -----------------------------------------------------------------------------
SELECT 'breeze_order.sn' AS business_key,
       COUNT(*) - COUNT(DISTINCT sn) AS dup_rows,
       (SELECT COUNT(*) FROM (SELECT 1 FROM breeze_order WHERE sn IS NOT NULL GROUP BY sn HAVING COUNT(*) > 1) d) AS dup_groups
FROM breeze_order
UNION ALL
SELECT 'breeze_order_item.sn', COUNT(*) - COUNT(DISTINCT sn),
       (SELECT COUNT(*) FROM (SELECT 1 FROM breeze_order_item WHERE sn IS NOT NULL GROUP BY sn HAVING COUNT(*) > 1) d)
FROM breeze_order_item
UNION ALL
SELECT 'breeze_trade.sn', COUNT(*) - COUNT(DISTINCT sn),
       (SELECT COUNT(*) FROM (SELECT 1 FROM breeze_trade WHERE sn IS NOT NULL GROUP BY sn HAVING COUNT(*) > 1) d)
FROM breeze_trade
UNION ALL
SELECT 'breeze_after_sale.sn', COUNT(*) - COUNT(DISTINCT sn),
       (SELECT COUNT(*) FROM (SELECT 1 FROM breeze_after_sale WHERE sn IS NOT NULL GROUP BY sn HAVING COUNT(*) > 1) d)
FROM breeze_after_sale
UNION ALL
SELECT 'breeze_recharge.recharge_sn', COUNT(*) - COUNT(DISTINCT recharge_sn),
       (SELECT COUNT(*) FROM (SELECT 1 FROM breeze_recharge WHERE recharge_sn IS NOT NULL GROUP BY recharge_sn HAVING COUNT(*) > 1) d)
FROM breeze_recharge
UNION ALL
SELECT 'breeze_bill(store_id,start_time)', COUNT(*) - COUNT(DISTINCT CONCAT(store_id, '|', start_time)),
       (SELECT COUNT(*) FROM (
          SELECT 1 FROM breeze_bill
          WHERE store_id IS NOT NULL AND start_time IS NOT NULL
          GROUP BY store_id, start_time HAVING COUNT(*) > 1) d)
FROM breeze_bill;

-- -----------------------------------------------------------------------------
-- 二、定位重复行（哪条检查不为 0 就跑哪一条）
-- -----------------------------------------------------------------------------

-- 2.1 订单号重复：同一 sn 有多条订单，getBySn 会抛 TooManyResults，支付回调可能记两次
SELECT sn, COUNT(*) AS rows_cnt, GROUP_CONCAT(id ORDER BY create_time) AS ids,
       GROUP_CONCAT(order_status ORDER BY create_time) AS statuses,
       MIN(create_time) AS first_time, MAX(create_time) AS last_time
FROM breeze_order
WHERE sn IS NOT NULL
GROUP BY sn HAVING COUNT(*) > 1
ORDER BY rows_cnt DESC;

-- 2.2 子订单号重复：库存回退、评价、售后定位都会错乱
SELECT sn, COUNT(*) AS rows_cnt, GROUP_CONCAT(id ORDER BY create_time) AS ids,
       GROUP_CONCAT(order_sn ORDER BY create_time) AS order_sns
FROM breeze_order_item
WHERE sn IS NOT NULL
GROUP BY sn HAVING COUNT(*) > 1
ORDER BY rows_cnt DESC;

-- 2.3 交易号重复：整笔交易可能被支付两次
SELECT sn, COUNT(*) AS rows_cnt, GROUP_CONCAT(id ORDER BY create_time) AS ids,
       GROUP_CONCAT(pay_status ORDER BY create_time) AS pay_statuses
FROM breeze_trade
WHERE sn IS NOT NULL
GROUP BY sn HAVING COUNT(*) > 1
ORDER BY rows_cnt DESC;

-- 2.4 售后单号重复：退款可能被发起两次
SELECT sn, COUNT(*) AS rows_cnt, GROUP_CONCAT(id ORDER BY create_time) AS ids,
       GROUP_CONCAT(service_status ORDER BY create_time) AS service_statuses,
       GROUP_CONCAT(actual_refund_price ORDER BY create_time) AS refund_prices
FROM breeze_after_sale
WHERE sn IS NOT NULL
GROUP BY sn HAVING COUNT(*) > 1
ORDER BY rows_cnt DESC;

-- 2.5 充值单号重复：余额可能被加两次
SELECT recharge_sn, COUNT(*) AS rows_cnt, GROUP_CONCAT(id ORDER BY create_time) AS ids,
       GROUP_CONCAT(pay_status ORDER BY create_time) AS pay_statuses,
       GROUP_CONCAT(recharge_money ORDER BY create_time) AS amounts
FROM breeze_recharge
WHERE recharge_sn IS NOT NULL
GROUP BY recharge_sn HAVING COUNT(*) > 1
ORDER BY rows_cnt DESC;

-- 2.6 结算单重复：同一店铺同一周期出现多张结算单 —— 等于给商家结算多次，最高优先级
SELECT store_id, start_time, end_time,
       COUNT(*) AS rows_cnt,
       GROUP_CONCAT(id ORDER BY create_time) AS ids,
       GROUP_CONCAT(bill_status ORDER BY create_time) AS statuses,
       GROUP_CONCAT(bill_price ORDER BY create_time) AS bill_prices,
       GROUP_CONCAT(sn ORDER BY create_time) AS bill_sns
FROM breeze_bill
WHERE store_id IS NOT NULL AND start_time IS NOT NULL
GROUP BY store_id, start_time
HAVING COUNT(*) > 1
ORDER BY rows_cnt DESC;

-- 2.7 同一子订单被评价多次（V14 会给 order_item_sn 加唯一索引，有重复会加不上去）
--     注意：V14 之后 breeze_member_evaluation 才有 order_item_sn 列，所以这里按
--     「订单 + 商品 + 规格」聚合（这正是 V14 回填时用来定位子订单的键）。
--     如果 V14 已经执行过，可以把 goods_id/sku_id 换成 order_item_sn 再查一遍。
SELECT e.order_no, e.goods_id, e.sku_id,
       COUNT(*) AS rows_cnt,
       GROUP_CONCAT(e.id ORDER BY e.create_time) AS eval_ids,
       GROUP_CONCAT(e.member_id ORDER BY e.create_time) AS member_ids,
       GROUP_CONCAT(e.grade ORDER BY e.create_time) AS grades,
       MIN(e.create_time) AS first_time, MAX(e.create_time) AS last_time
FROM breeze_member_evaluation e
GROUP BY e.order_no, e.goods_id, e.sku_id
HAVING COUNT(*) > 1
ORDER BY rows_cnt DESC;

-- -----------------------------------------------------------------------------
-- 三、索引是否已经存在（迁移执行后自检，期望 7 个业务唯一键都在）
-- -----------------------------------------------------------------------------
SELECT expected.table_name, expected.index_name,
       CASE WHEN s.index_name IS NULL THEN '缺失' ELSE '已存在' END AS status,
       s.non_unique
FROM (
  SELECT 'breeze_order' AS table_name, 'uk_order_sn' AS index_name
  UNION ALL SELECT 'breeze_order_item', 'uk_order_item_sn'
  UNION ALL SELECT 'breeze_trade', 'uk_trade_sn'
  UNION ALL SELECT 'breeze_after_sale', 'uk_after_sale_sn'
  UNION ALL SELECT 'breeze_recharge', 'uk_recharge_sn'
  UNION ALL SELECT 'breeze_bill', 'uk_bill_store_start'
  UNION ALL SELECT 'breeze_member_evaluation', 'uk_member_evaluation_order_item_sn'
) expected
LEFT JOIN information_schema.statistics s
  ON s.table_schema = DATABASE()
 AND s.table_name = expected.table_name
 AND s.index_name = expected.index_name
GROUP BY expected.table_name, expected.index_name, s.index_name, s.non_unique
ORDER BY expected.table_name;
