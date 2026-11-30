import { describe, expect, it } from "vitest";
import { mount } from "@vue/test-utils";
import SetPassword from "./set-password.vue";

/**
 * 商家端密码强度输入：与 manager 同逻辑的独立副本，必须各自测。
 * Element Plus 只做外壳，强度算法与事件是行为主体。
 */
const epStubs = {
  "el-popover": {
    template: `<div class="el-popover-stub"><slot name="reference" /><slot /></div>`,
  },
  "el-input": {
    props: ["modelValue"],
    emits: ["update:modelValue", "input"],
    template: `
      <input
        class="pwd-input"
        :value="modelValue"
        @input="$emit('update:modelValue', $event.target.value); $emit('input', $event.target.value)"
      />
    `,
  },
  "el-progress": true,
};

function mountPwd(props: Record<string, unknown> = {}) {
  return mount(SetPassword, {
    props,
    global: { stubs: epStubs },
  });
}

describe("seller set-password", () => {
  it("空密码显示「无」", () => {
    expect(mountPwd({ modelValue: "" }).text()).toContain("强度 : 无");
  });

  it("弱 / 中 / 强分支随 modelValue 变更", async () => {
    const wrapper = mountPwd({ modelValue: "" });
    await wrapper.setProps({ modelValue: "123456" });
    expect(wrapper.text()).toContain("强度 : 弱");

    await wrapper.setProps({ modelValue: "Abcdef1!" });
    expect(wrapper.text()).toContain("强度 : 中");

    await wrapper.setProps({ modelValue: "Abcdefgh1!" });
    expect(wrapper.text()).toContain("强度 : 强");
  });

  it("输入时 emit update:modelValue / on-change", async () => {
    const wrapper = mountPwd({ modelValue: "" });
    await wrapper.find(".pwd-input").setValue("ab12");
    expect(wrapper.emitted("update:modelValue")?.at(-1)).toEqual(["ab12"]);
    expect(wrapper.emitted("on-change")?.at(-1)?.[2]).toBe("中");
  });
});
