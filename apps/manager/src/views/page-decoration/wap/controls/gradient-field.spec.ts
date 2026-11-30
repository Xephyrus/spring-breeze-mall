import { describe, expect, it } from "vitest";
import { mount } from "@vue/test-utils";
import GradientField from "./gradient-field.vue";

/**
 * 渐变双色控件：起止色各自 emit，重置回到默认。
 */
const stubs = {
  "el-color-picker": true,
  "el-input": {
    props: ["modelValue"],
    emits: ["update:modelValue"],
    template: `<input class="color-input" :value="modelValue" @input="$emit('update:modelValue', $event.target.value)" />`,
  },
  "el-button": {
    template: `<button type="button" class="reset" @click="$emit('click')"><slot /></button>`,
  },
};

describe("gradient-field", () => {
  it("修改起止色分别 emit update:start / update:end", async () => {
    const wrapper = mount(GradientField, {
      props: { start: "#111", end: "#222", label: "背景颜色" },
      global: { stubs },
    });
    expect(wrapper.text()).toContain("背景颜色");
    const inputs = wrapper.findAll(".color-input");
    await inputs[0].setValue("#aaa");
    expect(wrapper.emitted("update:start")?.at(-1)).toEqual(["#aaa"]);
    await inputs[1].setValue("#bbb");
    expect(wrapper.emitted("update:end")?.at(-1)).toEqual(["#bbb"]);
  });

  it("重置分别回到 defaultStart / defaultEnd", async () => {
    const wrapper = mount(GradientField, {
      props: {
        start: "#111",
        end: "#222",
        defaultStart: "#f5f5f5",
        defaultEnd: "#ffffff",
      },
      global: { stubs },
    });
    const resets = wrapper.findAll(".reset");
    await resets[0].trigger("click");
    expect(wrapper.emitted("update:start")?.at(-1)).toEqual(["#f5f5f5"]);
    await resets[1].trigger("click");
    expect(wrapper.emitted("update:end")?.at(-1)).toEqual(["#ffffff"]);
  });
});
