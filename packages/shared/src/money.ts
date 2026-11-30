/**
 * 金额展示格式化（manager / seller 共用，避免两端各写一份）。
 */

/** 货币千分位：2999 → "2,999.00"；空/非法 → "0.00" */
export function formatPrice(price: unknown): string {
  if (price === null || price === undefined || price === "") {
    return "0.00";
  }
  const num = typeof price === "number" ? price : Number(price);
  if (Number.isNaN(num)) {
    return "0.00";
  }
  return String(num.toFixed(2)).replace(/\B(?=(\d{3})+(?!\d))/g, ",");
}

/**
 * 金钱单位置换：2999 → "￥2,999.00"
 * @param location `before` 只要整数部分，`after` 只要小数两位
 */
export function unitPrice(val: unknown, unit?: string, location?: string): string {
  const price = formatPrice(val);
  if (location === "before") {
    return price.substring(0, price.length - 3);
  }
  if (location === "after") {
    return price.slice(-2);
  }
  return (unit || "") + price;
}
