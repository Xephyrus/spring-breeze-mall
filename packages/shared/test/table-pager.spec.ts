import { describe, expect, it } from "vitest";
import { mount } from "@vue/test-utils";
import { nextTick, ref } from "vue";
import TablePager from "../src/components/TablePager.vue";

const ElPaginationStub = {
  name: "ElPagination",
  props: ["currentPage", "pageSize", "total", "pageSizes", "layout", "size", "class"],
  emits: ["update:currentPage", "update:pageSize", "current-change", "size-change"],
  template: `
    <div class="el-pagination-stub">
      <button class="go-page" @click="$emit('update:currentPage', 3); $emit('current-change', 3)">page</button>
      <button class="go-size" @click="$emit('update:pageSize', 50); $emit('size-change', 50)">size</button>
      <span class="meta">{{ total }}/{{ pageSize }}/{{ currentPage }}</span>
    </div>
  `,
};

describe("TablePager", () => {
  it("forwards total / page / size", () => {
    const wrapper = mount(TablePager, {
      props: { page: 1, size: 20, total: 95 },
      global: { stubs: { "el-pagination": ElPaginationStub } },
    });
    expect(wrapper.find(".meta").text()).toBe("95/20/1");
  });

  it("syncs v-model and emits on page/size change", async () => {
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
