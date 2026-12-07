import { managerApiUrl, getRequest, postRequest, putRequestWithNoForm } from "@/libs/axios";
import type { Id } from "@/types/api";
import type { ApiResult, PathResponse } from "@spring-breeze/shared/contracts/helpers";
import type { paths } from "@spring-breeze/shared/contracts/manager";

type Paths = paths;

/** 定时任务列表（后端返回 TimedTaskVO 数组） */
type TimedTaskListBody = PathResponse<Paths, "/manager/setting/timed-task", "get">;

// 获取定时任务列表
export const getTimedTaskList = () => {
  return getRequest<ApiResult<TimedTaskListBody>>(`${managerApiUrl}/manager/setting/timed-task`);
};

// 修改定时任务（Cron表达式、启用/暂停状态）
export const updateTimedTask = (params?: Record<string, unknown>) => {
  return putRequestWithNoForm(`${managerApiUrl}/manager/setting/timed-task`, params);
};

// 手动触发定时任务
export const triggerTimedTask = (taskId: Id) => {
  return postRequest(`${managerApiUrl}/manager/setting/timed-task/trigger/${taskId}`);
};
