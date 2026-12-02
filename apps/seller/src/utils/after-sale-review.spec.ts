import { describe, expect, it } from "vitest";
import {
  buildAfterSaleTimelineSteps,
  canConfirmAfterSaleReceipt,
  canShowActualRefundField,
  canShowAfterSaleReviewForm,
  formatAfterSaleSpecsText,
  resolveAfterSaleStatusClass,
  validateAfterSaleReview,
  validateRefundPriceRemark,
} from "./after-sale-review";

/**
 * 售后审核：校验 + 详情页 UI 分支（表单显隐、时间线、状态色）。
 */
describe("validateAfterSaleReview", () => {
  it("备注为空时报错", () => {
    expect(validateAfterSaleReview({ remark: "" })).toBe("请输入备注信息");
    expect(validateAfterSaleReview({})).toBe("请输入备注信息");
  });

  it("同意时退款金额必填；拒绝只需备注", () => {
    expect(
      validateAfterSaleReview({
        remark: "同意",
        serviceStatus: "PASS",
        actualRefundPrice: "",
      }),
    ).toBe("请输入退款金额");
    expect(
      validateAfterSaleReview({
        remark: "同意",
        serviceStatus: "PASS",
        actualRefundPrice: 10,
      }),
    ).toBeNull();
    expect(
      validateAfterSaleReview({
        remark: "拒绝",
        serviceStatus: "REFUSE",
        actualRefundPrice: "",
      }),
    ).toBeNull();
  });
});

describe("validateRefundPriceRemark", () => {
  it("平台退款备注必填", () => {
    expect(validateRefundPriceRemark("")).toBe("请输入退款备注");
    expect(validateRefundPriceRemark(null)).toBe("请输入退款备注");
    expect(validateRefundPriceRemark("已退")).toBeNull();
  });
});

describe("售后详情 UI 分支", () => {
  it("审核表单 / 实际退款金额显隐", () => {
    expect(canShowAfterSaleReviewForm("APPLY")).toBe(true);
    expect(canShowAfterSaleReviewForm("PASS")).toBe(false);
    expect(canShowActualRefundField("PASS")).toBe(true);
    expect(canShowActualRefundField("REFUSE")).toBe(false);
  });

  it("确认收货：rog 或 BUYER_RETURN", () => {
    expect(canConfirmAfterSaleReceipt({ afterSaleAllowOperationVO: { rog: true } })).toBe(true);
    expect(canConfirmAfterSaleReceipt({ serviceStatus: "BUYER_RETURN" })).toBe(true);
    expect(canConfirmAfterSaleReceipt({ serviceStatus: "PASS" })).toBe(false);
  });

  it("摘要状态色", () => {
    expect(resolveAfterSaleStatusClass("COMPLETE")).toBe("is-success");
    expect(resolveAfterSaleStatusClass("REFUSE")).toBe("is-danger");
    expect(resolveAfterSaleStatusClass("APPLY")).toBe("is-warning");
    expect(resolveAfterSaleStatusClass("PASS")).toBe("is-primary");
  });

  it("规格 JSON / 非 JSON", () => {
    expect(formatAfterSaleSpecsText('[{"name":"颜色","value":"红"}]')).toBe("颜色: 红");
    expect(formatAfterSaleSpecsText("红 M")).toBe("红 M");
    expect(formatAfterSaleSpecsText("")).toBe("");
  });

  it("时间线：异常两步；仅退款 / 退货退款 active 映射", () => {
    const refused = buildAfterSaleTimelineSteps(
      { serviceStatus: "REFUSE", createTime: "t0" },
      false,
    );
    expect(refused).toHaveLength(2);
    expect(refused[1]).toMatchObject({ name: "商家拒绝", state: "abnormal" });

    const refundOnly = buildAfterSaleTimelineSteps(
      { serviceStatus: "PASS", createTime: "t0" },
      true,
    );
    expect(refundOnly.map((s) => s.state)).toEqual(["done", "active", "todo"]);

    const returnGoods = buildAfterSaleTimelineSteps(
      { serviceStatus: "BUYER_RETURN", createTime: "t0", mDeliverTime: "t1" },
      false,
    );
    expect(returnGoods).toHaveLength(5);
    expect(returnGoods[2].state).toBe("active");
    expect(returnGoods[2].time).toBe("t1");

    const done = buildAfterSaleTimelineSteps(
      { serviceStatus: "COMPLETE", createTime: "t0", refundTime: "t2" },
      true,
    );
    expect(done.every((s) => s.state === "done")).toBe(true);
  });
});
