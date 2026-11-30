import * as regular from "./regular";

export { regular };

/**
 * 数组对象深拷贝
 */
export default function cloneObj<T>(obj: T): T | undefined {
  if (typeof obj !== "object" || obj === null) {
    return;
  }
  if (typeof window !== "undefined" && window.JSON) {
    return JSON.parse(JSON.stringify(obj)) as T;
  }
  const newobj = (Array.isArray(obj) ? [] : {}) as T;
  for (const i in obj) {
    const value = obj[i];
    (newobj as Record<string, unknown>)[i as string] =
      typeof value === "object" && value !== null ? cloneObj(value) : value;
  }
  return newobj;
}
