/**
 * buyer 端 VO 助手与迁移期兜底。
 *
 * - 具体业务形状优先从 `./domain` 引入（或经本文件再导出）。
 * - API 边界：`unknown` → `asObject` / `asPage` / `asArray` / `asVo` / `asDict`。
 * - `DynRow` / `VoRow` 仅作过渡；打开完整 strict 前按页替换为 domain 类型。
 */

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
 * 索引暂用 `any`，避免模板深属性在未开 strictNullChecks 时被 unknown 拖垮。
 */
export type VoRow = { id?: string | number; [key: string]: any };

/**
 * 动态值别名（迁移期 = any）。
 * 表单 / 分页参数 / 未建模接口行仍可用；新代码优先 domain VO。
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
 * 迁移期动态对象（内部仍是 any）。
 * 有真实 VO 后换成 `asVo<T>`，不要长期依赖。
 */
export function asDict(value: unknown): Record<string, any> {
  return asObject(value) as Record<string, any>;
}

export function asString(value: unknown, fallback = ""): string {
  if (value == null) return fallback;
  return String(value);
}

export function asNumber(value: unknown, fallback = 0): number {
  const n = Number(value);
  return Number.isFinite(n) ? n : fallback;
}
