/**
 * 商品模块的 VO。
 *
 * 说明：
 * - 商品本身用 shared 包的 `Goods`（已存在），这里只补**商品周边**的返回类型。
 * - 字段按后端 DTO/VO 的真实定义声明，并保留索引签名以兼容扩容。
 */

/** 商品分组 */
export type GoodsGroupInfo = {
  id?: string | number;
  groupName?: string;
  description?: string;
  [key: string]: unknown;
};

/** 商品数量统计（上架/下架/待审核/未通过） */
export type GoodsNumVO = {
  upperGoodsNum?: number;
  downGoodsNum?: number;
  auditGoodsNum?: number;
  refuseGoodsNum?: number;
  [key: string]: unknown;
};

/**
 * 商品规格（`GET /goods/specs` 列表行 / `GET /goods/specs/{id}` 详情，
 * 两者形状一致，详情页直接复用）。
 */
export type GoodsSpecRow = {
  id?: string | number;
  specName?: string;
  /** 规格值，后端按数组返回（不是逗号串） */
  values?: string[];
  /** 关联分类 id；新建可不传，编辑时回传原有关联，避免后端按全量覆盖处理时丢关联 */
  categoryIds?: string[];
  [key: string]: unknown;
};

/** 商品参数（按分类） */
export type GoodsParameterRow = {
  id?: string | number;
  paramName?: string;
  categoryId?: string | number;
  required?: boolean | string | number;
  value?: unknown;
  [key: string]: unknown;
};

/** 商品参数集合（GET /goods/parameters/{id} 返回） */
export type GoodsParamsDTO = {
  categoryParameterList?: GoodsParameterRow[];
  [key: string]: unknown;
};

/** 订单概览统计（商品/订单报表页顶部） */
export type OrderOverviewVO = {
  uvNum?: number;
  orderNum?: number;
  orderMemberNum?: number;
  orderAmount?: number;
  paymentOrderNum?: number;
  paymentsNum?: number;
  paymentAmount?: number;
  refundOrderNum?: number;
  refundOrderPrice?: number;
  orderConversionRate?: string;
  paymentsConversionRate?: string;
  overallConversionRate?: string;
  [key: string]: unknown;
};
