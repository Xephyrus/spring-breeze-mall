/**
 * seller api 层通用类型。
 *
 * 与 manager 的 `src/types/api.ts` 对齐：
 * - `Query`      —— 查询/表单参数（后端接受的松散对象）
 * - `ApiParams`  —— 同 Query，保留别名以兼容 manager 的写法
 * - `ApiResult<T>` / `ApiPage<T>` —— 与后端 `ResultMessage` / `PageResult` 对齐
 *
 * 调用示例：
 *   getRequest<PageRows>("/goods/goods/getByPage", query)
 *   postRequest<null>("/goods/goods", params)
 */
import type { PageResult, ResultMessage } from "@spring-breeze/shared";

export type Query = Record<string, unknown>;

/** 同 Query，命名与 manager 对齐 */
export type ApiParams = Query;

/** 分页查询参数 */
export interface PageQuery extends Query {
  pageNumber?: number;
  pageSize?: number;
  keyword?: string;
  sort?: string;
  order?: string;
}

/** 无分页的 ResultMessage 返回 */
export type ApiResult<T = unknown> = ResultMessage<T>;

/** 分页列表返回（ResultMessage<PageResult<T>>） */
export type ApiPage<T = unknown> = ResultMessage<PageResult<T>>;

/** 主键类型：后端 id 既有 Long 也有 String */
export type Id = string | number;

export type { ResultMessage, PageResult } from "@spring-breeze/shared";
