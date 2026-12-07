// 统一请求路径前缀在libs/axios.js中修改
import type { Coupon, PageResult } from "@spring-breeze/shared";
import { getRequest, postRequest, putRequest, deleteRequest, importRequest } from "@/libs/axios";
import type { ApiParams, Id } from "@/types/api";
import type { PageRows } from "@/types/vo/common";
import type { ApiResult, PathResponse } from "@spring-breeze/shared/contracts/helpers";
import type { paths } from "@spring-breeze/shared/contracts/manager";

type Paths = paths;

/** 促销活动域：能从契约推导形状的接口 */
type PromotionGoodsMapBody = PathResponse<Paths, "/manager/promotion/promotion/current", "get">;
type GroupBuyPageBody = PathResponse<Paths, "/manager/promotion/group-buy", "get">;
type GroupBuyDetailBody = PathResponse<Paths, "/manager/promotion/group-buy/{id}", "get">;
type BargainGoodsPageBody = PathResponse<Paths, "/manager/promotion/bargain-goods", "get">;
type CouponActivityPageBody = PathResponse<Paths, "/manager/promotion/couponActivity", "get">;
type CouponActivityDetailBody = PathResponse<
  Paths,
  "/manager/promotion/couponActivity/{couponActivityId}",
  "get"
>;
type CouponPackageQrCodeBody = PathResponse<
  Paths,
  "/manager/promotion/couponActivity/package/qrcode/{id}",
  "get"
>;
type SeckillPageBody = PathResponse<Paths, "/manager/promotion/seckill", "get">;
type SeckillDetailBody = PathResponse<Paths, "/manager/promotion/seckill/{id}", "get">;
type FullDiscountPageBody = PathResponse<Paths, "/manager/promotion/fullDiscount", "get">;
type FullDiscountDetailBody = PathResponse<Paths, "/manager/promotion/fullDiscount/{id}", "get">;
type PointsGoodsPageBody = PathResponse<Paths, "/manager/promotion/pointsGoods", "get">;
type PointsGoodsCategoryPageBody = PathResponse<
  Paths,
  "/manager/promotion/pointsGoodsCategory",
  "get"
>;
type GiftCardCashActivityBody = PathResponse<
  Paths,
  "/manager/promotion/giftCardCash/activity/{id}",
  "get"
>;

/** 视频号直播间列表 / 详情（与「直播管理」的 /live/room 是两套功能） */
type StudioPageBody = PathResponse<Paths, "/manager/broadcast/studio", "get">;
type StudioDetailBody = PathResponse<Paths, "/manager/broadcast/studio/{studioId}", "get">;

// 获取秒杀活动申请列表

export const getPromotionSeckill = (params: ApiParams) => {
  return getRequest<PageRows>(`/promotion/seckill/apply`, params);
};

// 是否推荐直播间
export const whetherStar = (params: ApiParams) => {
  return putRequest<null>(`/broadcast/studio/recommend/${params.id}`, params);
};

// 添加优惠券活动
export const addCouponActivity = (params: ApiParams) => {
  return postRequest<null>(`/promotion/couponActivity/addCouponActivity`, params);
};

// 获取店铺直播间列表
export const getLiveList = (params: ApiParams) => {
  return getRequest<ApiResult<StudioPageBody>>("/broadcast/studio", params);
};

// 获取直播间详情
export const getLiveInfo = (studioId: Id) => {
  return getRequest<ApiResult<StudioDetailBody>>(`/broadcast/studio/${studioId}`);
};

// 获取当前进行中的促销活动商品

// 获取当前进行中的促销活动
export const getAllPromotion = (params?: Record<string, unknown>) => {
  return getRequest<ApiResult<PromotionGoodsMapBody>>("/promotion/promotion/current", params);
};

// 获取拼团数据
export const getGroupBuyList = (params: ApiParams) => {
  return getRequest<ApiResult<GroupBuyPageBody>>("/promotion/group-buy", params);
};

// 获取拼团详情
export const getGroupBuyDetail = (id: Id) => {
  return getRequest<ApiResult<GroupBuyDetailBody>>(`/promotion/group-buy/${id}`);
};

// 获取拼团商品数据
export const getGroupBuyGoodsList = (params: ApiParams) => {
  return getRequest<PageRows>(`/promotion/group-buy/goods/${params.groupBuyId}`, params);
};

// 关闭拼团活动
export const updateGroupBuyStatus = (
  groupBuyId: string | number,
  params?: Record<string, unknown>,
) => {
  return putRequest<null>(`/promotion/group-buy/status/${groupBuyId}`, params);
};

// 修改砍价活动商品
export const saveBargainActivityGoods = (params: ApiParams) => {
  return postRequest<null>("/promotion/bargain-goods", params, {
    "Content-type": "application/json",
  });
};
// 修改砍价活动商品
export const editBargainActivityGoods = (params: ApiParams) => {
  return putRequest<null>("/promotion/bargain-goods", params, {
    "Content-type": "application/json",
  });
};
// 获取砍价活动商品
export const getBargainGoodsList = (params: ApiParams) => {
  return getRequest<ApiResult<BargainGoodsPageBody>>(`/promotion/bargain-goods`, params);
};

//删除砍价活动商品
export const delBargainGoods = (ids: Id | Id[]) => {
  return deleteRequest<null>(`/promotion/bargain-goods/${ids}`);
};

// 砍价活动商品详情
export const getBargainActivityGoodsById = (id: Id) => {
  return getRequest(`/promotion/bargain-goods/${id}`);
};

// 保存平台优惠券
export const savePlatformCoupon = (params: ApiParams) => {
  return postRequest<null>("/promotion/coupon", params, {
    "Content-type": "application/json",
  });
};
// 修改平台优惠券
export const editPlatformCoupon = (params: ApiParams) => {
  return putRequest<null>("/promotion/coupon", params, {
    "Content-type": "application/json",
  });
};

// 获取平台优惠券
export const getPlatformCouponList = (params: ApiParams) => {
  return getRequest<PageResult<Coupon>>("/promotion/coupon", params);
};
//  作废优惠券
export const deletePlatformCoupon = (ids: Id | Id[]) => {
  return deleteRequest<null>(`/promotion/coupon/${ids}`);
};
//  更新优惠券状态
export const updatePlatformCouponStatus = (params: ApiParams) => {
  return putRequest<null>(`/promotion/coupon/status`, params);
};
//  获取单个优惠券
export const getPlatformCoupon = (id: Id) => {
  return getRequest<Coupon>(`/promotion/coupon/${id}`);
};

// 获取优惠券领取详情
export const getMemberReceiveCouponList = (id: Id) => {
  return getRequest<PageRows>(`/promotion/coupon/member/${id}`);
};
//  作废会员优惠券
export const deleteMemberReceiveCoupon = (id: Id) => {
  return putRequest<null>(`/promotion/coupon/member/cancellation/${id}`);
};

// 保存平台优惠券
export const saveActivityCoupon = (params: ApiParams) => {
  return postRequest<null>("/promotion/couponActivity", params, {
    "Content-type": "application/json",
  });
};
// 获取平台优惠券活动
export const getCouponActivityList = (params: ApiParams) => {
  return getRequest<ApiResult<CouponActivityPageBody>>("/promotion/couponActivity", params);
};
// 关闭优惠券活动
// 获取优惠券礼包H5二维码、链接及微信小程序葵花码
export const getCouponPackageQrCode = (id: string | number, params?: Record<string, unknown>) => {
  return getRequest<ApiResult<CouponPackageQrCodeBody>>(
    `/promotion/couponActivity/package/qrcode/${id}`,
    params,
  );
};

export const closeActivity = (id: Id) => {
  return deleteRequest<null>(`/promotion/couponActivity/${id}`);
};

//  更新优惠券活动
export const updateCouponActivity = (params: ApiParams) => {
  return putRequest<null>(`/promotion/couponActivity/status`, params);
};
//  获取单个优惠券活动
export const getCouponActivity = (id: Id) => {
  return getRequest<ApiResult<CouponActivityDetailBody>>(`/promotion/couponActivity/${id}`);
};

// 获取秒杀活动数据
export const getSeckillList = (params: ApiParams) => {
  return getRequest<ApiResult<SeckillPageBody>>("/promotion/seckill", params);
};

// 获取秒杀活动审核列表
export const seckillGoodsList = (params: ApiParams) => {
  return getRequest<PageRows>("/promotion/seckill/apply", params);
};

// 获取秒杀活动详情数据
export const seckillDetail = (id: string | number, params?: Record<string, unknown>) => {
  return getRequest<ApiResult<SeckillDetailBody>>(`/promotion/seckill/${id}`, params);
};

// 删除秒杀活动
export const delSeckill = (id: Id) => {
  return deleteRequest(`/promotion/seckill/${id}`);
};

// 保存秒杀活动
export const saveSeckill = (params: ApiParams) => {
  return postRequest<null>("/promotion/seckill", params);
};

// 修改秒杀活动
export const updateSeckill = (params: ApiParams) => {
  return putRequest<ApiResult<SeckillDetailBody>>("/promotion/seckill", params, {
    "Content-type": "application/json",
  });
};

// 关闭秒杀活动
export const updateSeckillStatus = (id: string | number, params?: Record<string, unknown>) => {
  return putRequest<null>(`/promotion/seckill/status/${id}`, params);
};
// 删除秒杀商品
export const delSeckillGoods = (params: ApiParams) => {
  return deleteRequest<null>(`/promotion/seckill/apply/${params.seckillId}/${params.id}`);
};
// 审核秒杀活动
export const auditApplySeckill = (params: ApiParams) => {
  return putRequest<null>(`/promotion/seckill/apply/audit/${params.ids}`, params);
};

// 满优惠列表
export const getFullDiscountList = (params: ApiParams) => {
  return getRequest<ApiResult<FullDiscountPageBody>>(`/promotion/fullDiscount`, params);
};

// 满优惠列表
export const getFullDiscountById = (id: Id) => {
  return getRequest<ApiResult<FullDiscountDetailBody>>(`/promotion/fullDiscount/${id}`);
};

// 开启、关闭满额活动
export const updateFullDiscount = (id: Id, _promotionStatus: string) => {
  return putRequest<null>(`/promotion/fullDiscount/status/${id}`);
};

// 积分商品列表
export const getPointsGoodsList = (params: ApiParams) => {
  return getRequest<ApiResult<PointsGoodsPageBody>>(`/promotion/pointsGoods`, params);
};

// 积分商品详情
export const getPointsGoodsById = (id: Id) => {
  return getRequest(`/promotion/pointsGoods/${id}`);
};

// 添加积分商品
export const addPointsGoods = (params: ApiParams) => {
  return postRequest<null>(`/promotion/pointsGoods`, params, {
    "Content-type": "application/json",
  });
};

// 修改积分商品
export const updatePointsGoods = (params: ApiParams) => {
  return putRequest<null>(`/promotion/pointsGoods`, params, {
    "Content-type": "application/json",
  });
};
// 修改积分商品状态
export const editPointsGoodsStatus = (id: string | number, params?: Record<string, unknown>) => {
  return putRequest<null>(`/promotion/pointsGoods/status/${id}`, params);
};
// 删除积分商品
export const deletePointsGoodsStatus = (id: Id) => {
  return deleteRequest<null>(`/promotion/pointsGoods/${id}`);
};

// 积分商品分类列表
export const getPointsGoodsCategoryList = (params: ApiParams) => {
  return getRequest<ApiResult<PointsGoodsCategoryPageBody>>(
    `/promotion/pointsGoodsCategory`,
    params,
  );
};

// 积分商品分类详情
export const getPointsGoodsCategoryById = (id: Id) => {
  return getRequest(`/promotion/pointsGoodsCategory/${id}`);
};

// 添加积分商品分类
export const addPointsGoodsCategory = (params: ApiParams) => {
  return postRequest<null>(`/promotion/pointsGoodsCategory`, params);
};

// 更新积分商品分类
export const updatePointsGoodsCategory = (params: ApiParams) => {
  return putRequest<null>(`/promotion/pointsGoodsCategory`, params);
};

// 删除积分商品分类
export const deletePointsGoodsCategoryById = (id: Id) => {
  return deleteRequest<null>(`/promotion/pointsGoodsCategory/${id}`);
};

// 获取优惠券领取记录
export const getCouponReceiveList = (params?: Record<string, unknown>) => {
  return getRequest<PageRows>("/promotion/coupon/received", params);
};

// 现金礼品卡活动分页
export const getGiftCardCashActivityPage = (params?: Record<string, unknown>) => {
  return getRequest<PageRows>("/promotion/giftCardCash/activity", params);
};

// 新建礼品卡活动
export const saveGiftCardCashActivity = (params?: Record<string, unknown>) => {
  return postRequest<null>("/promotion/giftCardCash/activity", params, {
    "Content-type": "application/json",
  });
};

// 礼品卡活动详情
export const getGiftCardCashActivity = (id: string | number) => {
  return getRequest<ApiResult<GiftCardCashActivityBody>>(`/promotion/giftCardCash/activity/${id}`);
};

// 更新礼品卡活动
export const updateGiftCardCashActivity = (
  id: string | number,
  params?: Record<string, unknown>,
) => {
  return putRequest<null>(`/promotion/giftCardCash/activity/${id}`, params, {
    "Content-type": "application/json",
  });
};

// 活动下批量制卡
export const giftCardCashBatchCreate = (
  activityId: string | number,
  params?: Record<string, unknown>,
) => {
  return postRequest<null>(`/promotion/giftCardCash/activity/${activityId}/batchCreate`, params, {
    "Content-type": "application/json",
  });
};

/** 导出指定制卡批次的全部卡号、卡密，不受页面筛选和分页限制。 */
export const exportGiftCardCashCreateBatch = (createBatchId: Id) => {
  return getRequest<Blob>(
    `/promotion/giftCardCash/createBatch/${encodeURIComponent(createBatchId)}/export`,
    {},
    "blob",
  );
};

// 下载批量发卡 Excel 模板
export const downloadGiftCardCashIssueTemplate = () => {
  return getRequest<Blob>("/promotion/giftCardCash/issue/template", {}, "blob");
};

// 按活动上传 Excel 批量发卡（multipart：file）
export const giftCardCashIssueImportByActivity = (activityId: Id, formData: FormData) => {
  return importRequest(`/promotion/giftCardCash/activity/${activityId}/issueImport`, formData);
};

// 制卡批次分页
export const getGiftCardCashCreateBatchPage = (params?: Record<string, unknown>) => {
  return getRequest<PageRows>("/promotion/giftCardCash/createBatch", params);
};

// 发卡/发送记录分页
export const getGiftCardCashIssueBatchPage = (params?: Record<string, unknown>) => {
  return getRequest<PageRows>("/promotion/giftCardCash/issueBatch", params);
};

// 礼品卡使用记录分页
export const getGiftCardCashUsageRecordPage = (params?: Record<string, unknown>) => {
  return getRequest<PageRows>("/promotion/giftCardCash/usageRecord", params);
};

// 卡密凭证分页（平台库存+会员资产）
export const getGiftCardCashCredentialPage = (params?: Record<string, unknown>) => {
  return getRequest<PageRows>("/promotion/giftCardCash/credential", params);
};
