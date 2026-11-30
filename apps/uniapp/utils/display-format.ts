/**
 * 纯展示格式化（从 filters 抽出，便于 Node 脚本单测）。
 * filters.ts 继续 re-export，调用方不用改。
 */

/** 脱敏姓名 */
export function noPassByName(str?: string | null): string {
  if (null != str && str != undefined) {
    if (str.length <= 3) {
      return "*" + str.substring(1, str.length);
    } else if (str.length > 3 && str.length <= 6) {
      return "**" + str.substring(2, str.length);
    } else if (str.length > 6) {
      return str.substring(0, 2) + "****" + str.substring(6, str.length);
    }
  }
  return "";
}

/** 清除字符串里的所有逗号 */
export function clearStrComma(str: string): string {
  return str.replace(/,/g, "");
}

/** 格式化价格  1999 --> ["1999","00"] */
export function goodsFormatPrice(val?: number | string | null): string[] | undefined | null {
  if (typeof val === "undefined") {
    return val;
  }
  const valNum = new Number(val);
  return valNum.toFixed(2).split(".");
}

/** 售后状态文案 */
export function serviceStatusList(val: string): string {
  const statusList: Record<string, string> = {
    APPLY: "申请售后",
    PASS: "通过售后",
    REFUSE: "拒绝售后",
    BUYER_RETURN: "买家退货，待卖家收货",
    SELLER_RE_DELIVERY: "商家换货/补发",
    SELLER_CONFIRM: "卖家确认收货",
    SELLER_TERMINATION: "卖家终止售后",
    BUYER_CONFIRM: "买家确认收货",
    BUYER_CANCEL: "买家取消售后",
    WAIT_REFUND: "等待平台退款",
    COMPLETE: "完成售后",
  };
  return statusList[val];
}

/** 格式化商品规格展示（兼容 SKU JSON 与纯文本） */
export function formatGoodsSpecs(specs?: unknown): string {
  if (specs === null || specs === undefined) {
    return "默认";
  }
  const trimmed = String(specs).trim();
  if (!trimmed) {
    return "默认";
  }
  if (!trimmed.startsWith("{") && !trimmed.startsWith("[")) {
    return trimmed;
  }
  try {
    const data = JSON.parse(trimmed);
    if (!data || typeof data !== "object" || Array.isArray(data)) {
      return trimmed;
    }
    const parts: string[] = [];
    Object.keys(data).forEach((key) => {
      if (key === "images") {
        return;
      }
      const value = (data as Record<string, unknown>)[key];
      if (value === null || value === undefined || value === "") {
        return;
      }
      if (typeof value === "object") {
        return;
      }
      const text = String(value).trim();
      if (text) {
        parts.push(text);
      }
    });
    return parts.length ? parts.join(" ") : "默认";
  } catch (e) {
    return "默认";
  }
}

/** 订单状态文案 */
export function orderStatusList(val: string): string {
  const map: Record<string, string> = {
    UNDELIVERED: "待发货",
    UNPAID: "未付款",
    PAID: "已付款",
    PARTS_DELIVERED: "部分发货",
    DELIVERED: "已发货",
    CANCELLED: "已取消",
    COMPLETED: "已完成",
    COMPLETE: "已完成",
    TAKE: "待核验",
    STAY_PICKED_UP: "待自提",
  };
  return map[val];
}

/** 商品列表/详情的单价展示（单品立减用服务端活动价） */
export function goodsDisplayPrice(
  goods?: { promotionMap?: Record<string, unknown>; promotionPrice?: number | string; price?: number | string },
  promotions: Record<string, unknown> | undefined = goods?.promotionMap
): number | string | undefined {
  const hasSingle =
    promotions && Object.keys(promotions).some((key) => key.startsWith("SINGLE_REDUCTION-"));
  return hasSingle && Number(goods?.promotionPrice) > 0 ? goods?.promotionPrice : goods?.price;
}
