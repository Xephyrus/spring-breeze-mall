import { describe, expect, it } from "vitest";
import { mount } from "@vue/test-utils";
import SegmentField from "./segment-field.vue";

/**
 * 装修分段选择：选项渲染与值同步。
 */
const stubs = {
  "el-radio-group": {
    props: ["modelValue"],
    emits: ["update:modelValue"],
    template: `
      <div class="group">
        <button
          v-for="n in 2"
          :key="n"
          class="opt"
          type="button"
          @click="$emit('update:modelValue', n === 1 ? 'row' : 'col')"
        >{{ n === 1 ? '横向' : '纵向' }}</button>
      </div>
    `,
  },
  "el-radio-button": true,
};

describe("segment-field", () => {
  it("渲染 label", () => {
    const wrapper = mount(SegmentField, {
      props: {
        label: "排列",
        modelValue: "row",
        options: [
          { label: "横向", value: "row" },
          { label: "纵向", value: "col" },
        ],
      },
      global: { stubs },
    });
    expect(wrapper.text()).toContain("排列");
  });

  it("选择选项时 emit 字符串值", async () => {
    const wrapper = mount(SegmentField, {
      props: {
        modelValue: "row",
        options: [
          { label: "横向", value: "row" },
          { label: "纵向", value: "col" },
        ],
      },
      global: { stubs },
    });
    await wrapper.findAll(".opt")[1].trigger("click");
    expect(wrapper.emitted("update:modelValue")?.at(-1)).toEqual(["col"]);
  });
});
