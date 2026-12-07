/**
 * 运营端预约服务 API
 *
 * 响应类型从后端契约（`docs/openapi/manager.json` 生成的类型）推导，
 * 后端改字段/改包裹层会在 `typecheck` 阶段报错。
 */
import { getRequest, postRequestWithNoForm, putRequestWithNoForm } from "@/libs/axios";
import type { ApiResult, PathResponse } from "@spring-breeze/shared/contracts/helpers";
import type { paths } from "@spring-breeze/shared/contracts/manager";

type Paths = paths;

type WorkOrderPageBody = PathResponse<Paths, "/manager/appointment/work-orders", "get">;
type OrderSettingBody = PathResponse<Paths, "/manager/appointment/settings", "get">;
type OrderDetailBody = PathResponse<Paths, "/manager/appointment/orders/{orderSn}", "get">;

export const getManagerWorkOrderPage = (params?: Record<string, unknown>) =>
  getRequest<ApiResult<WorkOrderPageBody>>("/appointment/work-orders", params);

export const getAppointmentOrderSettings = () =>
  getRequest<ApiResult<OrderSettingBody>>("/appointment/settings");

export const saveAppointmentOrderSettings = (params?: Record<string, unknown>) =>
  putRequestWithNoForm("/appointment/settings", params);

export const platformRefund = (orderSn: string | number, params?: Record<string, unknown>) =>
  postRequestWithNoForm(`/appointment/orders/${orderSn}/platform-refund`, params);

export const noShowRefund = (orderSn: string | number, params?: Record<string, unknown>) =>
  postRequestWithNoForm(`/appointment/orders/${orderSn}/no-show-refund`, params);

export const getAppointmentOrderDetail = (orderSn: string) =>
  getRequest<ApiResult<OrderDetailBody>>(`/appointment/orders/${orderSn}`);
