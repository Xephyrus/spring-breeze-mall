/**
 * 采购 / 报损 / 上架状态常量与导出工具（商家端）。
 *
 * 状态文案与标签色集中在这里，列表页、详情页、导出共用。
 */

/** 采购单状态文案 */
export const PROCUREMENT_STATUS: Record<string, string> = {
  DRAFT: "待提交",
  SUBMITTED: "已提交",
  PENDING_INBOUND: "待入库",
  PARTIAL_INBOUND: "部分入库",
  CLOSED: "已关闭",
  COMPLETED: "已完成",
  REJECTED: "已拒绝",
};

/** 采购单状态标签色（Element Plus tag type） */
export const PROCUREMENT_STATUS_TAG: Record<string, string> = {
  DRAFT: "info",
  SUBMITTED: "warning",
  PENDING_INBOUND: "primary",
  PARTIAL_INBOUND: "warning",
  CLOSED: "info",
  COMPLETED: "success",
  REJECTED: "danger",
};

/** 报损单状态文案 */
export const DAMAGE_STATUS: Record<string, string> = {
  DRAFT: "待提交",
  SUBMITTED: "待审核",
  APPROVED: "已通过",
  REJECTED: "已驳回",
  CANCELLED: "已作废",
  COMPLETED: "已完成",
};

/** 报损单状态标签色 */
export const DAMAGE_STATUS_TAG: Record<string, string> = {
  DRAFT: "info",
  SUBMITTED: "warning",
  APPROVED: "primary",
  REJECTED: "danger",
  CANCELLED: "info",
  COMPLETED: "success",
};

/** 上架状态 */
export const MARKET_ENABLE: Record<string, string> = {
  UPPER: "上架",
  DOWN: "下架",
};

export function procurementStatusText(status?: string | null): string {
  if (!status) return "-";
  return PROCUREMENT_STATUS[status] || status;
}

export function procurementStatusTag(
  status?: string | null,
): "primary" | "success" | "warning" | "info" | "danger" {
  if (!status) return "info";
  const tag = PROCUREMENT_STATUS_TAG[status];
  return (tag as "primary" | "success" | "warning" | "info" | "danger") || "info";
}

export function damageStatusText(status?: string | null): string {
  if (!status) return "-";
  return DAMAGE_STATUS[status] || status;
}

export function damageStatusTag(
  status?: string | null,
): "primary" | "success" | "warning" | "info" | "danger" {
  if (!status) return "info";
  const tag = DAMAGE_STATUS_TAG[status];
  return (tag as "primary" | "success" | "warning" | "info" | "danger") || "info";
}

/** 金额展示：空值按 0.00，其余保留两位 */
export function formatMoney(val?: number | string | null): string {
  if (val === null || val === undefined || val === "") return "0.00";
  const n = Number(val);
  return Number.isNaN(n) ? "0.00" : n.toFixed(2);
}

/** CSV 单元格转义：含逗号 / 引号 / 换行时加引号并转义内部引号 */
function escapeCsvCell(value: unknown): string {
  const s = value == null ? "" : String(value);
  if (s.includes(",") || s.includes('"') || s.includes("\n")) {
    return `"${s.replace(/"/g, '""')}"`;
  }
  return s;
}

/**
 * 导出 CSV（前端生成 Blob 下载）。
 *
 * @param filename 文件名（含 .csv）
 * @param headers 表头
 * @param rows 数据行，单元格按字符串导出
 */
export function exportCsv(
  filename: string,
  headers: string[],
  rows: Array<Array<string | number | boolean | null | undefined>>,
): void {
  const lines = [headers.map(escapeCsvCell).join(",")];
  for (const row of rows) {
    lines.push(row.map(escapeCsvCell).join(","));
  }
  // BOM 让 Excel 正确识别 UTF-8
  const blob = new Blob(["\uFEFF" + lines.join("\n")], { type: "text/csv;charset=utf-8;" });
  const link = document.createElement("a");
  const url = URL.createObjectURL(blob);
  link.href = url;
  link.download = filename;
  link.click();
  URL.revokeObjectURL(url);
}
