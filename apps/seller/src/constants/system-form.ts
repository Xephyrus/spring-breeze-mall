/**
 * 预约系统表单 · 字段类型与 schema（§9.1.1.2）
 *
 * 设计器、预览、提交三处共用：
 * - `createField` 创建默认字段；
 * - `normalizeField` / `parseFormSchema` 兼容后端蛇形与前端驼峰两种历史结构；
 * - `serializeFormSchema` 写回时统一排序。
 */

/** 字段类型 */
export const FORM_FIELD_TYPE = {
  CHECKBOX: "CHECKBOX",
  CITY: "CITY",
  RADIO: "RADIO",
  DATE: "DATE",
  DATE_RANGE: "DATE_RANGE",
  SELECT: "SELECT",
  TEXT: "TEXT",
  TIME: "TIME",
  TIME_RANGE: "TIME_RANGE",
  RICH_TEXT: "RICH_TEXT",
  IMAGE: "IMAGE",
} as const;

export type FormFieldType = (typeof FORM_FIELD_TYPE)[keyof typeof FORM_FIELD_TYPE];

/** 城市选择层级 */
export const CITY_LEVEL = {
  PROVINCE_CITY: "PROVINCE_CITY",
  PROVINCE_CITY_DISTRICT: "PROVINCE_CITY_DISTRICT",
  PROVINCE_CITY_DISTRICT_STREET: "PROVINCE_CITY_DISTRICT_STREET",
} as const;

/** 文本字段的内容类型 */
export const TEXT_CONTENT_TYPE = {
  TEXT: "TEXT",
  MOBILE: "MOBILE",
  ID_CARD: "ID_CARD",
  EMAIL: "EMAIL",
  NUMBER: "NUMBER",
} as const;

/** 选项 */
export interface FormFieldOption {
  label: string;
  value: string;
}

/** 字段（提交给后端的结构，字段名保持蛇形） */
export interface FormField {
  field_key: string;
  field_type: string;
  field_label: string;
  required?: boolean;
  options?: FormFieldOption[];
  default_option_index?: number;
  city_level?: string;
  hint_text?: string;
  content_type?: string;
  default_value?: string;
  default_visibility?: string;
  default_date_mode?: string;
  default_date?: string | null;
  default_date_start?: string | null;
  default_date_end?: string | null;
  default_time_mode?: string;
  default_time?: string | null;
  default_time_start?: string | null;
  default_time_end?: string | null;
  rich_text_content?: string;
  max_upload_count?: number;
  sort_order?: number;
  [key: string]: unknown;
}

/** 取第一个非空字符串（兼容蛇形 / 驼峰 / 别名） */
function firstString(...values: unknown[]): string | undefined {
  for (const value of values) {
    if (typeof value === "string" && value) return value;
  }
  return undefined;
}

/** 取第一个非空值（字符串 / 数字 / 布尔都算） */
function firstValue(...values: unknown[]): unknown {
  for (const value of values) {
    if (value !== undefined && value !== null && value !== "") return value;
  }
  return undefined;
}

/** 字段调色板（设计器左侧可拖拽的字段类型） */
export const FORM_FIELD_PALETTE: Array<{ type: FormFieldType; label: string }> = [
  { type: FORM_FIELD_TYPE.CHECKBOX, label: "多选框" },
  { type: FORM_FIELD_TYPE.CITY, label: "城市" },
  { type: FORM_FIELD_TYPE.RADIO, label: "单选框" },
  { type: FORM_FIELD_TYPE.DATE, label: "日期" },
  { type: FORM_FIELD_TYPE.DATE_RANGE, label: "日期范围" },
  { type: FORM_FIELD_TYPE.SELECT, label: "下拉框" },
  { type: FORM_FIELD_TYPE.TEXT, label: "文本框" },
  { type: FORM_FIELD_TYPE.TIME, label: "时间" },
  { type: FORM_FIELD_TYPE.TIME_RANGE, label: "时间范围" },
  { type: FORM_FIELD_TYPE.RICH_TEXT, label: "富文本" },
  { type: FORM_FIELD_TYPE.IMAGE, label: "图片" },
];

export const FORM_FIELD_LABEL: Record<string, string> = Object.fromEntries(
  FORM_FIELD_PALETTE.map((item) => [item.type, item.label]),
);

export const OPTION_MAX = 20;
/** 标题/选项/提示语均最多十字 */
export const FIELD_LABEL_MAX = 10;

export const OPTION_LABEL_MAX = 10;

export const HINT_TEXT_MAX = 10;

export const RADIO_OPTION_MAX_LEN = OPTION_LABEL_MAX;

/** 生成字段 / 选项的唯一 key */
export function createFieldKey(): string {
  if (typeof crypto !== "undefined" && typeof crypto.randomUUID === "function") {
    return crypto.randomUUID();
  }
  return `f_${Date.now()}_${Math.random().toString(16).slice(2)}`;
}

function defaultOptions(): FormFieldOption[] {
  return [
    { label: "选项一", value: createFieldKey() },
    { label: "选项二", value: createFieldKey() },
  ];
}

/** 按类型创建默认字段 */
export function createField(type?: string): FormField {
  const fieldType = String(type || FORM_FIELD_TYPE.TEXT).toUpperCase();
  const base: FormField = {
    field_key: createFieldKey(),
    field_type: fieldType,
    field_label: FORM_FIELD_LABEL[fieldType] || "文本框",
    required: true,
  };
  switch (fieldType) {
    case FORM_FIELD_TYPE.CHECKBOX:
      return { ...base, options: defaultOptions() };
    case FORM_FIELD_TYPE.RADIO:
      return {
        field_key: base.field_key,
        field_type: fieldType,
        field_label: "单选框",
        options: defaultOptions(),
        default_option_index: 0, // 默认选项一
      };
    case FORM_FIELD_TYPE.SELECT:
      return {
        ...base,
        field_label: "下拉框",
        options: defaultOptions(),
        default_option_index: 0,
      };
    case FORM_FIELD_TYPE.CITY:
      return {
        ...base,
        field_label: "城市",
        city_level: CITY_LEVEL.PROVINCE_CITY_DISTRICT_STREET,
        hint_text: "请选择",
      };
    case FORM_FIELD_TYPE.DATE:
      return {
        ...base,
        field_label: "日期",
        default_visibility: "SHOW",
        default_date_mode: "CURRENT_DATE",
        default_date: null,
        hint_text: "请选择",
      };
    case FORM_FIELD_TYPE.DATE_RANGE:
      return {
        ...base,
        field_label: "日期范围",
        default_visibility: "SHOW",
        default_date_mode: "CURRENT_DATE",
        default_date_start: null,
        default_date_end: null,
        hint_text: "请选择",
      };
    case FORM_FIELD_TYPE.TIME:
      return {
        ...base,
        field_label: "时间",
        default_visibility: "SHOW",
        default_time_mode: "CURRENT_TIME",
        default_time: null,
        hint_text: "请选择",
      };
    case FORM_FIELD_TYPE.TIME_RANGE:
      return {
        ...base,
        field_label: "时间范围",
        default_visibility: "SHOW",
        default_time_mode: "CURRENT_TIME",
        default_time_start: null,
        default_time_end: null,
        hint_text: "请选择",
      };
    case FORM_FIELD_TYPE.TEXT:
      return {
        ...base,
        field_label: "文本框",
        content_type: TEXT_CONTENT_TYPE.TEXT,
        default_value: "",
        hint_text: "请填写",
      };
    case FORM_FIELD_TYPE.RICH_TEXT:
      return {
        field_key: base.field_key,
        field_type: fieldType,
        field_label: "富文本",
        rich_text_content: "",
      };
    case FORM_FIELD_TYPE.IMAGE:
      return {
        ...base,
        field_label: "上传图片",
        max_upload_count: 1,
      };
    default:
      return {
        ...base,
        field_type: FORM_FIELD_TYPE.TEXT,
        content_type: TEXT_CONTENT_TYPE.TEXT,
        hint_text: "请填写",
      };
  }
}

function normalizeType(raw?: unknown): string {
  return String(raw || FORM_FIELD_TYPE.TEXT)
    .toUpperCase()
    .replace(/-/g, "_");
}

function normalizeOptions(rawOptions?: unknown): FormFieldOption[] {
  if (!Array.isArray(rawOptions) || !rawOptions.length) {
    return defaultOptions();
  }
  return rawOptions.map((item: unknown) => {
    if (typeof item === "string") {
      return { label: item, value: createFieldKey() };
    }
    const option = (item ?? {}) as Record<string, unknown>;
    return {
      label: firstString(option.label, option.name) ?? "",
      value: firstString(option.value) ?? createFieldKey(),
    };
  });
}

/**
 * 把后端/历史数据规范化成 FormField。
 *
 * 同时兼容 `field_key` 与 `fieldKey`、`hint_text` 与 `hintText` 等写法。
 */
export function normalizeField(raw: unknown, index = 0): FormField {
  if (!raw || typeof raw !== "object") {
    return createField(FORM_FIELD_TYPE.TEXT);
  }
  const r = raw as Record<string, unknown>;
  const type = normalizeType(firstValue(r.field_type, r.fieldType, r.type));
  const field = createField(type);

  field.field_key =
    firstString(r.field_key, r.fieldKey, r.id, r.key) ?? field.field_key;
  field.field_label =
    firstString(r.field_label, r.fieldLabel, r.label, r.title) ?? field.field_label;
  if (r.required != null) {
    field.required = Boolean(r.required);
  }
  if (
    r.hint_text != null ||
    r.hintText != null ||
    r.hint != null ||
    r.placeholder != null
  ) {
    field.hint_text = firstString(r.hint_text, r.hintText, r.hint, r.placeholder) ?? "";
  }
  if (field.options) {
    field.options = normalizeOptions(r.options);
  }
  if (r.default_option_index != null || r.defaultOptionIndex != null) {
    field.default_option_index = Number(firstValue(r.default_option_index, r.defaultOptionIndex)) || 0;
  }
  const cityLevel = firstString(r.city_level, r.cityLevel);
  if (cityLevel) field.city_level = cityLevel;
  const contentType = firstString(r.content_type, r.contentType);
  if (contentType) field.content_type = contentType;
  if (r.default_value != null || r.defaultValue != null) {
    field.default_value = firstString(r.default_value, r.defaultValue) ?? "";
  }
  const visibility = firstString(r.default_visibility, r.defaultVisibility);
  if (visibility) field.default_visibility = visibility;
  const dateMode = firstString(r.default_date_mode, r.defaultDateMode);
  if (dateMode) field.default_date_mode = dateMode;
  const date = firstString(r.default_date, r.defaultDate);
  if (date) field.default_date = date;
  const dateStart = firstString(r.default_date_start, r.defaultDateStart);
  if (dateStart) field.default_date_start = dateStart;
  const dateEnd = firstString(r.default_date_end, r.defaultDateEnd);
  if (dateEnd) field.default_date_end = dateEnd;
  const timeMode = firstString(r.default_time_mode, r.defaultTimeMode);
  if (timeMode) field.default_time_mode = timeMode;
  const time = firstString(r.default_time, r.defaultTime);
  if (time) field.default_time = time;
  const timeStart = firstString(r.default_time_start, r.defaultTimeStart);
  if (timeStart) field.default_time_start = timeStart;
  const timeEnd = firstString(r.default_time_end, r.defaultTimeEnd);
  if (timeEnd) field.default_time_end = timeEnd;
  if (r.rich_text_content != null || r.richTextContent != null || r.content != null) {
    field.rich_text_content =
      firstString(r.rich_text_content, r.richTextContent, r.content) ?? "";
  }
  if (r.max_upload_count != null || r.maxUploadCount != null) {
    const count = Number(firstValue(r.max_upload_count, r.maxUploadCount)) || 1;
    field.max_upload_count = Math.min(10, Math.max(1, count));
  }
  const sortOrder = firstValue(r.sort_order, r.sortOrder);
  field.sort_order = sortOrder == null ? index : Number(sortOrder);
  return field;
}

/** 解析表单 schema（JSON 字符串 / 数组 / 带 fields 的对象），失败返回空数组 */
export function parseFormSchema(schemaJson: unknown): FormField[] {
  if (!schemaJson) return [];
  let data: unknown = schemaJson;
  if (typeof data === "string") {
    try {
      data = JSON.parse(data);
    } catch {
      return [];
    }
  }
  const container = (data ?? {}) as { fields?: unknown };
  const list: unknown[] = Array.isArray(data)
    ? data
    : Array.isArray(container.fields)
      ? container.fields
      : [];
  return list.map((item, index) => normalizeField(item, index));
}

/** 序列化表单 schema（sort_order 按数组顺序重排） */
export function serializeFormSchema(fields?: FormField[] | null): string {
  return JSON.stringify(
    (fields || []).map((field, index) => ({
      ...field,
      sort_order: index,
    })),
  );
}

/** schema 里的字段数（用于列表展示） */
export function countFormFields(schemaJson: unknown): number {
  return parseFormSchema(schemaJson).length;
}

/** 新增选项（单选新增的是空 label，便于直接输入） */
export function addOption(
  options?: FormFieldOption[] | null,
  { radio }: { radio?: boolean } = {},
): FormFieldOption[] {
  const list = [...(options || [])];
  if (list.length >= OPTION_MAX) return list;
  list.push({
    label: radio ? "" : `选项${list.length + 1}`,
    value: createFieldKey(),
  });
  return list;
}

/** 删除选项（至少保留 2 个） */
export function removeOption(options?: FormFieldOption[] | null, index = 0): FormFieldOption[] {
  const list = [...(options || [])];
  if (index < 2 || list.length <= 2) return list;
  list.splice(index, 1);
  return list;
}

/** 批量添加选项（每行一个，超出上限截断） */
export function batchAddOptions(
  options: FormFieldOption[] | null | undefined,
  text?: string | null,
  _opts: { radio?: boolean } = {},
): FormFieldOption[] {
  const list = [...(options || [])];
  const lines = String(text || "")
    .split(/\r?\n/)
    .map((line) => line.trim())
    .filter(Boolean)
    .map((line) => line.slice(0, OPTION_LABEL_MAX));
  for (const label of lines) {
    if (list.length >= OPTION_MAX) break;
    list.push({ label, value: createFieldKey() });
  }
  return list;
}

/** 是否可配置「必填」（单选、富文本不配） */
export function hasRequiredSwitch(type?: string): boolean {
  return type !== FORM_FIELD_TYPE.RADIO && type !== FORM_FIELD_TYPE.RICH_TEXT;
}

/** 是否需要配选项 */
export function hasOptions(type?: string): boolean {
  return (
    type === FORM_FIELD_TYPE.CHECKBOX ||
    type === FORM_FIELD_TYPE.RADIO ||
    type === FORM_FIELD_TYPE.SELECT
  );
}
