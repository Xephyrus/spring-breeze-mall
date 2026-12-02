// 统一请求路径前缀在libs/axios.js中修改
import {
  getRequest,
  postRequest,
  putRequest,
  deleteRequest,
  postRequestWithNoForm,
  uploadFileRequest,
} from "@/libs/axios";
import { downloadBlob } from "@/utils/download-blob";
import type { Query } from "@/types/api";
import type { PageRows } from "@/types/vo/common";
// 获取数据字典
export const getDictData = "/dictData/getByType/";
// Websocket
export const ws = "/ws";

// 获取当前店铺分类
export const getShopGoodsLabelList = () => {
  return getRequest<unknown>(`/goods/label`);
};

// 添加当前店铺分类
export const addShopGoodsLabel = (params: Query) => {
  return postRequest<null>(`/goods/label`, params);
};

// 修改当前店铺分类
export const editShopGoodsLabel = (params: Query) => {
  return putRequest<null>(`/goods/label`, params);
};

// 删除当前店铺分类
export const delCategdelShopGoodsLabel = (id: string | number) => {
  return deleteRequest<null>(`/goods/label/${id}`);
};

//  根据goodsId分页获取商品列表
export const getQueryGoodsIdGoodsList = (goodsId: string | number) => {
  return getRequest<unknown[]>(`/goods/goods/sku/${goodsId}/list`);
};

//  获取商品分页列表
export const getGoodsSkuListDataSeller = (params: Query) => {
  return getRequest<unknown[]>("/goods/goods/sku/list", params);
};

//  获取商品品牌分页列表
export const getUserListData = (params: Query) => {
  return getRequest<PageRows>("/goods/brand/getByPage", params);
};
//  添加或修改品牌设置
export const insertOrUpdateBrand = (params: Query) => {
  return postRequest<null>("/goods/brand/insertOrUpdate", params);
};
// 启用品牌
export const enableBrand = (id: string | number, params: Query) => {
  return postRequest<null>(`/goods/brand/enable/${id}`, params);
};
// 禁用品牌
export const disableBrand = (id: string | number, params: Query) => {
  return postRequest<null>(`/goods/brand/disable/${id}`, params);
};
//根据分类id获取关联品牌
export const getCategoryBrandListData = (categoryId: Query, params: Query) => {
  return getRequest<unknown>(`/category/brand/${categoryId}`, params);
};
//保存获取关联品牌
export const saveCategoryBrand = (categoryId: Query, params: Query) => {
  return postRequest<null>(`/category/brand/${categoryId}`, params);
};
//获取所有可用品牌
export const getBrandListData = (params: Query) => {
  return getRequest<unknown[]>("/goods/brand/all", params);
};

// 获取店铺分类列表数据
export const getAllList = (id: string | number) => {
  return getRequest<unknown>(`/goods/label/get/${id}`);
};

//  添加商品分类
export const insertCategory = (params: Query) => {
  return postRequest<null>("/goods/category/insertCategory", params);
};
//  添加商品分类
export const updateCategory = (params: Query) => {
  return postRequest<null>("/goods/category/updateCategory", params);
};
//删除商品分类
export const delCategory = (id: string | number) => {
  return deleteRequest<null>(`/goods/category/del/${id}`);
};
// 启用分类
export const enableCategory = (id: string | number, type: string | number) => {
  return postRequest<null>(`/goods/category/enable/${id}`, type);
};
// 禁用分类
export const disableCategory = (id: string | number, type: string | number) => {
  return postRequest<null>(`/goods/category/disable/${id}`, type);
};

//  获取商品规格分页列表
export const getSpecListData = (params: Query) => {
  return getRequest<unknown[]>("/goods/spec/list", params);
};
//  添加或修改规格设置
export const insertOrUpdateSpec = (params: Query) => {
  return postRequest<null>("/goods/spec/edit", params);
};
//删除gUI个
export const delSpec = (id: string | number, params: Query) => {
  return deleteRequest<null>(`/goods/spec/del/${id}`, params);
};
//  获取商品规格值列表
// export const getSpecValuesListData = (id: string | number, params: Query) => {
//   return getRequest<unknown>(`/goods/spec-values/values/${id}`, params);
// };
//  添加商品规格值
// export const saveSpecValues = (id: string | number, params: Query) => {
//   return postRequest<null>(`/goods/spec-values/save/${id}`, params);
// };

// 查询某分类下的全部子分类列表
export const getGoodsCategory = (parentId: Query) => {
  return getRequest<unknown>(`/goods/category/${parentId}/all-children`);
};

//  获取商品sku分页列表
export const getGoodsSkuData = (params: Query) => {
  return getRequest<unknown[]>("/goods/goods/sku/list", params);
};

//  获取商品分页列表
export const getGoodsListData = (params: Query) => {
  return getRequest<unknown[]>("/goods/goods/list", params);
};
// 商品分组分页
export const getGoodsGroupByPage = (params: Query) => {
  return getRequest<PageRows>("/goods/goodsGroup/getByPage", params);
};
// 设定商品分组（批量）
export const addGoodsGroupItems = (groupId: string | number, goodsIds: Query) => {
  return postRequest<null>(`/goods/goodsGroup/${groupId}/goods`, {
    goodsIds: Array.isArray(goodsIds) ? goodsIds.join(",") : goodsIds,
  });
};
// 获取商品数量
export const getGoodsNumerData = (params: Query) => {
  return getRequest<unknown>("/goods/goods/goodsNumber", params);
};
//  获取待审核商品分页列表
export const getAuthGoodsListData = (params: Query) => {
  return getRequest<unknown[]>("/goods/auth/list", params);
};

//  审核商品
export const authGoods = (id: string | number, params: Query) => {
  return putRequest<null>(`/goods/${id}/auth`, params);
};

/**
 * 发布商品 查询商品品类 分级查询（商城商品品类）
 * @param ids
 * @param params
 * @returns {Promise<any>}
 */
export const getGoodsCategoryLevelList = (ids: Query, params: Query) => {
  return getRequest<unknown>(`/goods/category/${ids}/children`, params);
};

// 获取全部经营类目
export const getGoodsCategoryAll = () => {
  return getRequest<unknown[]>(`/goods/category/all`);
};

// 兼容旧页面的分类树命名
export const getCategoryTree = getGoodsCategoryAll;

// 获取当前店铺分类
export const getShopGoodsLabelListSeller = () => {
  return getRequest<unknown>(`/goods/label`);
};

//查询分类绑定参数信息
export const getCategoryParamsListData = (id: string | number, params: Query) => {
  return getRequest<unknown>(`/goods/categoryParameters/${id}`, params);
};
//查询商品绑定参数信息
export const getCategoryParamsByGoodsId = (
  goodsId: string | number,
  categoryId: string | number,
) => {
  return getRequest<unknown>(`/goods/parameters/${goodsId}/${categoryId}`);
};
//更新或者保存参数
export const insertOrUpdateParams = (params: Query) => {
  return postRequest<null>("/goods/parameters/save", params);
};
//删除参数
export const deleteParams = (id: string | number, params: Query) => {
  return deleteRequest<null>(`/goods/parameters/${id}`, params);
};
//更新或者保存参数组
export const insertOrUpdateParamsGroup = (params: Query) => {
  return postRequest<null>("/goods/categoryParameters/save", params);
};
//删除参数组
export const deleteParamsGroup = (id: string | number, params: Query) => {
  return deleteRequest<null>(`/goods/categoryParameters/${id}`, params);
};

//获取sku列表
export const getSkuPage = (params: Query) => {
  return getRequest<PageRows>(`/goodsSku/getByPage`, params);
};

//  获取商品规格分页列表
export const getSpecListSellerData = (params: Query) => {
  return getRequest<unknown>("/goods/spec/page", params);
};
//  添加或修改规格设置
export const insertSpecSeller = (params: Query) => {
  return postRequest<null>("/goods/spec", params);
};

//  导出商品库存
export const queryExportStock = (params: Query) => {
  return getRequest<Blob>(`/goods/goods/queryExportStock`, params, "blob");
};

// 下载商品库存导入模板
export const downloadStockTemplate = () => {
  return getRequest<Blob>(`/goods/goods/downloadStockTemplate`, {}, "blob");
};

// 上传商品库存列表
export const importStockExcel = (params: Query) => {
  return postRequestWithNoForm<null>(`/goods/goods/importStockExcel`, params);
};

//  更新商品库存
export const updateGoodsSkuStocks = (params: Query) => {
  return putRequest<null>("/goods/goods/update/stocks", params, {
    "Content-Type": "application/json",
  });
};
// 更新商品库存预警
export const updateGoodsAlertStocks = (params: Query) => {
  return putRequest<null>("/goods/goods/update/alert/stocks", params, {
    "Content-Type": "application/json",
  });
};

//  获取商品分页列表
export const getGoodsListDataSeller = (params: Query) => {
  return getRequest<unknown[]>("/goods/goods/list", params);
};
//  获取商品告警分页列表
export const getGoodsListDataByStockSeller = (params: Query) => {
  return getRequest<unknown>("/goods/goods/list/stock", params);
};
//  获取商品详情
export const getGoods = (id: string | number) => {
  return getRequest<unknown>(`/goods/goods/get/${id}`);
};
// 上架商品
export const upGoods = (params: Query) => {
  return putRequest<null>(`/goods/goods/up`, params);
};
// 删除商品
export const deleteGoods = (params: Query) => {
  return putRequest<null>(`/goods/goods/delete`, params);
};
//  下架商品
export const lowGoods = (params: Query) => {
  return putRequest<null>(`/goods/goods/under`, params);
};

// 定时上下架商品
export const cancelGoodsMarketSchedule = (goodsId: string | number, status: string | number) => {
  return deleteRequest<null>(`/goods/goods/schedule/market/${goodsId}`, { status });
};

export const scheduleGoodsMarket = (params: Query) => {
  return postRequest<null>(`/goods/goods/schedule/market`, params, {
    "Content-Type": "application/json",
  });
};

// 获取商品单位列表
export const getGoodsUnitList = (params: Query) => {
  return getRequest<unknown>(`/goods/goodsUnit`, params);
};
//根据分类id获取关联品牌
export const getCategoryBrandListDataSeller = (categoryId: Query, params: Query) => {
  return getRequest<unknown>(`/goods/category/${categoryId}/brands`, params);
};

export function createGoods(params: Query) {
  return postRequest<null>("/goods/goods/create", params, {
    "Content-Type": "application/json",
  });
}

export function editGoods(goodsId: string | number, params: Query) {
  return putRequest<null>(`/goods/goods/update/${goodsId}`, params, {
    "Content-Type": "application/json",
  });
}

// 获取草稿商品分页列表
export const getDraftGoodsListData = (params: Query) => {
  return getRequest<unknown>("/goods/draftGoods/page", params);
};

// 获取草稿商品详情
export const getDraftGoodsDetail = (id: string | number) => {
  return getRequest<unknown>(`/goods/draftGoods/${id}`);
};

// 保存草稿商品
export function saveDraftGoods(params: Query) {
  return postRequest<null>("/goods/draftGoods/save", params, {
    "Content-Type": "application/json",
  });
}

// 删除草稿商品
export const deleteDraftGoods = (id: string | number) => {
  return deleteRequest<null>(`/goods/draftGoods/${id}`);
};

//查询分类绑定参数信息
export const getCategoryParamsListDataSeller = (id: string | number, params: Query) => {
  return getRequest<unknown>(`/goods/categoryParameters/${id}`, params);
};

//批量设置运费模板
export const batchShipTemplate = (params: Query) => {
  return putRequest<null>(`/goods/goods/freight`, params);
};

// 获取订单统计图表
export const getOrderChart = (params: Query) => {
  return getRequest<unknown>(`/statistics/order`, params);
};

// 订单统计概览
export const getOrderOverView = (params: Query) => {
  return getRequest<unknown>(`/statistics/order/overview`, params);
};

// 统计相关订单统计

export const statisticsOrderList = (params: Query) => {
  return getRequest<unknown>(`/statistics/order/order`, params);
};

// 统计相关退单统计

export const statisticsOrderRefundList = (params: Query) => {
  return getRequest<unknown>(`/statistics/order/refund`, params);
};

// 获取行业统计列表
export const goodsCategoryStatistics = (params: Query) => {
  return getRequest<unknown>(`/statistics/goods/getCategoryByPage`, params);
};

// 获取统计列表,排行前一百的数据
export const goodsStatistics = (params: Query) => {
  return getRequest<unknown>(`/statistics/goods`, params);
};

// 获取退款统计列表
export const refundStatistics = (params: Query) => {
  return getRequest<PageRows>(`/statistics/refund/order/getByPage`, params);
};

// 获取退款统计金额
export const refundPriceStatistics = (params: Query) => {
  return getRequest<unknown>(`/statistics/refund/order/getPrice`, params);
};

//下载结算单
export const downLoadGoods = () => {
  return getRequest<Blob>(`/goods/import/downLoad`, {}, "blob");
};

// 上传待发货的订单列表
export const uploadGoodsExcel = (params: Query) => {
  return postRequestWithNoForm<null>(`/goods/import/import`, params);
};

/**
 * 下载商品批量导入（多规格）模板（v2，同步文件流）
 * @returns {Promise<void>} 成功时直接触发浏览器下载「商品导入模板.xlsx」
 */
export const downloadGoodsImportTemplate = async () => {
  const blob = await getRequest<Blob>("/goods/import/downLoad/v2", {}, "blob");
  downloadBlob(blob, "商品导入模板.xlsx");
};

/**
 * 批量导入商品（多规格）Excel（v2）
 * @param {File} file 待导入的 .xlsx 文件，multipart 字段名 files
 * @returns {Promise<any>} 返回 {success, result: {successCount, failCount, failList: [{goodsNo, rows, reason}]}}
 */
export const importGoodsExcel = (file: Blob) => {
  const formData = new FormData();
  formData.append("files", file);
  return uploadFileRequest<string>("/goods/import/import/v2", formData);
};
