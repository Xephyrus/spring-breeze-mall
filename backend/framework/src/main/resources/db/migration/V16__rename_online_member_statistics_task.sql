-- 统一 `OnlineMemberStatistics` 为 `XxxExecute` 风格（V15 的补充）。
--
-- 背景：`breeze_timed_task` 其余任务 id 与执行器类名一致且都以 `Execute` 结尾，
-- 只有在线会员统计是 `OnlineMemberStatistics`（类名同样缺后缀）。
-- 本次把执行器类重命名为 `OnlineMemberStatisticsExecute`，Spring 默认 bean 名随之变为
-- `onlineMemberStatisticsExecute`，因此 `bean_name` 必须同步，否则调度找不到 Bean。
--
-- 幂等：`WHERE id = '旧值'` 只命中旧数据。

UPDATE `breeze_timed_task`
SET `id` = 'OnlineMemberStatisticsExecute', `bean_name` = 'onlineMemberStatisticsExecute'
WHERE `id` = 'OnlineMemberStatistics';

-- 同步管理端任务列表设置里的 id 副本
UPDATE `breeze_setting`
SET `setting_value` = REPLACE(`setting_value`, '"OnlineMemberStatistics"', '"OnlineMemberStatisticsExecute"')
WHERE `id` = 'TIMED_TASK_SETTING';
