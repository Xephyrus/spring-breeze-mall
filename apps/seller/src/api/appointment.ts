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

/** 店铺预约通用配置 */
export const getAppointmentSettings = () => getRequest<unknown>("/appointment/settings");

export const saveAppointmentSettings = (params: Query) =>
  putRequest<null>("/appointment/settings", params);

/** 到店服务设置 */
export const getInStoreSettings = () => getRequest<unknown>("/appointment/settings/in-store");

export const saveInStoreSettings = (params: Query) =>
  putRequestWithNoForm<null>("/appointment/settings/in-store", params);

/** 上门服务设置 */
export const getOnSiteSettings = () => getRequest<unknown>("/appointment/settings/on-site");

export const saveOnSiteSettings = (params: Query) =>
  putRequestWithNoForm<null>("/appointment/settings/on-site", params);

/** 服务人员 §14 */
export const getServiceStaffPage = (params: Query) =>
  getRequest<unknown>("/appointment/service-staff", params);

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
  getRequest<unknown>("/appointment/work-orders", params);

export const getWorkOrderStatusCounts = () =>
  getRequest<unknown>("/appointment/work-orders/status-counts");

export const claimWorkOrder = (id: string | number) =>
  postRequest<null>(`/appointment/work-orders/${id}/claim`);

export const reassignWorkOrder = (id: string | number, params: Query) =>
  postRequestWithNoForm<null>(`/appointment/work-orders/${id}/reassign`, params);

export const endWorkOrderService = (id: string | number) =>
  postRequest<null>(`/appointment/work-orders/${id}/end-service`);

/** 预约核销 §17 */
export const getEnabledServiceStaff = <T = unknown>() =>
  getRequest<T[]>("/appointment/service-staff/enabled");

export const getAppointmentVerificationByOrderSn = <T = unknown>(orderSn: string | number) =>
  getRequest<T>(`/appointment/verification/order-by-sn/${orderSn}`);

export const getAppointmentOrderByCode = (code: string | number) =>
  getRequest<unknown>(`/appointment/verification/order/${code}`);

export const verifyAppointmentCode = <T = unknown>(params: Query) =>
  postRequestWithNoForm<T>("/appointment/verification/verify", params);

/** 服务月历 §16 */
export const getServiceCalendarMonth = (month: Query) =>
  getRequest<unknown>("/appointment/calendar", { month });

export const getServiceCalendarDay = (params: Query) =>
  getRequest<unknown>("/appointment/calendar/day", params);

/** 预约单列表 §24 */
export const getAppointmentBookPage = (params: Query) =>
  getRequest<unknown>("/appointment/books", params);
