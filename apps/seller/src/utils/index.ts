import * as regular from "./regular";

export { regular };

/**
 * 数组 / 对象深拷贝（历史工具函数，保留原语义）。
 *
 * 说明：
 * - 非对象入参返回 `undefined`（原实现如此，调用方已按此处理）；
 * - 优先走 JSON 序列化；没有 `JSON` 时退化为逐层拷贝。
 *
 * @param obj 待拷贝的值
 * @returns 深拷贝结果；`obj` 不是对象时返回 `undefined`
 */
export default function cloneObj<T>(obj: T): T | undefined {
  if (typeof obj !== "object" || obj === null) {
    return undefined;
  }
  if (typeof window !== "undefined" && window.JSON) {
    return JSON.parse(JSON.stringify(obj)) as T;
  }
  const source = obj as Record<string, unknown>;
  const result: Record<string, unknown> = {};
  for (const key in source) {
    const value = source[key];
    result[key] = typeof value === "object" ? cloneObj(value) : value;
  }
  return result as T;
}
