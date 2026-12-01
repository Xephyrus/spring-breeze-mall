/**
 * 预约服务 — 商家端 HTTP 封装
 *
 * Base Path：/store/appointment/*（axios 已带 /store 前缀）
 */
import {
  getRequest,
  postRequest,
  putRequest,
  deleteRequest,
  postRequestWithNoForm,
  putRequestWithNoForm,
} from "@/libs/axios";
import type { Query } from "@/types/api";

import type { VoRow } from "@/types/vo/common";
/** 店铺预约通用配置 */
export const getAppointmentSettings = () => getRequest<VoRow>("/appointment/settings");
export const saveAppointmentSettings = (params: Query) =>
  putRequest<null>("/appointment/settings", params);

/** 到店服务设置 */
export const getInStoreSettings = () => getRequest<VoRow>("/appointment/settings/in-store");
export const saveInStoreSettings = (params: Query) =>
  putRequestWithNoForm<null>("/appointment/settings/in-store", params);

/** 上门服务设置 */
export const getOnSiteSettings = () => getRequest<VoRow>("/appointment/settings/on-site");
export const saveOnSiteSettings = (params: Query) =>
  putRequestWithNoForm<null>("/appointment/settings/on-site", params);

/** 服务人员 §14 */
export const getServiceStaffPage = (params: Query) =>
  getRequest<VoRow>("/appointment/service-staff", params);
export const createServiceStaff = (params: Query) =>
  postRequestWithNoForm<null>("/appointment/service-staff", params);
export const updateServiceStaff = (id: string | number, params: Query) =>
  postRequestWithNoForm<null>("/appointment/service-staff", { ...params, id });
export const updateServiceStaffStatus = (id: string | number, status: string | number) =>
  putRequest<null>(`/appointment/service-staff/${id}/status`, { status });
export const deleteServiceStaff = (id: string | number) =>
  deleteRequest<null>(`/appointment/service-staff/${id}`);

/** 工单管理 §15 */
export const getWorkOrderPage = (params: Query) =>
  getRequest<VoRow>("/appointment/work-orders", params);
export const getWorkOrderStatusCounts = () =>
  getRequest<VoRow>("/appointment/work-orders/status-counts");
export const claimWorkOrder = (id: string | number) =>
  postRequest<null>(`/appointment/work-orders/${id}/claim`);
export const reassignWorkOrder = (id: string | number, params: Query) =>
  postRequestWithNoForm<null>(`/appointment/work-orders/${id}/reassign`, params);
export const endWorkOrderService = (id: string | number) =>
  postRequest<null>(`/appointment/work-orders/${id}/end-service`);

/** 预约核销 §17 */
export const getEnabledServiceStaff = <T = VoRow>() =>
  getRequest<T[]>("/appointment/service-staff/enabled");
export const getAppointmentVerificationByOrderSn = <T = VoRow>(orderSn: string | number) =>
  getRequest<T>(`/appointment/verification/order-by-sn/${orderSn}`);
export const getAppointmentOrderByCode = (code: string | number) =>
  getRequest<VoRow>(`/appointment/verification/order/${code}`);
export const verifyAppointmentCode = <T = VoRow>(params: Query) =>
  postRequestWithNoForm<T>("/appointment/verification/verify", params);

/** 服务月历 §16 */
export const getServiceCalendarMonth = (month: Query) =>
  getRequest<VoRow>("/appointment/calendar", { month });
export const getServiceCalendarDay = (params: Query) =>
  getRequest<VoRow>("/appointment/calendar/day", params);

/** 预约单列表 §24 */
export const getAppointmentBookPage = (params: Query) =>
  getRequest<VoRow>("/appointment/books", params);
