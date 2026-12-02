/**
 * buyer 端 VO 助手与迁移期兜底。
 *
 * - 具体业务形状优先从 `./domain` 引入（或经本文件再导出）。
 * - API 边界：`unknown` → `asObject` / `asPage` / `asArray` / `asVo` / `asDict`。
 * - `VoRow` 仅作过渡兜底；B5b 打开 `noImplicitAny` 前继续收窄参数与局部变量。
 */

import type { Id } from "./domain";

export type {
  AddressRow,
  AfterSaleRow,
  ArticleCategory,
  ArticleRow,
  CartGoods,
  CartShop,
  CategoryNode,
  CollectRow,
  ComplainRow,
  CouponRow,
  DecorateRow,
  DecorateSelected,
  GiftCardRow,
  GoodsSku,
  Id,
  IdList,
  InvoiceRow,
  LogisticsCompany,
  LoginForm,
  MediaItem,
  MemberBenefit,
  MemberGrade,
  MemberGradeDetail,
  MemberInfo,
  MemberMessage,
  OrderItem,
  OrderRow,
  PageData,
  PageQuery,
  PayTradeDetail,
  PointGoodsRow,
  PointSummary,
  PriceDetail,
  PromotionMap,
  RechargeRow,
  RegionNode,
  ShopEntryForm,
  SmsLoginForm,
  SpecOption,
  StoreRow,
  TokenPair,
  VerifyPuzzle,
  WalletLogRow,
  WithdrawRow,
} from "./domain";

/**
 * 通用行兜底（迁移期）。
 * 索引暂用 `any`；新代码优先具体 domain VO。B5a 已清零页内 `DynRow` 引用。
 */
export type VoRow = { id?: string | number; [key: string]: unknown };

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
 * 迁移期动态对象（内部仍是 any）。
 * 有真实 VO 后换成 `asVo<T>`，不要长期依赖。
 */
export function asDict(value: unknown): Record<string, unknown> {
  return asObject(value);
}

/** 把 unknown 收成 id（字符串或数字），其它形态返回 undefined */
export function asId(value: unknown): Id | undefined {
  if (typeof value === "string" || typeof value === "number") return value;
  if (value == null) return undefined;
  const inner = asObject(value).id;
  return typeof inner === "string" || typeof inner === "number" ? inner : undefined;
}

export function asString(value: unknown, fallback = ""): string {
  if (value == null) return fallback;
  return String(value);
}

export function asNumber(value: unknown, fallback = 0): number {
  const n = Number(value);
  return Number.isFinite(n) ? n : fallback;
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
