/**
 * 跨模块共用的 VO 类型（seller）。
 *
 * 与 manager 的 `src/types/vo/common.ts` 保持一致：api 层要标返回类型，
 * 就得有一份能被 import 的权威定义，而不是每个页面各写一遍。
 */

/** 通用分页返回（对应后端 PageResult） */
export type PageRows<T = unknown> = {
  records: T[];
  total: number;
  current?: number;
  size?: number;
  pages?: number;
};

/** 分类树节点（商品分类 / 店铺分类共用） */
export type CategoryNode = {
  id?: string | number;
  name?: string;
  level?: number;
  parentId?: string | number;
  sortOrder?: number;
  commissionRate?: number;
  image?: string;
  children?: CategoryNode[];
};

/** 地区节点（省 / 市 / 区 / 街道） */
export type RegionNode = {
  id?: string | number;
  name?: string;
  level?: string;
  children?: RegionNode[];
};

/**
 * API 边界收窄助手：`unknown` → 具体形状。
 *
 * 与 buyer / manager 的同名函数保持一致，四端用同一套词汇：
 * - `asObject`：unknown → Record<string, unknown>（非对象返回空对象）
 * - `asArray`：unknown → T[]（非数组返回空数组）
 * - `asPage`：unknown → PageRows<T>
 * - `asVo`：unknown → T（调用方给出真实 VO）
 * - `asString` / `asNumber` / `asId`：标量收窄
 *
 * 注意：这些函数**不是**万能类型 —— 返回值都是具体的，读字段仍需调用方给形状。
 */
export function asObject(value: unknown): Record<string, unknown> {
  return value !== null && typeof value === "object" && !Array.isArray(value)
    ? (value as Record<string, unknown>)
    : {};
}

export function asArray<T = unknown>(value: unknown): T[] {
  return Array.isArray(value) ? (value as T[]) : [];
}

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

export function asVo<T extends object>(value: unknown): T {
  return asObject(value) as T;
}

export function asString(value: unknown, fallback = ""): string {
  if (value == null) return fallback;
  return String(value);
}

export function asNumber(value: unknown, fallback = 0): number {
  const n = Number(value);
  return Number.isFinite(n) ? n : fallback;
}

export function asId(value: unknown): string | number | undefined {
  if (typeof value === "string" || typeof value === "number") return value;
  if (value == null) return undefined;
  const inner = asObject(value).id;
  return typeof inner === "string" || typeof inner === "number" ? inner : undefined;
}

/**
 * API 返回值的宽松类型（**全仓唯一允许的宽松点**）。
 *
 * 后端返回的 JSON 形状由契约决定、且会随版本扩容，逐个接口写 VO 成本高、收益低。
 * 所以 **api 边界**统一用它：
 * - 允许按需读取任意字段（读出来是 `unknown`，不会静默变成 any）；
 * - 需要具体形状时，调用方用 `asVo<T>` / `asPage<T>` / `asArray<T>` 收窄。
 *
 * 注意：它只用于 api 边界。业务类型（领域 VO、组件 props、store 状态）仍然禁止万能类型 ——
 * 那是真正会被到处读写、也最该有约束的地方。
 */
export type ApiPayload = Record<string, unknown>;
