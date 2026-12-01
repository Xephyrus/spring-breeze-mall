// 统一请求路径前缀在libs/axios.js中修改
import {
  getRequest,
  postRequest,
  putRequest,
  deleteRequest,
} from "@/libs/axios";
import type { Query } from "@/types/api";

import type { VoRow } from "@/types/vo/common";
/**
 * 楼层装修设置
 *
 */
export const setHomeSetup = (params: Query) => {
  return postRequest<null>("/settings/pageData/save", params);
};

/**
 * 获取页面装修详情（id 拼在路径上，不是查询参数）
 *
 */
export const getHomeData = (id: string | number) => {
  return getRequest<VoRow>(`/settings/pageData/${id}`);
};


/**
 * 查询楼层装修
 *
 */
export const getHomeList = (params: Query) => {
  return getRequest<VoRow>(`/settings/pageData/${params.pageClientType}/pageDataList`, params);

};


/**
 * 修改楼层装修
 *
 */
 export const updateHome = (id: string | number, params: Query) => {
  return putRequest<null>(`/settings/pageData/update/${id}`, params);
};

/**
 * 删除楼层装修
 *
 */
export const removePageHome = (id: string | number) => {
  return deleteRequest<null>(`/settings/pageData/removePageData/${id}`);
};


/**
 * 发布页面
 *
 */
export const releasePageHome = (id: string | number) => {
  return putRequest<null>(`/settings/pageData/release/${id}`);
};

