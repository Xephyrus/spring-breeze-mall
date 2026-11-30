import { describe, expect, it } from "vitest";
import { mount } from "@vue/test-utils";
import { nextTick } from "vue";
import PanelBlank from "./panel-blank.vue";

/**
 * 辅助空白面板：缺省高度/颜色要打底，否则画布空白高度为 0；
 * 改高度应单向 emit update:options。
 */
const stubs = {
  "gradient-field": {
    props: ["start", "end", "defaultStart", "defaultEnd"],
    emits: ["update:start", "update:end"],
    template: `<div class="stub-gradient" />`,
  },
  "slider-field": {
    props: ["modelValue", "label", "min", "max", "unit", "hint"],
    emits: ["update:modelValue"],
    template: `<input
      class="stub-slider"
      :data-label="label"
      :value="modelValue"
      @input="$emit('update:modelValue', Number(($event.target).value))"
    />`,
  },
};

describe("panel-blank", () => {
  it("挂载时用默认高度打底并 emit；改高度再 emit", async () => {
    const wrapper = mount(PanelBlank, {
      props: {
        res: { name: "辅助空白", options: {} },
      },
      global: { stubs },
    });

    await nextTick();
    const first = wrapper.emitted("update:options")?.[0]?.[0] as {
      height?: number;
      bgColor1?: string;
    };
    expect(first.height).toBe(10);
    expect(first.bgColor1).toBe("#f5f5f5");

    const heightSlider = wrapper
      .findAll(".stub-slider")
      .find((n) => n.attributes("data-label") === "空白高度");
    expect(heightSlider).toBeTruthy();
    await heightSlider!.setValue(40);
    await nextTick();

    const last = wrapper.emitted("update:options")?.at(-1)?.[0] as {
      height?: number;
    };
    expect(last.height).toBe(40);
  });

  it("保留传入 options，不覆盖已有高度", async () => {
    const wrapper = mount(PanelBlank, {
      props: {
        res: { name: "辅助空白", options: { height: 88, paddingX: 12 } },
      },
      global: { stubs },
    });
    await nextTick();
    const first = wrapper.emitted("update:options")?.[0]?.[0] as {
      height?: number;
      paddingX?: number;
    };
    expect(first.height).toBe(88);
    expect(first.paddingX).toBe(12);
  });
});
