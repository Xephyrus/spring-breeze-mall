-- 统一定时任务主键命名风格为大驼峰（PascalCase）。
--
-- 背景：`breeze_timed_task.id` 是任务标识，其余 17 条已经是 `CancelOrderTaskExecute` 这样的类名风格，
-- 只有 6 条订单任务是 `ORDER_AUTO_COMPLETE` 这类大写下划线，命名风格不统一。
-- 同一批 id 在 `breeze_setting`（TIMED_TASK_SETTING，管理端任务列表）里也有一份副本，必须同步。
--
-- 幂等：`WHERE id = '旧值'` 只命中旧数据，重复执行不会报错、也不会改到新数据。

UPDATE `breeze_timed_task` SET `id` = 'OrderAutoCompleteExecute' WHERE `id` = 'ORDER_AUTO_COMPLETE';
UPDATE `breeze_timed_task` SET `id` = 'OrderAutoEvaluateExecute' WHERE `id` = 'ORDER_AUTO_EVALUATE';
UPDATE `breeze_timed_task` SET `id` = 'OrderCloseAfterSaleExecute' WHERE `id` = 'ORDER_CLOSE_AFTER_SALE';
UPDATE `breeze_timed_task` SET `id` = 'OrderCloseComplaintExecute' WHERE `id` = 'ORDER_CLOSE_COMPLAINT';
UPDATE `breeze_timed_task` SET `id` = 'OrderCreateBillExecute' WHERE `id` = 'ORDER_CREATE_BILL';
UPDATE `breeze_timed_task` SET `id` = 'OrderProfitSharingExecute' WHERE `id` = 'ORDER_PROFIT_SHARING';

-- 同步管理端任务列表设置里的 id 副本（JSON 数组，只替换 id 字段的字面量）
UPDATE `breeze_setting`
SET `setting_value` = REPLACE(`setting_value`, '"ORDER_AUTO_COMPLETE"', '"OrderAutoCompleteExecute"')
WHERE `id` = 'TIMED_TASK_SETTING';

UPDATE `breeze_setting`
SET `setting_value` = REPLACE(`setting_value`, '"ORDER_AUTO_EVALUATE"', '"OrderAutoEvaluateExecute"')
WHERE `id` = 'TIMED_TASK_SETTING';

UPDATE `breeze_setting`
SET `setting_value` = REPLACE(`setting_value`, '"ORDER_CLOSE_AFTER_SALE"', '"OrderCloseAfterSaleExecute"')
WHERE `id` = 'TIMED_TASK_SETTING';

UPDATE `breeze_setting`
SET `setting_value` = REPLACE(`setting_value`, '"ORDER_CLOSE_COMPLAINT"', '"OrderCloseComplaintExecute"')
WHERE `id` = 'TIMED_TASK_SETTING';

UPDATE `breeze_setting`
SET `setting_value` = REPLACE(`setting_value`, '"ORDER_CREATE_BILL"', '"OrderCreateBillExecute"')
WHERE `id` = 'TIMED_TASK_SETTING';

UPDATE `breeze_setting`
SET `setting_value` = REPLACE(`setting_value`, '"ORDER_PROFIT_SHARING"', '"OrderProfitSharingExecute"')
WHERE `id` = 'TIMED_TASK_SETTING';
