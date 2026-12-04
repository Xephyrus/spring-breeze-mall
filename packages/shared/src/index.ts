export type { ResultMessage, PageResult, ApiErrorLike } from "./types";
export type * from "./models";

export function isResultSuccess<T>(
  data: { success?: boolean; result?: T } | null | undefined
): data is { success: true; result: T } {
  return Boolean(data && data.success);
}

// 共享工具（各端行为一致，避免维护三份副本）
export { setStore, getStore, removeStore } from "./storage";
export * as regexp from "./regexp";
export {
  validatePassword,
  validateMobile,
  validateIDCard,
  isInteger,
  isMoney,
  type RuleValidator,
  type ValidateCallback,
} from "./validators";

// axios 客户端工厂：差异点通过 hooks 注入
export { createHttpClient } from "./http";
export type { HttpClient, HttpClientHooks, HttpClientOptions } from "./http";

// 富文本 HTML 白名单清洗：统一给 v-html 用，避免存储型 XSS
export { sanitizeHtml, sanitizeHtmlStrict } from "./sanitize";

// 金额展示（manager / seller 价格组件与 filters 共用）
export { formatPrice, unitPrice } from "./money";

// 隐私展示
export { secrecyMobile } from "./privacy";

// PC 装修画布：自动清空白行 / 超宽拆行 / 邻行合并
export {
  normalizeDecorationRows,
  DECORATE_ROW_WIDTH_LIMIT,
  compWidthRatio,
  type NormalizeRowLike,
  type NormalizeRowCompLike,
} from "./decorate-normalize-rows";
