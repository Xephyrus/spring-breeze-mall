import { describe, expect, it } from "vitest";
import { mount } from "@vue/test-utils";
import SetPassword from "../src/components/SetPassword.vue";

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

describe("SetPassword", () => {
  it("empty → 无", () => {
    expect(mountPwd({ modelValue: "" }).text()).toContain("强度 : 无");
  });

  it("weak / mid / strong grades", async () => {
    const wrapper = mountPwd({ modelValue: "" });
    await wrapper.setProps({ modelValue: "123456" });
    expect(wrapper.text()).toContain("强度 : 弱");
    await wrapper.setProps({ modelValue: "Abcdef1!" });
    expect(wrapper.text()).toContain("强度 : 中");
    await wrapper.setProps({ modelValue: "Abcdefgh1!" });
    expect(wrapper.text()).toContain("强度 : 强");
  });

  it("emits update / input / on-change on type", async () => {
    const wrapper = mountPwd({ modelValue: "" });
    await wrapper.find(".pwd-input").setValue("ab12");
    expect(wrapper.emitted("update:modelValue")?.at(-1)).toEqual(["ab12"]);
    expect(wrapper.emitted("on-change")?.at(-1)?.[2]).toBe("中");
  });
});
