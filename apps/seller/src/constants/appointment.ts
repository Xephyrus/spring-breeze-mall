/**
 * 预约商品（APPOINTMENT_GOODS）— 商家端常量与默认值。
 *
 * 服务方式（到店 / 上门）、时段划分、可约日期、提前预约、取消规则、工单状态，
 * 以及预约设置 / 时段划分的初始值。
 */

export const APPOINTMENT_GOODS_TYPE = "APPOINTMENT_GOODS";

export const SERVICE_MODE = {
  IN_STORE: "IN_STORE",
  ON_SITE: "ON_SITE",
} as const;

export const SERVICE_MODE_LABEL: Record<string, string> = {
  IN_STORE: "到店服务",
  ON_SITE: "上门服务",
};

export const SLOT_DIVISION_MODE = {
  AUTO: "AUTO",
  CUSTOM: "CUSTOM",
} as const;

export const BOOKABLE_DATE_MODE = {
  EVERY_DAY: "EVERY_DAY",
  CUSTOM: "CUSTOM",
} as const;

export const ADVANCE_MODE = {
  NONE: "NONE",
  REQUIRE_HOURS: "REQUIRE_HOURS",
} as const;

export const CANCEL_MODE = {
  NOT_ALLOWED: "NOT_ALLOWED",
  ALLOW_BEFORE_HOURS: "ALLOW_BEFORE_HOURS",
} as const;

export const FORM_SUBMIT_MODE = {
  PER_APPOINTMENT: "PER_APPOINTMENT",
  PER_ORDER: "PER_ORDER",
} as const;

export const WORK_ORDER_STATUS = {
  PENDING_CLAIM: "PENDING_CLAIM",
  WAIT_VERIFY: "WAIT_VERIFY",
  CLAIMED: "CLAIMED",
  IN_SERVICE: "IN_SERVICE",
  SERVICE_ENDED: "SERVICE_ENDED",
  NO_SHOW: "NO_SHOW",
  REFUNDED: "REFUNDED",
} as const;

export const WORK_ORDER_STATUS_LABEL: Record<string, string> = {
  PENDING_CLAIM: "待领取",
  WAIT_VERIFY: "待核销",
  CLAIMED: "已领取",
  IN_SERVICE: "服务中",
  SERVICE_ENDED: "服务结束",
  NO_SHOW: "逾期未到店",
  REFUNDED: "已退款",
};

export const WEEKDAY_OPTIONS = [
  { label: "周一", value: 1 },
  { label: "周二", value: 2 },
  { label: "周三", value: 3 },
  { label: "周四", value: 4 },
  { label: "周五", value: 5 },
  { label: "周六", value: 6 },
  { label: "周日", value: 7 },
];

export function isAppointmentGoods(goodsType?: string | null): boolean {
  return goodsType === APPOINTMENT_GOODS_TYPE;
}

/** 预约设置初始值 */
export interface AppointmentSettings {
  serviceModes: string[];
  showRemainingQty: boolean;
  bookableDateMode: string;
  /** 可预约天数（数字输入允许清空，故可选） */
  bookableDays?: number;
  bookableCustomStartDate: string;
  bookableCustomEndDate: string;
  bookableWeekdays: number[];
  advanceMode: string;
  /** 提前预约小时数（数字输入允许清空，故可选） */
  advanceHours?: number;
  cancelMode: string;
  /** 取消需提前小时数（数字输入允许清空，故可选） */
  cancelAheadHours?: number;
  formSubmitMode: string;
  systemFormId: string | number | null;
}

export function defaultAppointmentSettings(): AppointmentSettings {
  return {
    serviceModes: [SERVICE_MODE.IN_STORE],
    showRemainingQty: true,
    bookableDateMode: BOOKABLE_DATE_MODE.EVERY_DAY,
    bookableDays: 1,
    bookableCustomStartDate: "",
    bookableCustomEndDate: "",
    bookableWeekdays: [1, 2, 3, 4, 5, 6, 7],
    advanceMode: ADVANCE_MODE.NONE,
    advanceHours: 1,
    cancelMode: CANCEL_MODE.ALLOW_BEFORE_HOURS,
    cancelAheadHours: 2,
    formSubmitMode: FORM_SUBMIT_MODE.PER_APPOINTMENT,
    systemFormId: null,
  };
}

/** 时段划分初始值 */
/** 已确认的一个预约时段 */
export interface AppointmentSlot {
  startTime: string;
  endTime: string;
  /** 是否启用（默认启用） */
  slotEnabled?: boolean;
  [key: string]: unknown;
}

export interface SlotDivision {
  slotDivisionMode: string;
  /** 服务时长（分钟）；数字输入允许清空 */
  serviceDurationMinutes?: number;
  autoStartTime: string;
  autoEndTime: string;
  confirmedSlots: AppointmentSlot[];
  customDrafts: Array<{ startTime: string; endTime: string }>;
}

export function defaultSlotDivision(): SlotDivision {
  return {
    slotDivisionMode: SLOT_DIVISION_MODE.AUTO,
    serviceDurationMinutes: 60,
    autoStartTime: "08:00",
    autoEndTime: "18:00",
    confirmedSlots: [],
    customDrafts: [{ startTime: "08:00", endTime: "09:00" }],
  };
}

export function slotKey(slot: { startTime?: string; endTime?: string }): string {
  return `${slot.startTime}-${slot.endTime}`;
}

/** 表单答案行 */
export interface AppointmentAnswerRow {
  fieldKey: string;
  fieldLabel: string;
  value: unknown;
}

/**
 * 解析预约表单答案 JSON。
 *
 * 兼容两种历史结构：`{ fields: [...], answers: [...] }` 与直接 map。
 * 返回按「每次预约」分组的答案行，空值行会被过滤。
 */
export function parseFormAnswerGroups(
  formAnswerJson: unknown,
): AppointmentAnswerRow[][] {
  if (!formAnswerJson) return [];
  let data: unknown = formAnswerJson;
  if (typeof data === "string") {
    try {
      data = JSON.parse(data);
    } catch {
      return [];
    }
  }
  const record = (data ?? {}) as {
    fields?: unknown;
    answers?: unknown;
  };
  const fields = Array.isArray(record.fields)
    ? (record.fields as Array<{ fieldKey?: string; fieldLabel?: string }>)
    : [];
  const answers = Array.isArray(record.answers) ? record.answers : [];
  return answers
    .map((group) => {
      const map =
        group && typeof group === "object" && !Array.isArray(group)
          ? (group as Record<string, unknown>)
          : {};
      const source = fields.length
        ? fields
        : Object.keys(map).map((key) => ({ fieldKey: key, fieldLabel: key }));
      return source
        .map((field) => ({
          fieldKey: field.fieldKey ?? "",
          fieldLabel: field.fieldLabel || field.fieldKey || "",
          value: map[field.fieldKey ?? ""] ?? "",
        }))
        .filter((row) => row.value !== "" && row.value != null);
    })
    .filter((rows) => rows.length);
}
