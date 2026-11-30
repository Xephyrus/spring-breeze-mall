import { describe, expect, it } from "vitest";
import { mount } from "@vue/test-utils";
import ListActionBar from "./list-action-bar.vue";

/**
 * 列表操作栏：右侧槽位条件渲染。
 * 没有 right slot 时不应出现 secondary 容器，避免空 flex 占位。
 */
describe("list-action-bar", () => {
  it("默认只渲染主操作区", () => {
    const wrapper = mount(ListActionBar, {
      slots: { default: "<button>新增</button>" },
    });
    expect(wrapper.find(".list-action-bar__primary").exists()).toBe(true);
    expect(wrapper.find(".list-action-bar__primary").text()).toContain("新增");
    expect(wrapper.find(".list-action-bar__secondary").exists()).toBe(false);
  });

  it("传入 right slot 时渲染次要操作区", () => {
    const wrapper = mount(ListActionBar, {
      slots: {
        default: "<button>新增</button>",
        right: "<button>导出</button>",
      },
    });
    expect(wrapper.find(".list-action-bar__secondary").exists()).toBe(true);
    expect(wrapper.find(".list-action-bar__secondary").text()).toContain("导出");
  });
});
