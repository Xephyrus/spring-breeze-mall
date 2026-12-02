/**
 * im 端 api 层通用类型。
 *
 * `Query` 用于查询/表单参数；`RequestOptions` 是 request 封装的第三个参数（超时、silent 等）。
 *
 * IM 历史接口同时使用 `data` 与 `result` 作为业务载荷字段，这里在共享
 * ResultMessage 上补 `data`，避免调用方大量 `.data` 报错。
 */
import type { ResultMessage as SharedResultMessage } from "@spring-breeze/shared";

export type Query = Record<string, unknown>;
/** 上传接口既接受普通对象也接受 FormData */
export type UploadBody = Query | FormData;

export type RequestOptions = Record<string, unknown>;

/** 商品详情参数（api/goods） */
export interface GoodsSkuQuery {
  goodsId: string | number;
  skuId: string | number;
}

/** IM 响应信封：兼容共享 ResultMessage + 历史 `data` 字段 */
export interface ResultMessage<T = unknown> extends SharedResultMessage<T> {
  data?: T;
}
