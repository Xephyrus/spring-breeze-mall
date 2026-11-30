import { describe, expect, it } from "vitest";
import { mount } from "@vue/test-utils";
import ColorField from "./color-field.vue";

/**
 * 装修颜色控件：输入同步 + 重置到 defaultValue。
 */
const stubs = {
  "el-color-picker": {
    props: ["modelValue"],
    emits: ["update:modelValue"],
    template: `<button class="picker" @click="$emit('update:modelValue', '#abcdef')">pick</button>`,
  },
  "el-input": {
    props: ["modelValue"],
    emits: ["update:modelValue"],
    template: `<input class="color-input" :value="modelValue" @input="$emit('update:modelValue', $event.target.value)" />`,
  },
  "el-button": {
    template: `<button class="reset" @click="$emit('click')"><slot /></button>`,
  },
};

describe("color-field", () => {
  it("输入与取色 emit update:modelValue；null 变空串", async () => {
    const wrapper = mount(ColorField, {
      props: { modelValue: "#fff", label: "背景色" },
      global: { stubs },
    });
    expect(wrapper.text()).toContain("背景色");

    await wrapper.find(".color-input").setValue("#112233");
    expect(wrapper.emitted("update:modelValue")?.at(-1)).toEqual(["#112233"]);

    await wrapper.find(".picker").trigger("click");
    expect(wrapper.emitted("update:modelValue")?.at(-1)).toEqual(["#abcdef"]);
  });

  it("重置回到 defaultValue", async () => {
    const wrapper = mount(ColorField, {
      props: { modelValue: "#111", defaultValue: "#FFFFFF" },
      global: { stubs },
    });
    await wrapper.find(".reset").trigger("click");
    expect(wrapper.emitted("update:modelValue")?.at(-1)).toEqual(["#FFFFFF"]);
  });
});
