/**
 * buyer 端 api 层通用类型。
 *
 * 后端接口返回体是统一结构：`{ success, code, message, result }`。
 * 迁移期默认 `LooseValue`（对齐 manager），调用处需要精确类型时可显式传泛型。
 */
import type { LooseValue } from "./loose";

export interface BuyerResponse<T = LooseValue> {
  success: boolean;
  code?: number;
  message?: string;
  result: T;
}

/** 分页返回体 */
export interface PageResult<T = LooseValue> {
  total: number;
  records: T[];
  pages?: number;
  current?: number;
  size?: number;
}

/** 查询/表单参数：后端接受的松散对象 */
export type Query = Record<string, LooseValue>;

/** 主键：后端 id 既有 Long 也有 String */
export type Id = string | number;

/** 请求选项（部分接口允许调用方决定是否自己提示错误） */
export interface RequestOptions {
  skipMessage?: boolean;
  needToken?: boolean;
  optionalToken?: boolean;
  loading?: boolean;
  [key: string]: LooseValue;
}

export type { ResultMessage } from "@spring-breeze/shared";
