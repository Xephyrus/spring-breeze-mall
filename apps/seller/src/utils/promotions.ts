/**
 * 营销活动相关的表格渲染函数与文案。
 *
 * 这些函数作为 Element Plus 表格列的 `formatter` / 自定义渲染使用，
 * 入参是 `h` 与 `{ row }`。
 */
import type { VNode } from "vue";

type H = (type: unknown, props?: unknown, children?: unknown) => VNode;

type RenderParams = { row: Record<string, unknown> };

/** 活动状态标签（NEW / START / END / CLOSE） */
export function promotionsStatusRender(h: H, params: RenderParams): VNode {
  let text = "未知";
  let color = "red";
  switch (params.row.promotionStatus) {
    case "NEW":
      text = "未开始";
      color = "geekblue";
      break;
    case "START":
      text = "已开始";
      color = "green";
      break;
    case "END":
      text = "已结束";
      color = "red";
      break;
    case "CLOSE":
      text = "已关闭";
      color = "red";
      break;
  }
  return h("div", [h("Tag", { props: { color } }, text)]);
}

/** 活动范围标签（ALL / 商品分类 / 店铺分类 / 指定商品） */
export function promotionsScopeTypeRender(h: H, params: RenderParams): VNode {
  let text = "未知";
  let color = "red";
  switch (params.row.scopeType) {
    case "ALL":
      text = "全品类";
      color = "default";
      break;
    case "PORTION_GOODS_CATEGORY":
      text = "商品分类";
      color = "yellow";
      break;
    case "PORTION_SHOP_CATEGORY":
      text = "店铺分类";
      color = "pink";
      break;
    case "PORTION_GOODS":
      text = "指定商品";
      color = "magenta";
      break;
  }
  return h("div", [h("Tag", { props: { color } }, text)]);
}

/** 会员优惠券状态标签（NEW / USED / EXPIRE / CLOSED） */
export function memberPromotionsStatusRender(h: H, status?: string): VNode {
  let text = "未知";
  let color = "red";
  switch (status) {
    case "NEW":
      text = "已领取";
      color = "geekblue";
      break;
    case "USED":
      text = "已使用";
      color = "green";
      break;
    case "EXPIRE":
      text = "已过期";
      color = "red";
      break;
    case "CLOSED":
      text = "已作废";
      color = "red";
      break;
  }
  return h("div", [h("Tag", { props: { color } }, text)]);
}

/** 优惠券行（活动时间 / 有效期需要的最小字段） */
export interface PromotionCouponRow {
  getType?: string;
  effectiveDays?: string | number;
  rangeDayType?: string;
  startTime?: string;
  endTime?: string;
  [key: string]: unknown;
}

/**
 * 优惠券「活动时间 / 有效期」文案
 * （活动获取券：effectiveDays 为领取后有效天数）
 */
export function formatPromotionCouponValidityHtml(row?: PromotionCouponRow | null): string {
  if (!row) return "-";
  if (row.getType === "ACTIVITY") {
    const days = row.effectiveDays;
    if (days !== undefined && days !== null && days !== "") {
      const n = Number(days);
      if (!Number.isNaN(n) && n > 0) {
        return `领取后${n}天有效`;
      }
    }
  }
  if (row.startTime && row.endTime) {
    return `${row.startTime}<br/>${row.endTime}`;
  }
  if (row.getType === "ACTIVITY" && row.rangeDayType === "DYNAMICTIME") {
    return "长期有效";
  }
  return "-";
}

