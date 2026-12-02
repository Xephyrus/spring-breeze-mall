/**
 * buyer 端常用 VO / 收窄助手。
 * 边界数据用 unknown 进入，在使用处经 asObject / asPage / asArray / asVo 收窄。
 */

/**
 * 通用行：未收敛模块的对象兜底。
 * 迁移期用 `any` 索引以兼容模板深属性；有真实 VO 后应换成具体接口。
 */
export type VoRow = { id?: string | number; [key: string]: any };

/**
 * 动态值别名（迁移期 = any）。
 * 用于表单字段、分页参数、接口行、原始类型混用处。
 * 新代码优先具体 VO / Query / string|number。
 */
export type DynRow = any;

/** 通用分页壳（对齐后端 Mybatis-Plus PageResult） */
export interface PageRows<T = unknown> {
  total: number;
  records: T[];
  pages?: number;
  current?: number;
  size?: number;
}

/** 将 unknown 收成普通对象（非对象则空对象） */
export function asObject(value: unknown): Record<string, unknown> {
  return value !== null && typeof value === "object" && !Array.isArray(value)
    ? (value as Record<string, unknown>)
    : {};
}

/** 将 unknown 断言为具体 VO（API 边界） */
export function asVo<T extends object>(value: unknown): T {
  return asObject(value) as T;
}

/** 将 unknown 收成分页结构 */
export function asPage<T = unknown>(value: unknown): PageRows<T> {
  const o = asObject(value);
  return {
    records: Array.isArray(o.records) ? (o.records as T[]) : [],
    total: Number(o.total) || 0,
    pages: o.pages != null ? Number(o.pages) : undefined,
    current: o.current != null ? Number(o.current) : undefined,
    size: o.size != null ? Number(o.size) : undefined,
  };
}

/** 将 unknown 收成数组 */
export function asArray<T = unknown>(value: unknown): T[] {
  return Array.isArray(value) ? (value as T[]) : [];
}

/**
 * 迁移期动态对象：字段可自由读取（内部仍是 any）。
 * 有真实 VO 后应换成 asVo<T>，不要长期依赖。
 */
export function asDict(value: unknown): Record<string, any> {
  return asObject(value) as Record<string, any>;
}

/** id 列表（优惠券 / 礼品卡凭证等） */
export type IdList = Array<string | number>;

/** 地区节点（省 / 市 / 区 / 街道） */
export type RegionNode = {
  id?: string | number;
  name?: string;
  level?: string;
  children?: RegionNode[];
  [key: string]: unknown;
};
