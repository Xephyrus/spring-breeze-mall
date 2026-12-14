-- 把 `breeze_order.deliver_status` 收敛为「非空 + 有默认值」。
--
-- 背景：这一列从不参与 SQL 查询（只在 Java 侧做按钮权限与文案展示），但它是
-- `varchar(255) NULL DEFAULT NULL`，历史行/导入行可能为 NULL，导致：
--   1. `OrderDetailVO.getDeliverStatusValue()` 返回空串；
--   2. `AllowOperation` 里「能否改收件人 / 能否发货」全部为 false，商家看不到按钮。
--
-- 本次只做两件事：回填 NULL → 加默认值。不改值域，也不合并 `order_status`（评估见
-- docs/order-status-transitions.md §八）。
--
-- 回填规则：
--   * 物理发货流程的订单（order_type = NORMAL 且 delivery_method = LOGISTICS）：
--     deliver_status 与 order_status 在同一值域，按 order_status 回填（越界则用 UNDELIVERED）；
--   * 其余订单（虚拟、预约、卡券、自提）：deliver_status 无业务含义，统一 UNDELIVERED。
--
-- 幂等：只更新 `deliver_status IS NULL` 的行。

UPDATE `breeze_order`
SET `deliver_status` = CASE
        WHEN `order_type` = 'NORMAL'
             AND `delivery_method` = 'LOGISTICS'
             AND `order_status` IN ('UNDELIVERED', 'PARTS_DELIVERED', 'DELIVERED')
            THEN `order_status`
        ELSE 'UNDELIVERED'
    END
WHERE `deliver_status` IS NULL;

ALTER TABLE `breeze_order`
    MODIFY COLUMN `deliver_status` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci
        NOT NULL DEFAULT 'UNDELIVERED' COMMENT '货运状态';
