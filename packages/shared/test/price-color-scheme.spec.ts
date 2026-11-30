import { describe, expect, it } from "vitest";
import { mount } from "@vue/test-utils";
import type { App } from "vue";
import PriceColorScheme from "../src/components/PriceColorScheme.vue";

function withMainColor(mainColor: string) {
  return {
    install(app: App) {
      app.config.globalProperties.$mainColor = mainColor;
    },
  };
}

function mountPrice(
  props: Record<string, unknown> = {},
  mainColor = "",
  options: { slots?: Record<string, string> } = {}
) {
  return mount(PriceColorScheme, {
    props,
    slots: options.slots,
    global: { plugins: [withMainColor(mainColor)] },
  });
}

describe("PriceColorScheme", () => {
  it("formats amount with unit", () => {
    expect(mountPrice({ value: 1234.5, unit: "￥" }).text()).toContain("￥1,234.50");
  });

  it("null / empty / \"null\" → unit + 0.00", () => {
    expect(mountPrice({ value: null }).text()).toContain("￥0.00");
    expect(mountPrice({ value: "" }).text()).toContain("￥0.00");
    expect(mountPrice({ value: "null", unit: "$" }).text()).toContain("$0.00");
  });

  it("dot + default slot", () => {
    const wrapper = mountPrice({ value: 10, dot: "起" }, "", {
      slots: { default: " /件" },
    });
    expect(wrapper.text()).toContain("起");
    expect(wrapper.text()).toContain("￥10.00");
    expect(wrapper.text()).toContain("/件");
  });

  it("color prop beats $mainColor", () => {
    const withProp = mountPrice(
      { value: 1, color: "#111", customStyle: { fontWeight: "700" } },
      "#ff0000"
    );
    expect(withProp.attributes("style")).toContain("color: rgb(17, 17, 17)");
    expect(mountPrice({ value: 1 }, "#00ff00").attributes("style")).toContain(
      "color: rgb(0, 255, 0)"
    );
  });
});
