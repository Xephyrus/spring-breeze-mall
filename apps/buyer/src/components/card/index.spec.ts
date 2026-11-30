import { describe, expect, it, vi } from "vitest";
import { mount } from "@vue/test-utils";
import Card from "./index.vue";

/**
 * 买家端卡片：Tabs / More 条件渲染与 tab 切换回调。
 * 路由只在点「更多」且给了 _Src 时用到，这里 mock 掉。
 */
const push = vi.fn();

vi.mock("vue-router", () => ({
  useRouter: () => ({ push }),
}));

const stubs = {
  "el-card": {
    template: `<div class="el-card-stub"><header><slot name="header" /></header><slot /></div>`,
  },
};

describe("buyer card", () => {
  it("无 Tabs / More 时不渲染对应区域", () => {
    const wrapper = mount(Card, {
      props: { _Title: "热卖" },
      global: { stubs },
    });
    expect(wrapper.text()).toContain("热卖");
    expect(wrapper.find(".cardTabs").exists()).toBe(false);
    expect(wrapper.find(".cardExtra").exists()).toBe(false);
  });

  it("有 Tabs 时可切换并 emit _Change", async () => {
    const wrapper = mount(Card, {
      props: { _Title: "热卖", _Tabs: ["全部", "新品"] },
      global: { stubs },
    });
    const items = wrapper.findAll(".cardTabsItem");
    expect(items).toHaveLength(2);
    expect(items[0].classes()).toContain("active");

    await items[1].trigger("click");
    expect(items[1].classes()).toContain("active");
    expect(wrapper.emitted("_Change")?.at(-1)).toEqual([1]);
  });

  it("有 More 且带 _Src 时点击跳转；无 _Src 不跳转", async () => {
    push.mockClear();
    const withSrc = mount(Card, {
      props: { _Title: "热卖", _More: "更多", _Src: "/goods" },
      global: { stubs },
    });
    await withSrc.find(".cardExtra").trigger("click");
    expect(push).toHaveBeenCalledWith({ path: "/goods" });

    push.mockClear();
    const noSrc = mount(Card, {
      props: { _Title: "热卖", _More: "查看全部" },
      global: { stubs },
    });
    expect(noSrc.find(".cardExtra").text()).toContain("查看全部");
    await noSrc.find(".cardExtra").trigger("click");
    expect(push).not.toHaveBeenCalled();
  });
});
