import { describe, expect, it } from "vitest";
import { mount } from "@vue/test-utils";
import PriceColorScheme from "./price-color-scheme.vue";

/**
 * 商家端价格色展示（与 manager 独立副本）：空值兜底、单位、颜色优先级。
 */
function mountPrice(props: Record<string, unknown> = {}, mainColor = "") {
  return mount(PriceColorScheme, {
    props,
    global: {
      config: { globalProperties: { $mainColor: mainColor } },
    },
  });
}

describe("seller price-color-scheme", () => {
  it("正常金额按单位格式化", () => {
    expect(mountPrice({ value: 99.5, unit: "￥" }).text()).toContain("￥99.50");
  });

  it("null / 空串 / \"null\" 统一显示单位 + 0.00", () => {
    expect(mountPrice({ value: null }).text()).toContain("￥0.00");
    expect(mountPrice({ value: "" }).text()).toContain("￥0.00");
    expect(mountPrice({ value: "null", unit: "$" }).text()).toContain("$0.00");
  });

  it("color prop 优先于 $mainColor", () => {
    const withProp = mountPrice({ value: 1, color: "#111" }, "#ff0000");
    expect(withProp.attributes("style")).toContain("color: rgb(17, 17, 17)");

    const withGlobal = mountPrice({ value: 1 }, "#00ff00");
    expect(withGlobal.attributes("style")).toContain("color: rgb(0, 255, 0)");
  });
});
