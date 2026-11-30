import { describe, expect, it } from "vitest";
import {
  validateAfterSaleReview,
  validatePlatformRefundRemark,
} from "./after-sale-review";

/**
 * 平台端售后审核 / 退款备注校验：漏校验会空备注或空金额入库。
 */
describe("validateAfterSaleReview", () => {
  it("备注为空时报错", () => {
    expect(validateAfterSaleReview({ remark: "" })).toBe("请输入审核备注信息");
    expect(validateAfterSaleReview({})).toBe("请输入审核备注信息");
    expect(validateAfterSaleReview({ remark: "  " })).toBe("请输入审核备注信息");
  });

  it("实际退款金额必填", () => {
    expect(validateAfterSaleReview({ remark: "同意", actualRefundPrice: "" })).toBe(
      "请输入实际退款金额"
    );
    expect(validateAfterSaleReview({ remark: "同意", actualRefundPrice: null })).toBe(
      "请输入实际退款金额"
    );
    expect(validateAfterSaleReview({ remark: "同意", actualRefundPrice: 12.5 })).toBeNull();
  });
});

describe("validatePlatformRefundRemark", () => {
  it("退款备注必填", () => {
    expect(validatePlatformRefundRemark("")).toBe("请输入退款备注信息");
    expect(validatePlatformRefundRemark(null)).toBe("请输入退款备注信息");
    expect(validatePlatformRefundRemark("已退款")).toBeNull();
  });
});
