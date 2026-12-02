import request, { Method } from "@/plugins/request.js";
import type { Query, BuyerResponse } from "@/types/api";
import type { TokenPair } from "@/types/vo/domain";

/**
 * 获取首页专题数据
 */
export function getTopicData(id: string | number): Promise<BuyerResponse> {
  return request({
    url: `/buyer/other/pageData/get/${id}`,
    method: Method.GET,
  });
}


// 获取首页楼层装修数据
export function indexData(params: Query = {}): Promise<BuyerResponse> {
  return request({
    url: "/buyer/other/pageData/getIndex",
    method: Method.GET,
    needToken: false,
    params,
  });
}

// 获取自动发券
export function getAutoCoup(){
  return request({
    url: "/buyer/promotion/coupon/activity",
    method: Method.GET,
    needToken: true,
  });
}

/**
 * 获取店铺楼层数据
 */
export function getFloorStoreData(params: Query = {}): Promise<BuyerResponse> {
  return request({
    url: `/buyer/other/pageData?pageClientType=PC`,
    method: "get",
    params,
  });
}

/**
 * 楼层装修数据
 * @param pageClientType 客户端类型,可用值:PC,H5,WECHAT_MP,APP
 * @param pageType 页面类型,可用值:INDEX,STORE,SPECIAL
 */
export function pageData(params: Query = {}): Promise<BuyerResponse> {
  return request({
    url: `/buyer/other/pageData`,
    method: Method.GET,
    needToken: false,
    params,
  });
}

/**
 * 刷新 token
 *
 * 接口返回新的令牌对，所以把 `TokenPair` 作为泛型参数带出来。
 */
export function handleRefreshToken(token: string): Promise<BuyerResponse<TokenPair>> {
  return request({
    url: `/buyer/passport/member/refresh/${token}`,
    method: Method.GET,
    needToken: false,
    // 刷新令牌请求自身不再进入 401/403 刷新分支，避免拦截器递归死锁；失败也不弹全局错误提示
    skipAuthHandler: true,
    skipMessage: true,
  });
}

// /**
//  * 获取店铺楼层数据
//  */
// export function getFloorStoreData(params: Query = {}): Promise<BuyerResponse> {
//   return request({
//     url: `/buyer/other/pageData?pageClientType=PC`,
//     method: "get",
//     params,
//   });
// }
