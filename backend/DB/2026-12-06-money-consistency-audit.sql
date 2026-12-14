-- =============================================================================
-- 资金一致性审计（只读）
--
-- 用途
--   并发/幂等修完之后，真正的兜底是「钱和数据能对上」。这个脚本把最容易出错、
--   也最容易人工核对的不变量写成查询，发布前或有资金投诉时跑一遍。
--
-- 怎么跑
--   mysql -u<user> -p --default-character-set=utf8mb4 --table <DB> \
--     < backend/DB/2026-12-06-money-consistency-audit.sql
--
-- 判读
--   · 1.1 ~ 1.7 是「硬不变量」：返回任何一行都说明数据已经不一致，需要人工核对处理；
--   · 2.1 ~ 2.3 是「对账参考」：返回差额，用于和渠道账单/结算单人工比对，不一定是错误。
--
-- 说明
--   钱包余额与流水不能直接对账：`breeze_wallet_log.money` 有符号，但「提现冻结/解冻」
--   写入的流水和余额变动共用 service_type=WALLET_WITHDRAWAL，仅凭日志无法分离
--   可用余额与冻结余额，所以这里只检查「负余额」这种明确错误，不做余额=流水汇总。
-- =============================================================================

-- -----------------------------------------------------------------------------
-- 一、硬不变量
-- -----------------------------------------------------------------------------

-- 1.1 支付状态与订单状态矛盾：已支付却还是待支付
SELECT '1.1 已支付但订单仍待支付' AS check_name, o.sn, o.order_status, o.pay_status, o.payment_time
FROM breeze_order o
WHERE o.pay_status = 'PAID' AND o.order_status = 'UNPAID'
ORDER BY o.payment_time DESC
LIMIT 200;

-- 1.2 已支付订单没有入账流水（店铺流水 PAY）：支付成功但没有记账
SELECT '1.2 已支付无入账流水' AS check_name, o.sn, o.pay_status, o.flow_price, o.payment_time
FROM breeze_order o
WHERE o.pay_status = 'PAID'
  AND NOT EXISTS (
    SELECT 1 FROM breeze_store_flow f WHERE f.order_sn = o.sn AND f.flow_type = 'PAY'
  )
ORDER BY o.payment_time DESC
LIMIT 200;

-- 1.3 已支付订单没有订单明细：金额无法分摊
SELECT '1.3 已支付无明细' AS check_name, o.sn, o.pay_status, o.flow_price
FROM breeze_order o
WHERE o.pay_status = 'PAID'
  AND NOT EXISTS (SELECT 1 FROM breeze_order_item i WHERE i.order_sn = o.sn)
LIMIT 200;

-- 1.4 售后单条退款金额超过明细可退金额
SELECT '1.4 单条售后超退' AS check_name, a.sn, a.order_item_sn, a.actual_refund_price, i.flow_price, a.service_status
FROM breeze_after_sale a
JOIN breeze_order_item i ON i.sn = a.order_item_sn
WHERE a.actual_refund_price IS NOT NULL
  AND a.actual_refund_price > i.flow_price
ORDER BY a.actual_refund_price DESC
LIMIT 200;

-- 1.5 同一子订单累计退款超过明细金额
SELECT '1.5 子订单累计超退' AS check_name, a.order_item_sn,
       SUM(a.actual_refund_price) AS refund_total, i.flow_price, COUNT(*) AS after_sale_count
FROM breeze_after_sale a
JOIN breeze_order_item i ON i.sn = a.order_item_sn
WHERE a.actual_refund_price IS NOT NULL
  AND a.service_status NOT IN ('REFUSE', 'BUYER_CANCEL', 'SELLER_TERMINATION')
GROUP BY a.order_item_sn, i.flow_price
HAVING SUM(a.actual_refund_price) > i.flow_price + 0.001
ORDER BY refund_total DESC
LIMIT 200;

-- 1.6 会员钱包负余额（可用/冻结都不允许为负）
SELECT '1.6 钱包负余额' AS check_name, w.member_id, w.member_name, w.member_wallet, w.member_frozen_wallet
FROM breeze_member_wallet w
WHERE w.member_wallet < 0 OR w.member_frozen_wallet < 0
LIMIT 200;

-- 1.7 分销钱包负数，或「可提现 + 冻结」超过累计收益（收益超发）
SELECT '1.7 分销钱包异常' AS check_name, d.id, d.member_id, d.can_rebate, d.commission_frozen, d.rebate_total
FROM breeze_distribution d
WHERE d.can_rebate < 0
   OR d.commission_frozen < 0
   OR IFNULL(d.can_rebate, 0) + IFNULL(d.commission_frozen, 0) > IFNULL(d.rebate_total, 0) + 0.001
LIMIT 200;

-- 1.8 礼品卡余额越界（小于 0 或超过面值）
SELECT '1.8 礼品卡余额越界' AS check_name, c.id, c.card_no, c.status, c.balance, c.face_value, c.member_id
FROM breeze_gift_card_cash_credential c
WHERE IFNULL(c.balance, 0) < 0
   OR (c.face_value IS NOT NULL AND IFNULL(c.balance, 0) > c.face_value + 0.001)
LIMIT 200;

-- 1.9 退款流水金额超过订单实付金额
SELECT '1.9 退款超订单实付' AS check_name, r.order_sn, SUM(r.total_amount) AS refund_total, o.flow_price
FROM breeze_refund_log r
JOIN breeze_order o ON o.sn = r.order_sn
GROUP BY r.order_sn, o.flow_price
HAVING SUM(r.total_amount) > o.flow_price + 0.001
ORDER BY refund_total DESC
LIMIT 200;

-- -----------------------------------------------------------------------------
-- 二、对账参考（有差额正常，用于和渠道账单/结算单比对）
-- -----------------------------------------------------------------------------

-- 2.1 订单实付 vs 入账流水合计（差额通常来自分摊规则，仅作对账参考）
SELECT o.sn, o.flow_price,
       IFNULL(SUM(f.final_price), 0) AS pay_flow_total,
       GREATEST(o.flow_price - IFNULL(SUM(f.final_price), 0), 0) AS diff
FROM breeze_order o
LEFT JOIN breeze_store_flow f ON f.order_sn = o.sn AND f.flow_type = 'PAY'
WHERE o.pay_status = 'PAID'
GROUP BY o.sn, o.flow_price
HAVING ABS(o.flow_price - IFNULL(SUM(f.final_price), 0)) > 0.01
ORDER BY diff DESC
LIMIT 200;

-- 2.2 同一店铺同一周期存在多张结算单（V13 唯一索引应已阻止；这里验证历史数据）
SELECT store_id, start_time, COUNT(*) AS bill_count,
       GROUP_CONCAT(sn ORDER BY create_time) AS bill_sns,
       GROUP_CONCAT(bill_price ORDER BY create_time) AS bill_prices
FROM breeze_bill
WHERE store_id IS NOT NULL AND start_time IS NOT NULL
GROUP BY store_id, start_time
HAVING COUNT(*) > 1
LIMIT 200;

-- 2.3 退款日志已成功但对应售后仍未完成（异步通知与状态机不同步）
SELECT r.order_sn, r.after_sale_no, r.total_amount, r.is_refund,
       a.service_status, a.actual_refund_price
FROM breeze_refund_log r
LEFT JOIN breeze_after_sale a ON a.sn = r.after_sale_no
WHERE r.is_refund = b'1'
  AND (a.sn IS NULL OR a.service_status NOT IN ('COMPLETE'))
ORDER BY r.create_time DESC
LIMIT 200;
