// 统一请求路径前缀在libs/axios.js中修改
import {
  getRequest,
  postRequest,
  putRequest,
  deleteRequest,
  postRequestWithNoForm,
} from "@/libs/axios";
import type { Query } from "@/types/api";

import type { PageRows } from "@/types/vo/common";
// 下载待发货的订单列表
export const verificationCode = (verificationCode: Query) => {
  return getRequest<unknown>(`/order/order/getOrderByVerificationCode/${verificationCode}`);
};

// 下载待发货的订单列表
export const downLoadDeliverExcel = (params: Query) => {
  return getRequest<Blob>(`/order/order/downLoadDeliverExcel`, params, "blob");
};
// 导出待发货订单
export const queryExportOrder = (params: Query) => {
  return getRequest<unknown>(`/order/order/queryExportOrder`, params);
};

/** 电子面单返回（快递鸟/快递100 返回 printTemplate + logisticCode；顺丰流程带 url/token） */
export interface FaceSheetResult {
  printTemplate?: string;
  logisticCode?: string;
  url?: string;
  token?: string;
  [key: string]: unknown;
}

//获取电子面单
export const getOrderFaceSheet = (orderSn: string | number, params: Query) => {
  return postRequest<FaceSheetResult>(`/order/order/${orderSn}/createElectronicsFaceSheet`, params);
};

// 上传待发货的订单列表
export const uploadDeliverExcel = (params: Query) => {
  return postRequestWithNoForm<null>(`/order/order/batchDeliver`, params);
};

// 获取普通订单列表
export const getOrderList = (params: Query) => {
  return getRequest<unknown>(`/order/order`, params);
};

//  导出订单列表
export const exportOrder = (params: Query) => {
  return getRequest<Blob>(`/order/order/queryExportOrder`, params, "blob");
};

// 获取普通订单详细信息
export const getOrderDetail = <T = unknown>(sn: string | number) => {
  return getRequest<T>(`/order/order/${sn}`);
};

// 订单付款
export const orderPay = (sn: Query) => {
  return postRequest<null>(`/order/order/${sn}/pay`);
};

// 修改订单备注
export const modifyOrderRemark = (sn: string | number, params: Query) => {
  return putRequest<null>(`/order/order/${sn}/sellerRemark`, params);
};

// 取消订单
export const cancelOrder = (sn: Query, params: Query) => {
  return postRequest<null>(`/order/order/${sn}/cancel`, params);
};

// 修改收货地址
export const editOrderConsignee = (sn: string | number, params: Query) => {
  return postRequest<null>(`/order/order/update/${sn}/consignee`, params);
};
//获取投诉列表
export const getComplainPage = (params: Query) => {
  return getRequest<unknown>(`/order/complain`, params);
};

export const getOrderComplain = getComplainPage;

//获取投诉详情
export const getComplainDetail = (id: string | number) => {
  return getRequest<unknown>(`/order/complain/${id}`);
};

export const getOrderComplainDetail = getComplainDetail;

//添加交易投诉对话
export const addOrderComplaint = (params: Query) => {
  return postRequest<null>(`/order/complain/communication`, params);
};

export const addOrderCommunication = addOrderComplaint;

// 更新投诉状态
export const storeComplain = (params: Query) => {
  return putRequest<null>(`/order/complain/status`, params);
};

// 仲裁完成投诉
export const orderComplete = (id: string | number, params: Query) => {
  return putRequest<null>(`/order/complain/complete/${id}`, params);
};

//商家申诉
export const appeal = (params: Query) => {
  return putRequest<null>(`/order/complain/appeal`, params);
};

//获取订单日志
export const getOrderLog = (sn: Query, params: Query) => {
  return getRequest<unknown>(`/orderLog/${sn}`, params);
};

// 订单发货（整单 / 拆单 / 无需配送）
export const orderFulfill = (orderSn: string | number, params: Query) => {
  return postRequest<null>(`/order/order/${orderSn}/fulfill`, params, {
    "Content-type": "application/json",
  });
};

// 订单发货
export const orderShunFengDelivery = (sn: Query) => {
  return postRequest<null>(`/order/order/${sn}/shunfeng/delivery`);
};

// 获取商家选中的物流公司
export const getLogisticsChecked = <T = unknown>() => {
  return getRequest<T[]>(`/other/logistics/getChecked`);
};

// 订单核验
export const orderTake = (sn: string | number, verificationCode: string | number) => {
  return putRequest<null>(`/order/order/take/${sn}/${verificationCode}`);
};

export const previewVerification = (code: string | number) => {
  return getRequest<unknown>(`/order/order/verification/preview`, { code });
};

export const confirmVerification = (code: string | number) => {
  return postRequestWithNoForm<null>(`/order/order/verification/confirm`, { code });
};

export const getVerificationRecords = (params: Query) => {
  return getRequest<unknown>(`/order/order/verification/records`, params);
};

// 售后服务单
export const afterSaleOrderPage = (params: Query) => {
  return getRequest<unknown>(`/order/afterSale/page`, params);
};

export const getAfterSaleOrderPage = afterSaleOrderPage;

// 售后服务单详情
export const afterSaleOrderDetail = (sn: string | number) => {
  return getRequest<unknown>(`/order/afterSale/${sn}`);
};

export const getAfterSaleOrderDetail = afterSaleOrderDetail;

// 获取售后原因分页列表
export const getAfterSaleReasonPage = (params: Query) => {
  return getRequest<PageRows>(`/order/afterSaleReason/getByPage`, params);
};

// 删除售后原因
export const delAfterSaleReason = (id: string | number) => {
  return deleteRequest<null>(`/order/afterSaleReason/delByIds/${id}`);
};

// 添加售后原因
export const addAfterSaleReason = (params: Query) => {
  return postRequest<null>(`/order/afterSaleReason`, params);
};

// 修改售后原因
export const editAfterSaleReason = (id: string | number, params: Query) => {
  return putRequest<null>(`/order/afterSaleReason/update/${id}`, params);
};

// 售后单商家收货信息
export const storeAddress = (sn: string | number, params: Query = {}) => {
  return getRequest<unknown>(`/order/afterSale/getStoreAfterSaleAddress/${sn}`, params);
};

// 售后退款
export const refundPrice = (afterSaleSn: string | number, params: Query) => {
  return putRequest<null>(`/order/afterSale/refund/${afterSaleSn}`, params);
};

// 商家审核
export const afterSaleSellerReview = (sn: string | number, params: Query) => {
  return putRequest<null>(`/order/afterSale/review/${sn}`, params);
};

// 商家确认收货
export const afterSaleSellerConfirm = (sn: string | number, params: Query) => {
  return putRequest<null>(`/order/afterSale/confirm/${sn}`, params);
};

// 商家换货业务发货
export const afterSaleSellerDelivery = (sn: Query, params: Query) => {
  return postRequest<null>(`/order/afterSale/${sn}/delivery`, params);
};
//查询物流
export const getTraces = <T = unknown>(sn: string | number, params: Query = {}) => {
  return getRequest<T>(`/order/order/getTraces/${sn}`, params);
};
//售后单查询物流
export const getSellerDeliveryTraces = (sn: Query, params: Query) => {
  return getRequest<unknown>(`/order/afterSale/getSellerDeliveryTraces/${sn}`, params);
};
//售后单查询物流
export const getAfterSaleTraces = (sn: string | number, params: Query = {}) => {
  return getRequest<unknown>(`/order/afterSale/getDeliveryTraces/${sn}`, params);
};
//获取发票列表
export const getReceiptPage = (params: Query) => {
  return getRequest<unknown>(`/trade/receipt`, params);
};

//获取发票详情
export const getReceiptDetail = (id: string | number) => {
  return getRequest<unknown>(`/trade/receipt/get/${id}`);
};

//开发票
export const invoicing = (id: string | number, params: Query) => {
  return postRequest<null>(`/trade/receipt/${id}/invoicing`, params);
};

//查询包裹列表
export const getPackage = <T = unknown>(orderSn: string | number) => {
  return getRequest<T[]>(`/order/order/getPackage/${orderSn}`);
};

//查询物流
export const getTracesList = (sn: Query) => {
  return getRequest<unknown>(`/order/order/getTracesList/${sn}`);
};

// 获取订单数量统计
export const getOrderNum = (params: Query) => {
  return getRequest<unknown>(`/order/order/orderNum`, params);
};

// 获取售后数量统计
export const getAfterSaleNumVO = (params: Query) => {
  return getRequest<unknown>(`/order/afterSale/afterSaleNumVO`, params);
};
