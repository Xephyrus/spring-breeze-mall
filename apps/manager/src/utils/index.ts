import * as regular from "./regular";

export { regular };

/**
 * 数组对象深拷贝
 * @param obj
 * @returns {*}
 */
export default function cloneObj<T = unknown>(obj: T): T | undefined {
  let newobj: unknown = Array.isArray(obj) ? [] : {};
  if (typeof obj !== "object") {
    return;
  } else if (window && window.JSON) {
    // 序列化再还原（str 只在这里用到，收进分支避免外层多余变量）
    const str = JSON.stringify(obj);
    newobj = JSON.parse(str);
  } else {
    const src = obj as Record<string, unknown>;
    for (const i in src) {
      (newobj as Record<string, unknown>)[i] =
        typeof src[i] === "object" ? cloneObj(src[i]) : src[i];
    }
  }
  return newobj as T;
}
