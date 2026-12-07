import { getStore } from "@spring-breeze/shared";
import axios from "axios";
import { deleteRequest, getRequest, managerUrl, postRequest, putRequest } from "@/libs/axios";
import type { ApiParams, Id } from "@/types/api";
import type { ApiResult, PathResponse } from "@spring-breeze/shared/contracts/helpers";
import type { paths } from "@spring-breeze/shared/contracts/manager";

/**
 * 本文件的响应类型一律从后端契约（docs/openapi/manager.json 生成的类型）推导，
 * 不再手写或复用宽松的 `PageRows` / `VoRow`：
 * 后端改字段名、改类型、改包裹层，这里会在 typecheck 阶段就报错。
 */

type Paths = paths;

type LiveRoomPageBody = PathResponse<Paths, "/manager/live/room/page", "get">;
type LiveRoomDetailBody = PathResponse<Paths, "/manager/live/room/{id}", "get">;
type LiveGoodsListBody = PathResponse<Paths, "/manager/live/goods/list/{liveId}", "get">;
type LiveCouponListBody = PathResponse<Paths, "/manager/live/coupon/list/{liveId}", "get">;
type LiveMessagePageBody = PathResponse<Paths, "/manager/live/message/page", "get">;
type LiveUserPageBody = PathResponse<Paths, "/manager/live/user/page", "get">;
type LiveBlockPageBody = PathResponse<Paths, "/manager/live/block/page", "post">;
type LiveOrderPageBody = PathResponse<Paths, "/manager/live/order/page", "get">;
type LiveGoodsPopularityBody = PathResponse<Paths, "/manager/live/goods/popularity/{id}", "get">;
type LiveOrderStatisticsBody = PathResponse<Paths, "/manager/live/order/statistics", "get">;
type LiveRoomCreateBody = PathResponse<Paths, "/manager/live/room", "post">;
type LiveMessageAuthBody = PathResponse<Paths, "/manager/live/message/auth", "put">;

function deleteRequestWithBody(url: string, data: unknown) {
  const accessToken = getStore("accessToken");
  return axios({
    method: "delete",
    baseURL: managerUrl,
    url,
    data,
    headers: {
      accessToken,
      "Content-Type": "application/json",
    },
  }).then((res: { data: Blob }) => res.data);
}

// ========== 直播间 ==========
export const queryLivePage = (params: ApiParams) =>
  getRequest<ApiResult<LiveRoomPageBody>>("/live/room/page", params);

export const getLiveInfo = (id: Id) =>
  getRequest<ApiResult<LiveRoomDetailBody>>(`/live/room/${id}`);

export const createLive = (params: ApiParams) =>
  postRequest<ApiResult<LiveRoomCreateBody>>("/live/room", params, {
    "Content-type": "application/json",
  });

export const updateLive = (id: string | number, params?: Record<string, unknown>) =>
  putRequest<ApiResult<LiveRoomCreateBody>>(`/live/room/${id}`, params, {
    "Content-type": "application/json",
  });

export const startLive = (id: Id) => putRequest(`/live/room/start/${id}`);

export const endLive = (id: Id) => putRequest(`/live/room/end/${id}`);

export const deleteLive = (id: Id) => deleteRequest<null>(`/live/room/${id}`);

// ========== 直播商品 ==========
export const getLiveGoodsList = (liveId: Id) =>
  getRequest<ApiResult<LiveGoodsListBody>>(`/live/goods/list/${liveId}`);

export const saveBatchLiveGoods = (params: ApiParams) =>
  postRequest<null>("/live/goods/batch", params, { "Content-type": "application/json" });

export const removeBatchLiveGoods = (ids: Id | Id[]) =>
  deleteRequestWithBody("/live/goods/batch", ids);

export const setRecommendLiveGoods = (id: Id) => putRequest<null>(`/live/goods/recommend/${id}`);

export const cancelRecommendLiveGoods = (id: Id) =>
  deleteRequest<null>(`/live/goods/recommend/${id}`);

export const setLiveGoodsSoldOut = (id: Id, soldOutFlag: boolean) =>
  putRequest<null>(`/live/goods/sold-out/${id}`, { soldOutFlag });

export const getLiveGoodsPopularity = (id: Id, liveId: Id) =>
  getRequest<ApiResult<LiveGoodsPopularityBody>>(`/live/goods/popularity/${id}`, { liveId });

export const setLiveGoodsPopularity = (id: Id, liveId: Id, popularity: number) =>
  putRequest<null>(`/live/goods/set/popularity/${id}`, { liveId, popularity });

// ========== 直播优惠券 ==========
export const getLiveCouponList = (liveId: Id) =>
  getRequest<ApiResult<LiveCouponListBody>>(`/live/coupon/list/${liveId}`);

export const saveBatchLiveCoupon = (params: ApiParams) =>
  postRequest<null>("/live/coupon/batch", params, { "Content-type": "application/json" });

export const removeBatchLiveCoupon = (ids: Id | Id[]) =>
  deleteRequest<null>("/live/coupon/batch", {
    ids: (Array.isArray(ids) ? ids : [ids]).join(","),
  });

export const setRecommendLiveCoupon = (id: Id) => putRequest<null>(`/live/coupon/recommend/${id}`);

export const cancelRecommendLiveCoupon = (id: Id) =>
  deleteRequest<null>(`/live/coupon/recommend/${id}`);

// ========== 直播消息 ==========
export const queryLiveMessagePage = (params: ApiParams) =>
  getRequest<ApiResult<LiveMessagePageBody>>("/live/message/page", params);

export const authLiveMessage = (params: ApiParams) =>
  putRequest<ApiResult<LiveMessageAuthBody>>("/live/message/auth", params, {
    "Content-type": "application/json",
  });

// ========== 直播用户 / 拉黑 ==========
export const liveUserList = (params: ApiParams) =>
  getRequest<ApiResult<LiveUserPageBody>>("/live/user/page", params);

export const editLiveUserMute = (params: ApiParams) => putRequest("/live/user/edit/mute", params);

export const getLiveBlockPage = (params: ApiParams) =>
  postRequest<ApiResult<LiveBlockPageBody>>("/live/block/page", params, {
    "Content-type": "application/json",
  });

export const blockUser = (params: ApiParams) => postRequest("/live/block/user", params);

export const unblockUser = (params: ApiParams) => postRequest("/live/block/user/unblock", params);

// ========== 直播订单 ==========
export const queryLiveOrderPage = (params: ApiParams) =>
  getRequest<ApiResult<LiveOrderPageBody>>("/live/order/page", params);

export const getLiveOrderStatistics = (liveRoomId: Id) =>
  getRequest<ApiResult<LiveOrderStatisticsBody>>("/live/order/statistics", { liveRoomId });
