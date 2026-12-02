/** 发货方式 */
export type FulfillmentMode = "WHOLE" | "SPLIT" | "NO_DELIVERY";

/** 电子卡券 / 虚拟商品类型 */
const NON_SHIPPABLE_ORDER_TYPES = ["E_COUPON", "VIRTUAL"];

/** 发货表单（拆单时 items 为勾选的商品） */
export interface FulfillForm {
  logisticsId?: string | number;
  logisticsNo?: string;
  deliveryRemark?: string;
  items?: Array<{ deliveryNum?: number; [key: string]: unknown }>;
  [key: string]: unknown;
}

/** 电子卡券 / 虚拟 / 自提订单不适用商家发货 */
export function isNonShippableOrder(order: Record<string, unknown> = {}): boolean {
  if (!order) return false;
  if (NON_SHIPPABLE_ORDER_TYPES.includes(String(order.orderType))) return true;
  return order.deliveryMethod === "SELF_PICK_UP";
}

export function canShowShipButton(
  allowOperation: Record<string, unknown> = {},
  order: Record<string, unknown> = {},
): boolean {
  return Boolean(allowOperation.ship) && !isNonShippableOrder(order);
}

export const FULFILLMENT_MODE_LABEL: Record<FulfillmentMode, string> = {
  WHOLE: "整单发货",
  SPLIT: "拆单发货",
  NO_DELIVERY: "无需配送",
};

/** 校验发货表单，返回错误文案；通过返回 null */
export function validateFulfillForm(mode: FulfillmentMode, form: FulfillForm): string | null {
  if (mode === "WHOLE" || mode === "SPLIT") {
    if (!form.logisticsId) return "请选择物流公司";
    if (!form.logisticsNo || !String(form.logisticsNo).trim()) return "请填写运单号";
  }
  if (mode === "NO_DELIVERY") {
    if (form.logisticsId || form.logisticsNo) return "无需配送不能填写物流信息";
    if (form.deliveryRemark && form.deliveryRemark.length > 500) {
      return "备注不能超过500字";
    }
  }
  if (mode === "SPLIT") {
    if (!form.items || !form.items.length) return "请至少选择一个商品";
    for (const item of form.items) {
      if (item.deliveryNum != null && item.deliveryNum <= 0) {
        return "发货数量必须大于0";
      }
    }
  }
  return null;
}

/** 包裹是否无需配送 */
export function isNoDeliveryPackage(pkg: Record<string, unknown> | null | undefined): boolean {
  if (!pkg) return false;
  return pkg.fulfillmentMode === "NO_DELIVERY" || pkg.logisticsRequired === false;
}

export function getFulfillmentModeLabel(mode?: string): string {
  return FULFILLMENT_MODE_LABEL[mode as FulfillmentMode] || mode || "-";
}

/** 根据订单状态与可操作项推导默认发货方式 */
export function resolveDefaultFulfillmentMode(
  allowOperation: Record<string, unknown> = {},
  orderStatus?: string,
): FulfillmentMode | null {
  if (orderStatus === "PARTS_DELIVERED") {
    return allowOperation.fulfillSplit ? "SPLIT" : null;
  }
  if (allowOperation.fulfillWhole) return "WHOLE";
  if (allowOperation.fulfillSplit) return "SPLIT";
  if (allowOperation.fulfillNoDelivery) return "NO_DELIVERY";
  return null;
}

/** 拆单发货：从勾选 id + 数量 map 生成 items（过滤无效数量） */
export function buildFulfillItems(
  selectedOrderItemIds: Array<string | number> = [],
  deliveryNumMap: Record<string, unknown> = {},
): Array<{ orderItemId: string | number; deliveryNum: number }> {
  return selectedOrderItemIds
    .map((orderItemId) => ({
      orderItemId,
      deliveryNum: Number(deliveryNumMap[String(orderItemId)]),
    }))
    .filter((item) => item.orderItemId && item.deliveryNum > 0);
}

/** 发货表单状态 → 提交 payload（与校验入参对齐） */
export function buildFulfillPayload(form: {
  fulfillmentMode: FulfillmentMode;
  logisticsId?: string | number;
  logisticsNo?: string;
  deliveryRemark?: string;
  selectedOrderItemIds?: Array<string | number>;
  deliveryNumMap?: Record<string, unknown>;
}): FulfillForm & { fulfillmentMode: FulfillmentMode } {
  const mode = form.fulfillmentMode;
  const payload: FulfillForm & { fulfillmentMode: FulfillmentMode } = {
    fulfillmentMode: mode,
  };
  if (mode === "WHOLE" || mode === "SPLIT") {
    payload.logisticsId = form.logisticsId;
    payload.logisticsNo = form.logisticsNo;
  }
  if (mode === "NO_DELIVERY") {
    const remark = (form.deliveryRemark || "").trim();
    if (remark) payload.deliveryRemark = remark;
  }
  if (mode === "SPLIT") {
    payload.items = buildFulfillItems(form.selectedOrderItemIds || [], form.deliveryNumMap || {});
  }
  return payload;
}

/* ------------------------------------------------------------------ *
 * 发货弹窗 UI 分支（条件渲染 / 提交前路径）
 * ------------------------------------------------------------------ */

/** 可选发货方式多于 1 个且非部分发货时，展示方式选择器 */
export function canShowFulfillModeSelector(
  orderStatus: string | undefined,
  allowOperation: Record<string, unknown> = {},
): boolean {
  if (orderStatus === "PARTS_DELIVERED") return false;
  return (
    [
      allowOperation.fulfillWhole,
      allowOperation.fulfillSplit,
      allowOperation.fulfillNoDelivery,
    ].filter(Boolean).length > 1
  );
}

/** 整单/拆单需要物流字段；无需配送不需要 */
export function shouldShowFulfillLogistics(mode: string): boolean {
  return mode !== "NO_DELIVERY";
}

/** 无需配送时展示配送说明 */
export function shouldShowFulfillRemark(mode: string): boolean {
  return mode === "NO_DELIVERY";
}

/** 拆单时展示勾选商品表 */
export function shouldShowSplitItems(mode: string): boolean {
  return mode === "SPLIT";
}

/** 提交前是否走 Element Plus 表单校验（无需配送只走纯校验） */
export function needsFulfillFormValidate(mode: string): boolean {
  return mode !== "NO_DELIVERY";
}

/** 包裹发货方式标签色 */
export function getFulfillmentTagType(mode?: string): "info" | "warning" | "primary" {
  if (mode === "NO_DELIVERY") return "info";
  if (mode === "SPLIT") return "warning";
  return "primary";
}

/**
 * 待发数量：优先 remainDeliverNumber；否则 购买数 - 已发数。
 * shippedNum 由页面汇总包裹后传入。
 */
export function getRemainingDeliveryNum(
  item: { remainDeliverNumber?: unknown; num?: unknown } | null | undefined,
  shippedNum = 0,
): number {
  if (item != null && item.remainDeliverNumber != null && item.remainDeliverNumber !== "") {
    const remain = Number(item.remainDeliverNumber);
    if (Number.isFinite(remain)) return Math.max(remain, 0);
  }
  const total = Number(item && item.num) || 0;
  return Math.max(total - shippedNum, 0);
}

/** 可发货行：有 id 且待发数量 > 0 */
export function filterDeliverableOrderItems<T>(
  items: T[] | null | undefined,
  getId: (item: T) => unknown,
  getRemaining: (item: T) => number,
): T[] {
  return (items || []).filter((item) => Boolean(getId(item)) && getRemaining(item) > 0);
}
