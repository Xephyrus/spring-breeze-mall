/**
 * 平台端售后审核 / 退款表单校验。
 * 从 after-sale-order-detail.vue 抽出，避免大页面里埋 if。
 */

/** 商家审核提交：备注必填，实际退款金额必填 */
export function validateAfterSaleReview(input: {
  remark?: string | null;
  actualRefundPrice?: unknown;
}): string | null {
  if (!String(input.remark ?? "").trim()) return "请输入审核备注信息";
  if (input.actualRefundPrice == null || String(input.actualRefundPrice) === "") {
    return "请输入实际退款金额";
  }
  return null;
}

/** 平台退款：备注必填 */
export function validatePlatformRefundRemark(remark?: string | null): string | null {
  if (!String(remark ?? "").trim()) return "请输入退款备注信息";
  return null;
}
