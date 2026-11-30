export const PROCUREMENT_STATUS: Record<string, string> = {
  DRAFT: "待提交",
  SUBMITTED: "已提交",
  PENDING_INBOUND: "待入库",
  PARTIAL_INBOUND: "部分入库",
  CLOSED: "已关闭",
  COMPLETED: "已完成",
  REJECTED: "已拒绝",
};

export const PROCUREMENT_STATUS_TAG: Record<string, string> = {
  DRAFT: "info",
  SUBMITTED: "warning",
  PENDING_INBOUND: "primary",
  PARTIAL_INBOUND: "warning",
  CLOSED: "info",
  COMPLETED: "success",
  REJECTED: "danger",
};

export const DAMAGE_STATUS: Record<string, string> = {
  DRAFT: "待提交",
  SUBMITTED: "待审核",
  APPROVED: "已通过",
  REJECTED: "已驳回",
  CANCELLED: "已作废",
  COMPLETED: "已完成",
};

export const DAMAGE_STATUS_TAG: Record<string, string> = {
  DRAFT: "info",
  SUBMITTED: "warning",
  APPROVED: "primary",
  REJECTED: "danger",
  CANCELLED: "info",
  COMPLETED: "success",
};

export const MARKET_ENABLE: Record<string, string> = {
  UPPER: "上架",
  DOWN: "下架",
};

export function procurementStatusText(status?: string | null): string {
  return PROCUREMENT_STATUS[status ?? ""] || status || "-";
}

export function procurementStatusTag(status?: string | null): string {
  return PROCUREMENT_STATUS_TAG[status ?? ""] || "info";
}

export function damageStatusText(status?: string | null): string {
  return DAMAGE_STATUS[status ?? ""] || status || "-";
}

export function damageStatusTag(status?: string | null): string {
  return DAMAGE_STATUS_TAG[status ?? ""] || "info";
}

export function formatMoney(val: unknown): string {
  if (val === null || val === undefined || val === "") return "0.00";
  return Number(val).toFixed(2);
}

export function exportCsv(filename: string, headers: unknown[], rows: unknown[][]): void {
  const escape = (v: unknown) => {
    const s = v == null ? "" : String(v);
    if (s.includes(",") || s.includes('"') || s.includes("\n")) {
      return `"${s.replace(/"/g, '""')}"`;
    }
    return s;
  };
  const lines = [headers.map(escape).join(",")];
  rows.forEach((row) => lines.push(row.map(escape).join(",")));
  const blob = new Blob(["\uFEFF" + lines.join("\n")], { type: "text/csv;charset=utf-8;" });
  const link = document.createElement("a");
  link.href = URL.createObjectURL(blob);
  link.download = filename;
  link.click();
  URL.revokeObjectURL(link.href);
}
