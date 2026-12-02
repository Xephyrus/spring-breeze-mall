// 统一请求路径前缀在libs/axios.js中修改
import {
  getRequest,
  postRequest,
  postRequestWithNoForm,
  putRequest,
  deleteRequest,
} from "@/libs/axios";
import type { Query } from "@/types/api";

import type { PageRows } from "@/types/vo/common";
// 获取店铺直播间列表
export const getLiveList = (params: Query) => {
  return getRequest<unknown>("/broadcast/studio", params);
};

// 是否推荐直播间
export const whetherStar = (params: Query) => {
  return putRequest<null>(`/broadcast/studio/recommend/${params.id}`, params);
};

// 添加直播间
export const addLive = (params: Query) => {
  return postRequest<null>("/broadcast/studio", params);
};

// 获取直播间详情
export const getLiveInfo = (studioId: string | number) => {
  return getRequest<unknown>(`/broadcast/studio/studioInfo/${studioId}`);
};

// 修改直播间
export const editLive = (params: Query) => {
  return putRequest<null>("/broadcast/studio/edit", params);
};

// 获取店铺直播商品
export const getLiveGoods = (params: Query) => {
  return getRequest<unknown>("/broadcast/commodity", params);
};

// 店铺直播间删除商品
export const delLiveGoods = (goodsId: string | number) => {
  return deleteRequest<null>(`/broadcast/commodity/${goodsId}`);
};

// 直播间删除商品
export const delRoomLiveGoods = (roomId: string | number, liveGoodsId: string | number) => {
  return deleteRequest<null>(`/broadcast/studio/deleteInRoom/${roomId}/${liveGoodsId}`);
};

// 添加店铺直播商品
export const addLiveStoreGoods = (params: Query) => {
  return postRequestWithNoForm<null>("/broadcast/commodity", params);
};

// 店铺直播间添加
export const addLiveGoods = (params: Query) => {
  return putRequest<null>(`/broadcast/studio/push/${params.roomId}/${params.liveGoodsId}`, {
    goodsId: params.goodsId,
  });
};

// 获取拼团列表
export const getGroupBuyList = (params: Query) => {
  return getRequest<unknown>("/promotion/group-buy", params);
};
// 新建 拼团
export const saveGroupBuy = (params: Query) => {
  return postRequest<null>("/promotion/group-buy", params, { "Content-type": "application/json" });
};
// 编辑 拼团
export const editGroupBuy = (params: Query) => {
  return putRequest<null>("/promotion/group-buy", params, { "Content-type": "application/json" });
};
// 手动开启拼团活动
export const editGroupBuyStatus = (groupBuyId: string | number, params: Query) => {
  return putRequest<null>(`/promotion/group-buy/status/${groupBuyId}`, params);
};

// 删除拼团活动
export const deleteGroupBuy = (groupBuyId: string | number) => {
  return deleteRequest<null>(`/promotion/group-buy/${groupBuyId}`);
};

// 根据id获取拼团信息
export const getGroupBuyDetail = (id: string | number) => {
  return getRequest<unknown>(`/promotion/group-buy/${id}`);
};

// 获取拼团商品列表
export const getGroupBuyGoodsList = (params: Query) => {
  return getRequest<unknown>(`/promotion/group-buy/goods/${params.groupBuyId}`, params);
};

// 新增优惠券
export const saveShopCoupon = (params: Query) => {
  return postRequest<null>("/promotion/coupon", params, { "Content-type": "application/json" });
};

// 修改优惠券
export const editShopCoupon = (params: Query) => {
  return putRequest<null>("/promotion/coupon", params, { "Content-type": "application/json" });
};

// 获取优惠券列表
export const getShopCouponList = (params: Query) => {
  return getRequest<unknown>("/promotion/coupon", params);
};

//  更新优惠券状态
export const updateCouponStatus = (params: Query) => {
  return putRequest<null>(`/promotion/coupon/status`, params);
};

//  作废优惠券
export const deleteShopCoupon = (ids: Query) => {
  return deleteRequest<null>(`/promotion/coupon/${ids}`);
};
//  上架优惠券
export const upShopCoupon = (ids: Query, params: Query) => {
  return postRequest<null>(`/promotion/coupon/up/${ids}`, params);
};
//  获取单个优惠券
export const getShopCoupon = (id: string | number) => {
  return getRequest<unknown>(`/promotion/coupon/${id}`);
};

// 获取优惠券领取详情
export const getMemberReceiveCouponList = (id: string | number) => {
  return getRequest<PageRows>(`/promotion/memberCoupon/getByPage/${id}`);
};
//  作废会员优惠券
export const deleteMemberReceiveCoupon = (ids: Query, params: Query) => {
  return deleteRequest<null>(`/promotion/memberCoupon/delByIds/${ids}`, params);
};

// 限时秒杀活动列表
export const seckillList = (params: Query) => {
  return getRequest<unknown>(`/promotion/seckill`, params);
};

// 限时秒杀活动商品
export const seckillGoodsList = (params: Query) => {
  return getRequest<unknown>(`/promotion/seckill/apply`, params);
};

// 添加限时抢购 商品
export const setSeckillGoods = (params: Query) => {
  return postRequest<null>(`/promotion/seckill/apply/${params.seckillId}`, params.applyVos, {
    "Content-type": "application/json",
  });
};

// 添加限时抢购 商品
export const removeSeckillGoods = (seckillId: string | number, ids: Query) => {
  return deleteRequest<null>(`/promotion/seckill/apply/${seckillId}/${ids}`);
};

// 限时秒杀活动详情
export const seckillDetail = (seckillId: string | number) => {
  return getRequest<unknown>(`/promotion/seckill/${seckillId}`);
};

// 删除秒杀活动
export const delSeckill = (id: string | number) => {
  return deleteRequest<null>(`/promotion/seckill/${id}`);
};

// 关闭秒杀活动
export const updateSeckillStatus = (id: string | number, params: Query) => {
  return putRequest<null>(`/promotion/seckill/status/${id}`, params);
};

// 删除秒杀商品
export const delSeckillGoods = (params: Query) => {
  return deleteRequest<null>(`/promotion/seckill/apply/${params.seckillId}/${params.id}`);
};
// 满减满赠活动列表
export const getFullDiscountList = (params: Query) => {
  return getRequest<unknown>(`/promotion/fullDiscount`, params);
};

// 新增满减活动
export const newFullDiscount = (params: Query) => {
  return postRequest<null>(`/promotion/fullDiscount`, params, {
    "Content-type": "application/json",
  });
};

// 编辑满减活动
export const editFullDiscount = (params: Query) => {
  return putRequest<null>(`/promotion/fullDiscount`, params, {
    "Content-type": "application/json",
  });
};

// 通过id获取满减活动
export const getFullDiscountById = (id: string | number) => {
  return getRequest<unknown>(`/promotion/fullDiscount/${id}`);
};

// 删除满减活动
export const delFullDiscount = (id: string | number) => {
  return deleteRequest<null>(`/promotion/fullDiscount/${id}`);
};
// 开启、关闭满减活动
export const updateFullDiscount = (id: string | number, params: Query) => {
  return putRequest<null>(`/promotion/fullDiscount/status/${id}`, params);
};

// 获取优惠券领取记录
export const getCouponReceiveList = (params: Query) => {
  return getRequest<unknown>("/promotion/coupon/received", params);
};

// 兼容平台优惠券命名（商家端实际调用店铺优惠券接口）
export const getPlatformCouponList = getShopCouponList;
export const savePlatformCoupon = saveShopCoupon;
export const editPlatformCoupon = editShopCoupon;
export const getPlatformCoupon = getShopCoupon;
export const deletePlatformCoupon = deleteShopCoupon;
export const updatePlatformCouponStatus = updateCouponStatus;
