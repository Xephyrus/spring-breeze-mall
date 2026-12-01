/**
 * 统计报表的共享类型（statistics 下各图表页共用）。
 *
 * 这些页面都吃同一套查询参数（搜索类型 / 年月 / 自定义日期区间），
 * 也都会把接口结果喂给 G2 图表，所以参数与数据行的类型放在这里统一维护。
 */

/** 报表查询条件 */
export interface ReportQuery {
  /** LAST_SEVEN / LAST_MONTH / YEAR / CUSTOM … */
  searchType?: string;
  /** 自定义区间查询时的日期类型 */
  reportDateType?: string;
  queryDate?: string;
  startTime?: string;
  endTime?: string;
  year?: string;
  month?: string;
  shopId?: string;
  type?: string;
  pageNumber?: number;
  pageSize?: number;
  [key: string]: unknown;
}

/** 流量统计行 */
export interface TrafficRow {
  date?: string;
  uvNum?: number;
  pvNum?: number;
  [key: string]: unknown;
}

/** 图表散点（G2 的 data 数组元素） */
export interface ChartPoint {
  date?: string;
  /** 图例 */
  title?: string;
  /** 绘图用的值 */
  pv?: number;
  uvNum?: number;
  pvNum?: number;
  [key: string]: unknown;
}

/** 商品对比 / 销量汇总行 */
export interface GoodsReportRow {
  goodsName?: string;
  goodsId?: string | number;
  num?: number;
  price?: number | string;
  amount?: number | string;
  [key: string]: unknown;
}

/** 订单报表行 */
export interface OrderReportRow {
  orderSn?: string;
  clientType?: string;
  orderStatus?: string;
  flowPrice?: number | string;
  createTime?: string;
  [key: string]: unknown;
}

/** 店铺业绩行 */
export interface StorePerformanceRow {
  storeName?: string;
  orderNum?: number;
  salesAmount?: number | string;
  [key: string]: unknown;
}
