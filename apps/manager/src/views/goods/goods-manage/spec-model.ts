/**
 * 规格列表页的纯逻辑：规格值规整、预览折叠、提交载荷与校验。
 *
 * 抽出来的原因：这些规则都对应真实的脏数据风险（空行、重复值、超长文本），
 * 写在 .vue 里只能用浏览器点，抽成纯函数后可以直接单测。
 */

/** 表格里最多直接铺几个规格值，其余折成 +N，避免长规格把行撑爆 */
export const VALUE_PREVIEW_LIMIT = 6;

/** 与后端列定义对齐：spec_name varchar(64)、spec_value varchar(255) */
export const SPEC_NAME_MAX = 64;

export const SPEC_VALUE_MAX = 255;

/** 规格值按行编辑，提交前统一过滤空行 */
export type SpecValueRow = { value: string };

/** 规格弹窗表单 */
export type SpecForm = {
  id?: string | number;
  specName: string;
  values: SpecValueRow[];
};

/** Element Plus 校验回调 */
export type ValidateCallback = (error?: Error) => void;

/** 取一条规格值文本：后端给字符串、表单行是 { value } 对象，两种都要认 */
export function toValueText(item: unknown): string {
  if (item !== null && typeof item === "object" && "value" in item) {
    const raw = (item as { value?: unknown }).value;
    return typeof raw === "string" ? raw.trim() : "";
  }
  return typeof item === "string" ? item.trim() : "";
}

/** 规整规格值列表：去首尾空格、丢空项 */
export function normalizeValues(values?: readonly unknown[] | null): string[] {
  if (!Array.isArray(values)) return [];
  return values.map((item) => toValueText(item)).filter((text) => text.length > 0);
}

/** 表格里直接展示的若干条规格值 */
export function previewValues(values?: readonly unknown[]): string[] {
  return normalizeValues(values).slice(0, VALUE_PREVIEW_LIMIT);
}

/** 折叠成 +N 的剩余条数 */
export function restValueCount(values?: readonly unknown[]): number {
  return Math.max(normalizeValues(values).length - VALUE_PREVIEW_LIMIT, 0);
}

/** 类目关联数量，没有关联时显示 "-" */
export function categoryCount(categoryIds?: readonly unknown[]): string {
  if (!Array.isArray(categoryIds) || categoryIds.length === 0) return "-";
  return `${categoryIds.length} 个`;
}

/** 编辑时把规格值还原成表单行，至少保留一行空行 */
export function toValueRows(values?: readonly unknown[]): SpecValueRow[] {
  const texts = normalizeValues(values);
  return texts.length > 0 ? texts.map((text) => ({ value: text })) : [{ value: "" }];
}

/** 提交载荷：名称去空格，规格值再次规整（用户可能刚删完某行） */
export function buildPayload(form: SpecForm): { specName: string; values: string[] } {
  return {
    specName: form.specName.trim(),
    values: normalizeValues(form.values.map((item) => item.value)),
  };
}

/** 是否编辑态（有 id 即编辑） */
export function isEditForm(form: SpecForm): boolean {
  return form.id !== undefined && form.id !== "";
}

/**
 * 规格值校验：required 只能判断「非空数组」，逐项规则要自己写。
 * 依次拦：至少一个值 → 单值超长 → 重复值。
 */
export function validateValues(_rule: unknown, value: unknown, callback: ValidateCallback): void {
  const texts = Array.isArray(value) ? value.map((item) => toValueText(item)) : [];
  const filled = texts.filter((text) => text.length > 0);
  if (filled.length === 0) {
    callback(new Error("请至少填写一个规格值"));
    return;
  }
  if (filled.some((text) => text.length > SPEC_VALUE_MAX)) {
    callback(new Error(`单个规格值不能超过${SPEC_VALUE_MAX}个字符`));
    return;
  }
  if (new Set(filled).size !== filled.length) {
    callback(new Error("规格值不能重复"));
    return;
  }
  callback();
}
