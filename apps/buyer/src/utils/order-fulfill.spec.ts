import { describe, expect, it } from "vitest";
import {
  getFulfillmentModeLabel,
  isNoDeliveryOrder,
  isNoDeliveryPackage,
} from "./order-fulfill";

/**
 * 买家端履约展示：无需配送判断与发货方式文案。
 * 错了会表现为物流轨迹空、或把「无需配送」显示成整单发货。
 */
describe("isNoDeliveryPackage", () => {
  it("NO_DELIVERY 或 logisticsRequired=false 视为无需配送", () => {
    expect(isNoDeliveryPackage({ fulfillmentMode: "NO_DELIVERY" })).toBe(true);
    expect(isNoDeliveryPackage({ logisticsRequired: false })).toBe(true);
    expect(isNoDeliveryPackage({ fulfillmentMode: "WHOLE" })).toBe(false);
    expect(isNoDeliveryPackage(null)).toBe(false);
  });
});

describe("isNoDeliveryOrder", () => {
  it("全部包裹无需配送才算整单无需配送", () => {
    expect(isNoDeliveryOrder(null)).toBe(false);
    expect(isNoDeliveryOrder([])).toBe(false);
    expect(
      isNoDeliveryOrder([
        { fulfillmentMode: "NO_DELIVERY" },
        { logisticsRequired: false },
      ])
    ).toBe(true);
    expect(
      isNoDeliveryOrder([{ fulfillmentMode: "NO_DELIVERY" }, { fulfillmentMode: "WHOLE" }])
    ).toBe(false);
  });
});

describe("getFulfillmentModeLabel", () => {
  it("已知模式映射中文；未知原样；空值用 -", () => {
    expect(getFulfillmentModeLabel("WHOLE")).toBe("整单发货");
    expect(getFulfillmentModeLabel("SPLIT")).toBe("拆单发货");
    expect(getFulfillmentModeLabel("NO_DELIVERY")).toBe("无需配送");
    expect(getFulfillmentModeLabel("CUSTOM")).toBe("CUSTOM");
    expect(getFulfillmentModeLabel()).toBe("-");
    expect(getFulfillmentModeLabel("")).toBe("-");
  });
});
