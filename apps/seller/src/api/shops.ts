// 统一请求路径前缀在libs/axios.js中修改
import { getRequest, postRequest, putRequest, deleteRequest } from "@/libs/axios";
import type { Query } from "@/types/api";

import type { PageRows } from "@/types/vo/common";
//查询店铺列表
export const getShopListData = (params: Query) => {
  return getRequest<unknown>("/shop", params);
};
// 获取结算单分页
export const getBillPage = (params: Query) => {
  return getRequest<PageRows>(`/order/bill/getByPage`, params);
};

// 获取商家结算单流水分页
export const getSellerFlow = (id: string | number, params: Query) => {
  return getRequest<unknown>(`/order/bill/${id}/getStoreFlow`, params);
};

// 商家核对结算单
export const reconciliation = (id: string | number, params: Query) => {
  return putRequest<null>(`/order/bill/check/${id}`, params);
};
//根据id获取店铺信息
export const downloadBill = (id: string | number) => {
  return getRequest<Blob>(`/order/bill/downLoad/${id}`, {}, "blob");
};

// 获取商家分销订单流水分页
export const getDistributionFlow = (id: string | number, params: Query) => {
  return getRequest<unknown>(`/order/bill/${id}/getDistributionFlow`, params);
};

// 获取商家结算单详细
export const getBillDetail = (id: string | number, params: Query) => {
  return getRequest<unknown>(`/order/bill/get/${id}`, params);
};

// 获取所有物流公司
export const getLogistics = (params: Query) => {
  return getRequest<unknown>(`/other/logistics`, params);
};
//返回信息
export const getIsCheck = (logisticsId: string | number) => {
  return getRequest<unknown>(`other/logistics/${logisticsId}/getStoreLogistics`);
};

// 开启物流公司
export const logisticsChecked = (id: string | number, params: Query) => {
  return postRequest<null>(`/other/logistics/${id}`, params, {
    "Content-type": "application/json",
  });
};
//获取发货地址
export const getDeliverAddress = () => {
  return getRequest<unknown>(`/settings/storeSettings/storeDeliverGoodsAddress`);
};
//修改发货地址
export const editDeliverAddress = (params: Query) => {
  return putRequest<null>(`/settings/storeSettings/storeDeliverGoodsAddress`, params);
};

// 关闭开启物流公司
export const logisticsUnChecked = (id: string | number, params: Query = {}) => {
  return deleteRequest<null>(`/other/logistics/${id}`, params);
};
// 获取商家自提点
export const getShopAddress = (params: Query) => {
  return getRequest<unknown>(`/member/storeAddress`, params);
};

// 修改商家自提点
export const editShopAddress = (id: string | number, params: Query) => {
  return putRequest<null>(`/member/storeAddress/${id}`, params);
};

// 添加商品自提点
export const addShopAddress = (params: Query) => {
  return postRequest<null>(`/member/storeAddress`, params);
};

// 添加商品自提点
export const deleteShopAddress = (id: string | number) => {
  return deleteRequest<null>(`/member/storeAddress/${id}`);
};

// 获取商家详细信息
export const getShopInfo = () => {
  return getRequest<unknown>(`/settings/storeSettings`);
};

// 获取商家入驻详细信息
export const getShopEntryDetail = () => {
  return getRequest<unknown>(`/settings/storeSettings/storeDetail`);
};

// 保存商家详细信息
export const saveShopInfo = (params: Query) => {
  return putRequest<null>(`/settings/storeSettings`, params);
};

//获取商家退货地址
export const getRefundGoodsAddress = () => {
  return getRequest<unknown>(`/settings/storeSettings/storeAfterSaleAddress`);
};
//修改商家退货地址
export const saveRefundGoodsAddress = (params: Query) => {
  return putRequest<null>(`/settings/storeSettings/storeAfterSaleAddress`, params);
};
//修改im商户id
export const updatEmerchantId = (params: Query) => {
  return putRequest<null>(`/settings/storeSettings/merchantEuid`, params);
};

//查询运费模板
export const getShipTemplate = () => {
  return getRequest<unknown>(`/setting/freightTemplate`);
};
//删除运费模板
export const deleteShipTemplate = (id: string | number) => {
  return deleteRequest<null>(`/setting/freightTemplate/${id}`);
};
//新增运费模板
export const addShipTemplate = (params: Query, headers: Record<string, string>) => {
  return postRequest<null>(`/setting/freightTemplate`, params, headers);
};

//新增运费模板
export const editShipTemplate = (
  id: string | number,
  params: Query,
  headers: Record<string, string>,
) => {
  return putRequest<null>(`/setting/freightTemplate/${id}`, params, headers);
};

//修改电子面单等信息
export const editChecked = (logisticsId: string | number, params: Query) => {
  return putRequest<null>(`/other/logistics/${logisticsId}/updateStoreLogistics`, params);
};
