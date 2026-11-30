import { describe, expect, it } from "vitest";
import { mount } from "@vue/test-utils";
import Loading from "./loading.vue";

/**
 * 客服端全局 Loading：文案可配置，会话列表/消息区空载时复用。
 */
describe("loading", () => {
  it("默认文案为「数据加载中 ...」", () => {
    const wrapper = mount(Loading);
    expect(wrapper.text()).toContain("数据加载中 ...");
  });

  it("可通过 text prop 覆盖文案", () => {
    const wrapper = mount(Loading, { props: { text: "正在连接客服..." } });
    expect(wrapper.text()).toContain("正在连接客服...");
    expect(wrapper.text()).not.toContain("数据加载中 ...");
  });
});
