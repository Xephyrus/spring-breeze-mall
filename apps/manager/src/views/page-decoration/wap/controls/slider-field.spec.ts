import { describe, expect, it } from "vitest";
import { mount } from "@vue/test-utils";
import SliderField from "./slider-field.vue";

/**
 * 装修面板滑块：rpx 折半提示与 update:modelValue。
 * 数值填错一半会导致画布间距/高度翻倍或减半。
 */
const stubs = {
  "el-slider": {
    props: ["modelValue", "min", "max"],
    emits: ["update:modelValue"],
    template: `<input class="slider" type="range" :value="modelValue" @input="$emit('update:modelValue', Number($event.target.value))" />`,
  },
  "el-input-number": {
    props: ["modelValue", "min", "max"],
    emits: ["update:modelValue"],
    template: `<input class="number" type="number" :value="modelValue" @input="$emit('update:modelValue', Number($event.target.value))" />`,
  },
};

describe("slider-field", () => {
  it("unit=rpx 时展示折半像素提示", () => {
    const wrapper = mount(SliderField, {
      props: { modelValue: 20, unit: "rpx", label: "左右边距" },
      global: { stubs },
    });
    expect(wrapper.text()).toContain("左右边距");
    expect(wrapper.text()).toContain("≈ 10px");
    expect(wrapper.text()).toContain("rpx");
  });

  it("unit 非 rpx 时不显示折半提示", () => {
    const wrapper = mount(SliderField, {
      props: { modelValue: 20, unit: "px" },
      global: { stubs },
    });
    expect(wrapper.find(".ctrl-converted").exists()).toBe(false);
  });

  it("滑动/输入时 emit update:modelValue", async () => {
    const wrapper = mount(SliderField, {
      props: { modelValue: 0, min: 0, max: 100 },
      global: { stubs },
    });
    await wrapper.find(".number").setValue(36);
    expect(wrapper.emitted("update:modelValue")?.at(-1)).toEqual([36]);
  });
});
