import { describe, expect, it } from "vitest";
import { mount } from "@vue/test-utils";
import PriceColorScheme from "./price-color-scheme.vue";

/**
 * 价格色展示：空值兜底、单位拼接、颜色优先用 prop 再回退 $mainColor。
 * 列表/详情金额展示直接依赖它，错了用户立刻看见。
 */
function mountPrice(
  props: Record<string, unknown> = {},
  mainColor = ""
) {
  return mount(PriceColorScheme, {
    props,
    global: {
      config: {
        // 生产环境 main.js 会挂 $mainColor；这里给空串避免 Vue warn
        globalProperties: { $mainColor: mainColor },
      },
    },
  });
}

describe("price-color-scheme", () => {
  it("正常金额按单位格式化", () => {
    const wrapper = mountPrice({ value: 1234.5, unit: "￥" });
    expect(wrapper.text()).toContain("￥1,234.50");
  });

  it("null / 空串 / \"null\" 统一显示单位 + 0.00", () => {
    expect(mountPrice({ value: null }).text()).toContain("￥0.00");
    expect(mountPrice({ value: "" }).text()).toContain("￥0.00");
    expect(mountPrice({ value: "null", unit: "$" }).text()).toContain("$0.00");
  });

  it("dot 前缀与 default slot 一并渲染", () => {
    const wrapper = mount(PriceColorScheme, {
      props: { value: 10, dot: "起" },
      slots: { default: " /件" },
      global: {
        config: { globalProperties: { $mainColor: "" } },
      },
    });
    expect(wrapper.text()).toContain("起");
    expect(wrapper.text()).toContain("￥10.00");
    expect(wrapper.text()).toContain("/件");
  });

  it("color prop 优先于 $mainColor；无色时仅保留 customStyle", () => {
    const withProp = mountPrice(
      { value: 1, color: "#111", customStyle: { fontWeight: "700" } },
      "#ff0000"
    );
    expect(withProp.attributes("style")).toContain("color: rgb(17, 17, 17)");
    expect(withProp.attributes("style")).toContain("font-weight: 700");

    const withGlobal = mountPrice({ value: 1 }, "#00ff00");
    expect(withGlobal.attributes("style")).toContain("color: rgb(0, 255, 0)");

    const plain = mountPrice({ value: 1, customStyle: { fontSize: "12px" } });
    expect(plain.attributes("style") || "").not.toContain("color:");
    expect(plain.attributes("style")).toContain("font-size: 12px");
  });
});
