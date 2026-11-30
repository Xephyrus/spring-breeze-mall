import { describe, expect, it } from "vitest";
import { formatPromotionCouponValidityHtml } from "./promotions";

/**
 * 优惠券有效期文案：活动券按领取后天数 / 起止时间 / 长期有效。
 * 错了列表会显示 "-" 或漏掉长期有效。
 */
describe("formatPromotionCouponValidityHtml", () => {
  it("空行返回 -", () => {
    expect(formatPromotionCouponValidityHtml(null)).toBe("-");
    expect(formatPromotionCouponValidityHtml(undefined)).toBe("-");
  });

  it("活动获取：领取后 N 天有效", () => {
    expect(
      formatPromotionCouponValidityHtml({ getType: "ACTIVITY", effectiveDays: 7 })
    ).toBe("领取后7天有效");
    expect(
      formatPromotionCouponValidityHtml({ getType: "ACTIVITY", effectiveDays: "3" })
    ).toBe("领取后3天有效");
    expect(
      formatPromotionCouponValidityHtml({ getType: "ACTIVITY", effectiveDays: 0 })
    ).toBe("-");
  });

  it("有起止时间时优先展示（含 br）", () => {
    expect(
      formatPromotionCouponValidityHtml({
        startTime: "2026-01-01",
        endTime: "2026-01-31",
      })
    ).toBe("2026-01-01<br/>2026-01-31");
  });

  it("活动 + DYNAMICTIME 且无天数/时间 → 长期有效", () => {
    expect(
      formatPromotionCouponValidityHtml({
        getType: "ACTIVITY",
        rangeDayType: "DYNAMICTIME",
      })
    ).toBe("长期有效");
  });
});
