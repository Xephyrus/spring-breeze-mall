import { describe, expect, it } from "vitest";
import {
  FORM_FIELD_TYPE,
  OPTION_MAX,
  addOption,
  batchAddOptions,
  countFormFields,
  createField,
  hasOptions,
  hasRequiredSwitch,
  normalizeField,
  parseFormSchema,
  removeOption,
  serializeFormSchema,
  type FormField,
} from "./system-form";

/**
 * 预约系统表单 schema 的单元测试。
 *
 * 这块要同时吃两种历史结构（后端蛇形 `field_key` 与前端驼峰 `fieldKey`），
 * 一旦兼容逻辑写错，表现是「设计器里配好的字段打开后变了样」「提交时字段丢失」。
 */
describe("createField", () => {
  it("按类型给默认标签与专属字段", () => {
    const radio = createField(FORM_FIELD_TYPE.RADIO);
    expect(radio.field_label).toBe("单选框");
    expect(radio.options).toHaveLength(2);
    expect(radio.default_option_index).toBe(0);

    const city = createField(FORM_FIELD_TYPE.CITY);
    expect(city.city_level).toBe("PROVINCE_CITY_DISTRICT_STREET");
    expect(city.hint_text).toBe("请选择");
  });

  it("未知类型回落成文本框", () => {
    const field = createField("NOT_EXIST");
    expect(field.field_type).toBe(FORM_FIELD_TYPE.TEXT);
    expect(field.hint_text).toBe("请填写");
  });

  it("每次生成的 field_key 不同", () => {
    expect(createField().field_key).not.toBe(createField().field_key);
  });
});

describe("normalizeField", () => {
  it("兼容蛇形结构", () => {
    const field = normalizeField({
      field_key: "k1",
      field_type: "select",
      field_label: "选择",
      required: false,
      options: [{ label: "A", value: "a" }],
    });
    expect(field.field_key).toBe("k1");
    expect(field.field_type).toBe("SELECT");
    expect(field.field_label).toBe("选择");
    expect(field.required).toBe(false);
    expect(field.options).toEqual([{ label: "A", value: "a" }]);
  });

  it("兼容驼峰结构与提示语别名", () => {
    const field = normalizeField({
      fieldKey: "k2",
      fieldType: "text",
      fieldLabel: "姓名",
      hintText: "请输入",
      defaultValue: "张三",
    });
    expect(field.field_key).toBe("k2");
    expect(field.hint_text).toBe("请输入");
    expect(field.default_value).toBe("张三");
  });

  it("选项是字符串数组时转成 label/value", () => {
    const field = normalizeField({
      field_type: "radio",
      options: ["甲", "乙"],
    });
    expect(field.options?.[0].label).toBe("甲");
    expect(field.options?.[0].value).toBeTruthy();
  });

  it("选项为空时补默认两个", () => {
    const field = normalizeField({ field_type: "checkbox", options: [] });
    expect(field.options).toHaveLength(2);
  });

  it("上传数量被限制在 1-10", () => {
    expect(normalizeField({ field_type: "image", max_upload_count: 99 }).max_upload_count).toBe(10);
    expect(normalizeField({ field_type: "image", max_upload_count: 0 }).max_upload_count).toBe(1);
  });

  it("sort_order 缺省用下标", () => {
    expect(normalizeField({ field_type: "text" }, 3).sort_order).toBe(3);
  });

  it("非对象输入返回默认文本框", () => {
    expect(normalizeField(null).field_type).toBe(FORM_FIELD_TYPE.TEXT);
    expect(normalizeField("bad").field_type).toBe(FORM_FIELD_TYPE.TEXT);
  });
});

describe("parseFormSchema / serializeFormSchema", () => {
  it("支持 JSON 字符串、数组、{fields} 三种形态", () => {
    const json = JSON.stringify([{ field_key: "a", field_type: "text" }]);
    expect(parseFormSchema(json)).toHaveLength(1);
    expect(parseFormSchema([{ field_key: "b", field_type: "text" }])[0].field_key).toBe("b");
    expect(parseFormSchema({ fields: [{ field_key: "c" }] })[0].field_key).toBe("c");
  });

  it("非法 JSON 返回空数组", () => {
    expect(parseFormSchema("{bad")).toEqual([]);
  });

  it("序列化时按数组顺序重排 sort_order", () => {
    const fields: FormField[] = [
      { field_key: "a", field_type: "TEXT", field_label: "A", sort_order: 9 },
      { field_key: "b", field_type: "TEXT", field_label: "B" },
    ];
    const parsed = JSON.parse(serializeFormSchema(fields)) as FormField[];
    expect(parsed.map((f) => f.sort_order)).toEqual([0, 1]);
  });

  it("countFormFields 与解析结果一致", () => {
    expect(countFormFields(JSON.stringify([{}, {}]))).toBe(2);
    expect(countFormFields(null)).toBe(0);
  });
});

describe("选项增删", () => {
  const base = [
    { label: "A", value: "a" },
    { label: "B", value: "b" },
  ];

  it("新增选项自动命名，超过上限不再加", () => {
    expect(addOption(base)[2].label).toBe("选项3");
    expect(addOption(base, { radio: true })[2].label).toBe("");
    const full = Array.from({ length: OPTION_MAX }, (_, i) => ({ label: `L${i}`, value: `v${i}` }));
    expect(addOption(full)).toHaveLength(OPTION_MAX);
  });

  it("删除至少保留两个", () => {
    expect(removeOption(base, 1)).toHaveLength(2);
    const three = [...base, { label: "C", value: "c" }];
    expect(removeOption(three, 2)).toHaveLength(2);
  });

  it("批量添加按行拆分、去空行、截断到上限", () => {
    const result = batchAddOptions(base, "  C  \n\nD\n");
    expect(result.map((o) => o.label)).toEqual(["A", "B", "C", "D"]);
  });

  it("批量添加不会超过 OPTION_MAX", () => {
    const many = Array.from({ length: OPTION_MAX }, (_, i) => `L${i}`).join("\n");
    expect(batchAddOptions(base, many)).toHaveLength(OPTION_MAX);
  });
});

describe("字段能力判断", () => {
  it("单选与富文本不配必填", () => {
    expect(hasRequiredSwitch(FORM_FIELD_TYPE.RADIO)).toBe(false);
    expect(hasRequiredSwitch(FORM_FIELD_TYPE.RICH_TEXT)).toBe(false);
    expect(hasRequiredSwitch(FORM_FIELD_TYPE.TEXT)).toBe(true);
  });

  it("只有多选/单选/下拉有选项", () => {
    expect(hasOptions(FORM_FIELD_TYPE.CHECKBOX)).toBe(true);
    expect(hasOptions(FORM_FIELD_TYPE.SELECT)).toBe(true);
    expect(hasOptions(FORM_FIELD_TYPE.DATE)).toBe(false);
  });
});
