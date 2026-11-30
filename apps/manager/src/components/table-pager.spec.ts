import { describe, expect, it } from "vitest";
import { mount } from "@vue/test-utils";
import { nextTick, ref } from "vue";
import TablePager from "./table-pager.vue";

/**
 * 平台端统一分页条：翻页 / 改每页条数必须往外抛事件。
 * 与 seller 同源；el-pagination 用可控 stub，避免拖进整套 Element Plus。
 */
const ElPaginationStub = {
  name: "ElPagination",
  props: ["currentPage", "pageSize", "total", "pageSizes", "layout", "size"],
  emits: ["update:currentPage", "update:pageSize", "current-change", "size-change"],
  template: `
    <div class="el-pagination-stub">
      <button class="go-page" @click="$emit('update:currentPage', 3); $emit('current-change', 3)">page</button>
      <button class="go-size" @click="$emit('update:pageSize', 50); $emit('size-change', 50)">size</button>
      <span class="meta">{{ total }}/{{ pageSize }}/{{ currentPage }}</span>
    </div>
  `,
};

describe("table-pager", () => {
  it("把 total / page / size 传给分页条", () => {
    const wrapper = mount(TablePager, {
      props: { page: 1, size: 20, total: 95 },
      global: { stubs: { "el-pagination": ElPaginationStub } },
    });
    expect(wrapper.find(".meta").text()).toBe("95/20/1");
  });

  it("翻页与改 size 时同步 v-model 并向外 emit", async () => {
    const page = ref(1);
    const size = ref(20);
    const wrapper = mount(TablePager, {
      props: {
        page: page.value,
        size: size.value,
        total: 200,
        "onUpdate:page": (v: number) => {
          page.value = v;
        },
        "onUpdate:size": (v: number) => {
          size.value = v;
        },
      },
      global: { stubs: { "el-pagination": ElPaginationStub } },
    });

    await wrapper.find(".go-page").trigger("click");
    await nextTick();
    expect(page.value).toBe(3);
    expect(wrapper.emitted("current-change")?.at(-1)).toEqual([3]);

    await wrapper.find(".go-size").trigger("click");
    await nextTick();
    expect(size.value).toBe(50);
    expect(wrapper.emitted("size-change")?.at(-1)).toEqual([50]);
  });
});
