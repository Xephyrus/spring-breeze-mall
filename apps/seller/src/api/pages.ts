// 统一请求路径前缀在libs/axios.js中修改
import { getRequest, postRequest, putRequest, deleteRequest } from "@/libs/axios";
import type { Query } from "@/types/api";

import type { PageRows } from "@/types/vo/common";
import type { components } from "@spring-breeze/shared/contracts/manager-store";

/** 卖家端文章详情（与后端 ArticleVO 对齐） */
type ArticleDetailResponse = {
  success?: boolean;
  result?: components["schemas"]["ArticleVO"];
};
//保存导航栏
export const save = (params: Query) => {
  return postRequest<null>("/siteNavigation/save", params);
};
//保存导航栏
export const update = (params: Query) => {
  return postRequest<null>("/siteNavigation/update", params);
};
//查询导航栏
export const getNavigationData = (params: Query) => {
  return getRequest<PageRows>("/siteNavigation/getByPage", params);
};
//禁用导航栏
export const disableNavigation = (ids: Query) => {
  return deleteRequest<null>(`/siteNavigation/disable/${ids}`);
};
//启用导航栏
export const enableNavigation = (ids: Query) => {
  return deleteRequest<null>(`/siteNavigation/enable/${ids}`);
};
//删除导航栏
export const delNavigation = (ids: Query) => {
  return deleteRequest<null>(`/siteNavigation/remove/${ids}`);
};

//
export const saveFocus = (params: Query) => {
  return deleteRequest<null>("/siteNavigation/remove/${ids}", params);
};

//查询焦点图
export const getFocusData = (params: Query) => {
  return getRequest<PageRows>("/focus/getByPage", params);
};
//查询焦点图
export const saveFocusData = (params: Query) => {
  return postRequest<null>("/focus/insertOrUpdate", params);
};
//禁用导航栏
export const disableFocus = (ids: Query) => {
  return putRequest<null>(`/focus/disable/${ids}`);
};
//启用导航栏
export const enableFocus = (ids: Query) => {
  return putRequest<null>(`/focus/enable/${ids}`);
};
//删除导航栏
export const delFocus = (ids: Query) => {
  return deleteRequest<null>(`/focus/delByIds/${ids}`);
};

//根据店铺编号查询页面数据（店铺编号为0则为平台）
export const getPageData = (id: string | number) => {
  return getRequest<unknown>(`/page/get/${id}`);
};

//保存页面数据
export const savePageData = (params: Query) => {
  return postRequest<null>("/page/insertOrUpdate", params);
};
//获取分类列表数据
export const getArticleCategory = (parentId: Query) => {
  return getRequest<unknown>(`/article-category/${parentId}/all-children`);
};
//文章分类添加
export const saveArticleCategory = (params: Query) => {
  return postRequest<null>("/article-category", params);
};

//删除文章分类
export const delArticleCategory = (id: string | number) => {
  return deleteRequest<null>(`/article-category/${id}`);
};
//修改文章分类
export const updateArticleCategory = (params: Query, id: string | number) => {
  return putRequest<null>(`/article-category/update/${id}`, params);
};
//文章添加
export const saveArticle = (params: Query) => {
  return postRequest<null>("/other/article", params);
};
//文章修改
export const updateArticle = (params: Query) => {
  return putRequest<null>(`/other/article/update/${params.id}`, params);
};
//查看文章（公告/通知详情，渲染正文依赖 ArticleVO.content）
export const seeArticle = (id: string | number) => {
  return getRequest<ArticleDetailResponse>(`/other/article/${id}`);
};
//获取文章列表数据
export const getArticle = (params: Query) => {
  return getRequest<PageRows>("/other/article/getByPage", params);
};

//删除文章数据
export const delArticle = (ids: Query) => {
  return deleteRequest<null>(`/other/article/delByIds/${ids}`);
};
