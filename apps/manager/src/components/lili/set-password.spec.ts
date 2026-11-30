import { describe, expect, it } from "vitest";
import { mount } from "@vue/test-utils";
import SetPassword from "./set-password.vue";

/**
 * 密码强度输入框：弱/中/强分支驱动注册与改密表单提示。
 * Element Plus 只做外壳，强度算法与事件是行为主体，故 stub 掉 EP 组件。
 */
const epStubs = {
  "el-popover": {
    template: `<div class="el-popover-stub"><slot name="reference" /><slot /></div>`,
  },
  "el-input": {
    props: ["modelValue", "type", "maxlength", "size", "placeholder", "disabled", "readonly"],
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

describe("set-password", () => {
  it("空密码显示「无」且强度百分比为 0", () => {
    const wrapper = mountPwd({ modelValue: "" });
    expect(wrapper.text()).toContain("强度 : 无");
  });

  it("仅数字为弱；数字+大小写+符号且够长为强", async () => {
    // 强度只在 input / modelValue 变更时重算，初始 prop 不会跑 strengthChange
    const wrapper = mountPwd({ modelValue: "" });

    await wrapper.setProps({ modelValue: "123456" });
    expect(wrapper.text()).toContain("强度 : 弱");

    // digit + lower + upper + symbol，长度 < 10 → grade 4 → 中
    await wrapper.setProps({ modelValue: "Abcdef1!" });
    expect(wrapper.text()).toContain("强度 : 中");

    // 再加长度 ≥ 10 → grade 5 → 强
    await wrapper.setProps({ modelValue: "Abcdefgh1!" });
    expect(wrapper.text()).toContain("强度 : 强");
  });

  it("输入时同步 emit update:modelValue / input / on-change", async () => {
    const wrapper = mountPwd({ modelValue: "" });
    const input = wrapper.find(".pwd-input");
    await input.setValue("ab12");

    expect(wrapper.emitted("update:modelValue")?.at(-1)).toEqual(["ab12"]);
    expect(wrapper.emitted("input")?.at(-1)).toEqual(["ab12"]);
    const change = wrapper.emitted("on-change")?.at(-1);
    expect(change?.[0]).toBe("ab12");
    expect(typeof change?.[1]).toBe("number");
    expect(change?.[2]).toBe("中");
  });

  it("外部改 modelValue 会重算强度并 emit on-change", async () => {
    const wrapper = mountPwd({ modelValue: "" });
    await wrapper.setProps({ modelValue: "123456" });
    expect(wrapper.text()).toContain("强度 : 弱");
    expect(wrapper.emitted("on-change")?.at(-1)?.[2]).toBe("弱");
  });
});
