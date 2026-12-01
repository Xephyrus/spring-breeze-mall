/**
 * 商品类型与卡密履约的公共常量 / 工具（商家端）。
 *
 * 这些函数被商品列表、订单详情、售后页共用：
 * 判断「是不是电子卡券」、卡密履约状态文案、把订单行拍平成卡密列表。
 *
 * @author Mike
 * @date 2026-08-02
 */

/** 卡密商品 */
export const E_COUPON_GOODS_TYPE = "E_COUPON";
/** 预约商品 */
export const APPOINTMENT_GOODS_TYPE = "APPOINTMENT_GOODS";

/** 已知商品类型（后端可能还有其它值，函数入参按 string 处理） */
export type KnownGoodsType =
  | typeof E_COUPON_GOODS_TYPE
  | typeof APPOINTMENT_GOODS_TYPE
  | "VIRTUAL_GOODS"
  | "PHYSICAL_GOODS";

const GOODS_TYPE_LABEL: Record<string, string> = {
  E_COUPON: "电子卡券",
  APPOINTMENT_GOODS: "预约商品",
  VIRTUAL_GOODS: "虚拟商品",
  PHYSICAL_GOODS: "实物商品",
};

export function isECoupon(goodsType?: string | null): boolean {
  return goodsType === E_COUPON_GOODS_TYPE;
}

export function isAppointmentGoods(goodsType?: string | null): boolean {
  return goodsType === APPOINTMENT_GOODS_TYPE;
}

export function goodsTypeLabel(goodsType?: string | null): string {
  if (!goodsType) return "—";
  return GOODS_TYPE_LABEL[goodsType] || goodsType;
}

export function goodsTypeTagType(goodsType?: string | null): string {
  if (goodsType === E_COUPON_GOODS_TYPE) return "warning";
  if (goodsType === APPOINTMENT_GOODS_TYPE) return "success";
  if (goodsType === "VIRTUAL_GOODS") return "info";
  return "";
}

/** E_COUPON 活动库存提示 */
export function eCouponStockHint(goodsType?: string | null): string {
  if (!isECoupon(goodsType)) return "";
  return "库存来自卡池同步（quantity）";
}

/** 活动价下限：E_COUPON 允许 0 元 */
export function promotionPriceMin(goodsType?: string | null): number {
  return isECoupon(goodsType) ? 0 : 0.01;
}

/** 卡密履约状态（与后端一致） */
export const CARD_KEY_FULFILL_STATUS = {
  PENDING: "PENDING",
  DELIVERED: "DELIVERED",
  FAILED: "FAILED",
  NOT_APPLICABLE: "NOT_APPLICABLE",
} as const;

export type CardKeyFulfillStatus =
  (typeof CARD_KEY_FULFILL_STATUS)[keyof typeof CARD_KEY_FULFILL_STATUS];

export const CARD_KEY_FULFILL_STATUS_TEXT: Record<string, string> = {
  PENDING: "待发放",
  DELIVERED: "已发放",
  FAILED: "发放失败",
  NOT_APPLICABLE: "不适用",
};

export function cardKeyFulfillAlertType(
  status?: string | null,
): "info" | "success" | "warning" | "error" {
  const map: Record<string, "info" | "success" | "warning" | "error"> = {
    PENDING: "info",
    DELIVERED: "success",
    FAILED: "warning",
  };
  return (status && map[status]) || "info";
}

export function formatCardKeyFulfillStatus(status?: string | null): string {
  if (!status) return "—";
  return CARD_KEY_FULFILL_STATUS_TEXT[status] || status;
}

/** 订单行（卡密履约相关字段） */
export interface CardKeyOrderItem {
  id?: string | number;
  sn?: string;
  orderSn?: string;
  skuId?: string | number;
  goodsName?: string;
  goodsType?: string;
  isGift?: boolean;
  cardKeyFulfillStatus?: string;
  cardKeyFulfillMessage?: string;
  cardKeyDelivered?: boolean | number;
  cardKeys?: Array<Record<string, unknown>>;
  [key: string]: unknown;
}

/** 卡密履约行（拍平后的展示单元） */
export interface CardKeyFulfillLine {
  key?: string | number;
  goodsName?: string;
  status: string;
  message?: string;
  cardKeys: Array<Record<string, unknown>>;
  isGift: boolean;
}

export function resolveCardKeyFulfillMessage(line?: CardKeyFulfillLine | null): string {
  if (line?.message) return line.message;
  return formatCardKeyFulfillStatus(line?.status);
}

export function isCardKeyFulfillApplicable(item?: CardKeyOrderItem | null): boolean {
  if (!item) return false;
  const status = item.cardKeyFulfillStatus;
  if (status) return status !== CARD_KEY_FULFILL_STATUS.NOT_APPLICABLE;
  if (item.cardKeyDelivered != null || (item.cardKeys && item.cardKeys.length)) return true;
  return item.goodsType === E_COUPON_GOODS_TYPE;
}

function normalizeCardKeyFulfillLine(source: CardKeyOrderItem): CardKeyFulfillLine {
  const status =
    source.cardKeyFulfillStatus ||
    (source.cardKeyDelivered
      ? CARD_KEY_FULFILL_STATUS.DELIVERED
      : CARD_KEY_FULFILL_STATUS.PENDING);
  const cardKeys =
    status === CARD_KEY_FULFILL_STATUS.DELIVERED && source.cardKeyDelivered
      ? source.cardKeys || []
      : [];
  return {
    key: source.sn || source.orderSn || source.id || source.skuId,
    goodsName: source.goodsName,
    status,
    message: source.cardKeyFulfillMessage,
    cardKeys,
    isGift: !!source.isGift,
  };
}

/**
 * 汇总当前订单 orderItems 中的卡密履约行
 * （不含满赠子单；赠品卡密在赠品子单详情单独查看）
 */
export function collectCardKeyFulfillLines(
  orderItems: CardKeyOrderItem[] = [],
): CardKeyFulfillLine[] {
  const lines: CardKeyFulfillLine[] = [];
  for (const item of orderItems || []) {
    if (!isCardKeyFulfillApplicable(item)) continue;
    lines.push(normalizeCardKeyFulfillLine(item));
  }
  return lines;
}

export function orderHasCardKeySection(params: {
  orderItems?: CardKeyOrderItem[];
  isECouponOrder?: boolean;
} = {}): boolean {
  const { orderItems, isECouponOrder } = params;
  if (isECouponOrder) return true;
  if (collectCardKeyFulfillLines(orderItems).length > 0) return true;
  return (orderItems || []).some(
    (item) =>
      item.goodsType === E_COUPON_GOODS_TYPE ||
      (Array.isArray(item.cardKeys) && item.cardKeys.length > 0),
  );
}

/** 把卡密履约行拍平成卡密列表（只取「已发放」的行） */
export function flattenCardKeyFulfillLines(
  lines: CardKeyFulfillLine[] | null | undefined,
  withGoodsName = false,
): Array<Record<string, unknown>> {
  const rows: Array<Record<string, unknown>> = [];
  for (const line of lines || []) {
    if (line.status !== CARD_KEY_FULFILL_STATUS.DELIVERED) continue;
    for (const ck of line.cardKeys || []) {
      rows.push(withGoodsName ? { ...ck, goodsName: line.goodsName } : { ...ck });
    }
  }
  return rows;
}

/** 当前订单是否含已交付卡密（仅 orderItems） */
export function orderHasCardKeyContent(orderItems?: CardKeyOrderItem[]): boolean {
  return flattenCardKeyFulfillLines(collectCardKeyFulfillLines(orderItems)).length > 0;
}

export function flattenOrderCardKeys(
  orderItems?: CardKeyOrderItem[],
  withGoodsName = false,
): Array<Record<string, unknown>> {
  const lines = collectCardKeyFulfillLines(orderItems);
  if (lines.some((line) => line.status)) {
    return flattenCardKeyFulfillLines(lines, withGoodsName);
  }
  const rows: Array<Record<string, unknown>> = [];
  for (const item of orderItems || []) {
    if (!item.cardKeyDelivered || !item.cardKeys || !item.cardKeys.length) continue;
    for (const ck of item.cardKeys) {
      rows.push(withGoodsName ? { ...ck, goodsName: item.goodsName } : { ...ck });
    }
  }
  return rows;
}
