/**
 * im 端的领域类型（会话 / 消息 / 联系人等）。
 *
 * 之前 `types/loose.ts` 用 `LooseValue = any` 兜底，等于关闭检查；
 * 这里给出真实形状，字段只能来自后端契约与页面实际用法。
 * API 边界的 `unknown` 用本文件的 `asVo` / `asArray` 等收窄。
 */

/** id 既可能是字符串也可能是数字 */
export type Id = string | number;

/** 把 unknown 收成普通对象（非对象返回空对象） */
export function asObject(value: unknown): Record<string, unknown> {
  return value !== null && typeof value === "object" && !Array.isArray(value)
    ? (value as Record<string, unknown>)
    : {};
}

/** 把 unknown 断言为具体 VO（API 边界） */
export function asVo<T extends object>(value: unknown): T {
  return asObject(value) as T;
}

/** 把 unknown 收成数组 */
export function asArray<T = unknown>(value: unknown): T[] {
  return Array.isArray(value) ? (value as T[]) : [];
}

/** 把 unknown 收成字符串 */
export function asString(value: unknown, fallback = ""): string {
  if (value == null) return fallback;
  return String(value);
}

/** 把 unknown 收成数字 */
export function asNumber(value: unknown, fallback = 0): number {
  const n = Number(value);
  return Number.isFinite(n) ? n : fallback;
}