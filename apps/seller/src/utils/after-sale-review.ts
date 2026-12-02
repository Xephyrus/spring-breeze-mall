/**
 * 售后审核 / 平台退款：表单校验 + 详情页 UI 分支（从售后详情抽出）。
 */

export type AfterSaleReviewParams = {
  remark?: string;
  serviceStatus?: string;
  actualRefundPrice?: string | number | null;
};

export type AfterSaleTimelineStep = {
  name: string;
  time?: string;
  state: "done" | "active" | "todo" | "abnormal";
};

/** 商家审核：备注必填；同意时退款金额必填 */
export function validateAfterSaleReview(params: AfterSaleReviewParams = {}): string | null {
  if (params.remark === "" || params.remark == null) {
    return "请输入备注信息";
  }
  if (params.serviceStatus === "PASS") {
    if (params.actualRefundPrice === "" || params.actualRefundPrice == null) {
      return "请输入退款金额";
    }
  }
  return null;
}

/** 平台退款备注必填 */
export function validateRefundPriceRemark(remark?: string | null): string | null {
  if (remark === "" || remark == null) {
    return "请输入退款备注";
  }
  return null;
}

/* ------------------------------------------------------------------ *
 * 详情页 UI 分支
 * ------------------------------------------------------------------ */

/** 待审核时展示处理意见表单 */
export function canShowAfterSaleReviewForm(serviceStatus?: string): boolean {
  return serviceStatus === "APPLY";
}

/** 同意时展示实际退款金额输入 */
export function canShowActualRefundField(reviewStatus?: string): boolean {
  return reviewStatus === "PASS";
}

/** 买家已退货 / 后端允许收货时展示确认收货 */
export function canConfirmAfterSaleReceipt(
  info: {
    serviceStatus?: string;
    afterSaleAllowOperationVO?: { rog?: boolean } | null;
  } = {},
): boolean {
  const vo = info.afterSaleAllowOperationVO;
  if (vo && vo.rog) return true;
  return info.serviceStatus === "BUYER_RETURN";
}

/** 摘要条状态色 class */
export function resolveAfterSaleStatusClass(serviceStatus?: string): string {
  if (serviceStatus === "COMPLETE") return "is-success";
  if (["REFUSE", "SELLER_TERMINATION", "BUYER_CANCEL"].includes(serviceStatus || "")) {
    return "is-danger";
  }
  if (serviceStatus === "APPLY") return "is-warning";
  return "is-primary";
}

/** 规格 JSON / 纯文本展示 */
export function formatAfterSaleSpecsText(specs?: unknown): string {
  if (!specs) return "";
  try {
    const arr = JSON.parse(String(specs));
    if (Array.isArray(arr)) {
      const text = arr
        .filter((it) => (it.name || it.key) && it.value)
        .map((it) => `${it.name || it.key}: ${it.value}`)
        .join("，");
      return text || "";
    }
    return "";
  } catch {
    return String(specs);
  }
}

/**
 * 售后进度时间线。
 * 异常态只两步；正常态按仅退款 / 退货退款分支映射 active 下标。
 */
export function buildAfterSaleTimelineSteps(
  info: {
    serviceStatus?: string;
    createTime?: string;
    mDeliverTime?: string;
    refundTime?: string;
  } = {},
  isRefundOnly = false,
): AfterSaleTimelineStep[] {
  if (!info.serviceStatus) return [];
  const abnormalNames: Record<string, string> = {
    REFUSE: "商家拒绝",
    BUYER_CANCEL: "买家取消售后",
    SELLER_TERMINATION: "商家终止售后",
  };
  const s = info.serviceStatus;
  if (abnormalNames[s]) {
    return [
      { name: "提交申请", state: "done", time: info.createTime },
      { name: abnormalNames[s], state: "abnormal" },
    ];
  }
  const steps: Array<{ name: string; time?: string }> = isRefundOnly
    ? [
        { name: "提交申请", time: info.createTime },
        { name: "商家审核" },
        { name: "退款完成", time: info.refundTime },
      ]
    : [
        { name: "提交申请", time: info.createTime },
        { name: "商家审核" },
        { name: "买家退货", time: info.mDeliverTime },
        { name: "商家收货" },
        { name: "退款完成", time: info.refundTime },
      ];
  const activeIdx = isRefundOnly
    ? ({ APPLY: 0, PASS: 1, WAIT_REFUND: 1, COMPLETE: 2 } as Record<string, number>)[s]
    : (
        {
          APPLY: 0,
          PASS: 1,
          BUYER_RETURN: 2,
          SELLER_CONFIRM: 3,
          WAIT_REFUND: 3,
          COMPLETE: 4,
        } as Record<string, number>
      )[s];
  if (activeIdx === undefined) return [];
  const lastIdx = steps.length - 1;
  return steps.map((step, i) => ({
    ...step,
    state:
      i < activeIdx || (activeIdx === lastIdx && s === "COMPLETE")
        ? "done"
        : i === activeIdx
          ? "active"
          : "todo",
  }));
}
