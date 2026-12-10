/**
 * 商品相关API
 */

import { http, Method } from "@/utils/request";

/**
 * 从ES中获取相关商品品牌名称，分类名称及属性
 */
 export function getGoodsMessage(goodsId) {
  return http.request({
    url: `/goods/goods/get/${goodsId}`,
    method: Method.GET,
  });
}

/**
 * 获取商品搜索筛选条件
 */
export function getGoodsRelated(params) {
  return http.request({
    url: `/goods/goods/search/related`,
    method: Method.GET,
    params,
  });
}

/**
 * 获取商品详情
 * @param skuId 商品ID
 * @returns {AxiosPromise}
 */
 export function getGoods(skuId, goodsId) {
  return http.request({
    url: `/goods/goods/sku/${goodsId}/${skuId}`,
    method: Method.GET,
  });
}

/**
 * 获取商品列表
 * @param params
 * @returns {AxiosPromise}
 */
export function getGoodsList(params) {
  return http.request({
    url: "/goods/goods/search",
    method: Method.GET,
    params,
  });
}

/**
 * 获取首页商品分类 左侧列表
 * @param parentId
 */
export function getCategoryList(id) {
  return http.request({
    url: `/goods/category/get/${id}`,
    method: Method.GET,
    loading: false,
  });
}

/**
 * 获取 小程序码
 */
 export function getMpCode(params){
  return http.request({
    url:`/passport/connect/miniProgram/mp/unlimited`,
    method:Method.GET,
    params
  })
}

/**
 * 根据shortlink 获取页面参数
 */
 export function getMpScene(id){
  return http.request({
    url:`/passport/connect/miniProgram/mp/unlimited/scene?id=${id}`,
    method:Method.GET,

  })
}
