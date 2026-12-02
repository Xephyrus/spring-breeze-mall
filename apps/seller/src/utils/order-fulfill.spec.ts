import { describe, expect, it } from "vitest";
import {
  FULFILLMENT_MODE_LABEL,
  buildFulfillItems,
  buildFulfillPayload,
  canShowFulfillModeSelector,
  canShowShipButton,
  filterDeliverableOrderItems,
  getFulfillmentModeLabel,
  getFulfillmentTagType,
  getRemainingDeliveryNum,
  isNoDeliveryPackage,
  isNonShippableOrder,
  needsFulfillFormValidate,
  resolveDefaultFulfillmentMode,
  shouldShowFulfillLogistics,
  shouldShowFulfillRemark,
  shouldShowSplitItems,
  validateFulfillForm,
} from "./order-fulfill";
import { formatGoodsSpecs } from "./goods-specs";

/**
 * seller 发货表单 / 规格展示的单元测试。
 *
 * 这两块都是「纯函数 + 大量 if」的业务规则集中地：
 * 发货方式选错、规格显示错，商家端排查成本很高，所以优先覆盖。
 */
describe("formatGoodsSpecs", () => {
  it("对象规格按「名：值」拼接，过滤 images", () => {
    expect(formatGoodsSpecs({ 颜色: "红", 尺码: "M", images: "x.png" })).toBe("颜色：红，尺码：M");
  });

  it("JSON 字符串规格会先解析", () => {
    expect(formatGoodsSpecs('{"颜色":"蓝"}')).toBe("颜色：蓝");
  });

  it("历史纯文本规格原样返回", () => {
    expect(formatGoodsSpecs("红 M")).toBe("红 M");
  });

  it("空值统一返回占位符 -", () => {
    expect(formatGoodsSpecs(null)).toBe("-");
    expect(formatGoodsSpecs("")).toBe("-");
    expect(formatGoodsSpecs("   ")).toBe("-");
    expect(formatGoodsSpecs(["a"])).toBe("-");
    expect(formatGoodsSpecs({ images: "x.png" })).toBe("-");
  });
});

describe("isNonShippableOrder", () => {
  it("电子卡券 / 虚拟商品 / 自提都不走商家发货", () => {
    expect(isNonShippableOrder({ orderType: "E_COUPON" })).toBe(true);
    expect(isNonShippableOrder({ orderType: "VIRTUAL" })).toBe(true);
    expect(isNonShippableOrder({ orderType: "NORMAL", deliveryMethod: "SELF_PICK_UP" })).toBe(true);
  });

  it("普通快递订单可发货", () => {
    expect(isNonShippableOrder({ orderType: "NORMAL", deliveryMethod: "LOGISTICS" })).toBe(false);
  });
});

describe("canShowShipButton", () => {
  it("需要同时满足 allowOperation.ship 且订单可发货", () => {
    expect(canShowShipButton({ ship: true }, { orderType: "NORMAL" })).toBe(true);
    expect(canShowShipButton({ ship: false }, { orderType: "NORMAL" })).toBe(false);
    expect(canShowShipButton({ ship: true }, { orderType: "VIRTUAL" })).toBe(false);
  });
});

describe("validateFulfillForm", () => {
  it("整单发货必须有物流公司与运单号", () => {
    expect(validateFulfillForm("WHOLE", {})).toBe("请选择物流公司");
    expect(validateFulfillForm("WHOLE", { logisticsId: 1 })).toBe("请填写运单号");
    expect(validateFulfillForm("WHOLE", { logisticsId: 1, logisticsNo: "   " })).toBe(
      "请填写运单号",
    );
    expect(validateFulfillForm("WHOLE", { logisticsId: 1, logisticsNo: "SF1" })).toBeNull();
  });

  it("拆单发货必须有商品且数量大于 0", () => {
    const base = { logisticsId: 1, logisticsNo: "SF1" };
    expect(validateFulfillForm("SPLIT", base)).toBe("请至少选择一个商品");
    expect(validateFulfillForm("SPLIT", { ...base, items: [{ deliveryNum: 0 }] })).toBe(
      "发货数量必须大于0",
    );
    expect(validateFulfillForm("SPLIT", { ...base, items: [{ deliveryNum: 2 }] })).toBeNull();
  });

  it("无需配送不能填物流信息，备注有长度上限", () => {
    expect(validateFulfillForm("NO_DELIVERY", { logisticsNo: "SF1" })).toBe(
      "无需配送不能填写物流信息",
    );
    expect(validateFulfillForm("NO_DELIVERY", { deliveryRemark: "a".repeat(501) })).toBe(
      "备注不能超过500字",
    );
    expect(validateFulfillForm("NO_DELIVERY", { deliveryRemark: "正常备注" })).toBeNull();
  });
});

describe("发货方式文案与默认值", () => {
  it("已知方式给中文，未知方式原样返回", () => {
    expect(getFulfillmentModeLabel("WHOLE")).toBe(FULFILLMENT_MODE_LABEL.WHOLE);
    expect(getFulfillmentModeLabel("WHATEVER")).toBe("WHATEVER");
    expect(getFulfillmentModeLabel("")).toBe("-");
  });

  it("部分发货订单只允许拆单", () => {
    expect(resolveDefaultFulfillmentMode({ fulfillSplit: true }, "PARTS_DELIVERED")).toBe("SPLIT");
    expect(resolveDefaultFulfillmentMode({ fulfillWhole: true }, "PARTS_DELIVERED")).toBeNull();
  });

  it("其余情况按 整单 → 拆单 → 无需配送 顺序取第一个可用", () => {
    expect(resolveDefaultFulfillmentMode({ fulfillWhole: true, fulfillSplit: true })).toBe("WHOLE");
    expect(resolveDefaultFulfillmentMode({ fulfillSplit: true })).toBe("SPLIT");
    expect(resolveDefaultFulfillmentMode({ fulfillNoDelivery: true })).toBe("NO_DELIVERY");
    expect(resolveDefaultFulfillmentMode({})).toBeNull();
  });

  it("isNoDeliveryPackage 兼容 fulfillmentMode 与 logisticsRequired 两种标记", () => {
    expect(isNoDeliveryPackage({ fulfillmentMode: "NO_DELIVERY" })).toBe(true);
    expect(isNoDeliveryPackage({ logisticsRequired: false })).toBe(true);
    expect(isNoDeliveryPackage({ logisticsRequired: true })).toBe(false);
    expect(isNoDeliveryPackage(null)).toBe(false);
  });
});

describe("buildFulfillItems / buildFulfillPayload", () => {
  it("只保留数量大于 0 的勾选项", () => {
    expect(buildFulfillItems(["a", "b", "c"], { a: 2, b: 0, c: "3" })).toEqual([
      { orderItemId: "a", deliveryNum: 2 },
      { orderItemId: "c", deliveryNum: 3 },
    ]);
  });

  it("整单 payload 带物流；无需配送只带非空备注；拆单带 items", () => {
    expect(
      buildFulfillPayload({
        fulfillmentMode: "WHOLE",
        logisticsId: 9,
        logisticsNo: "SF1",
        deliveryRemark: "忽略",
      }),
    ).toEqual({
      fulfillmentMode: "WHOLE",
      logisticsId: 9,
      logisticsNo: "SF1",
    });

    expect(
      buildFulfillPayload({
        fulfillmentMode: "NO_DELIVERY",
        deliveryRemark: "  自提  ",
        logisticsId: 1,
      }),
    ).toEqual({
      fulfillmentMode: "NO_DELIVERY",
      deliveryRemark: "自提",
    });

    expect(
      buildFulfillPayload({
        fulfillmentMode: "SPLIT",
        logisticsId: 1,
        logisticsNo: "YT1",
        selectedOrderItemIds: ["x"],
        deliveryNumMap: { x: 1 },
      }),
    ).toEqual({
      fulfillmentMode: "SPLIT",
      logisticsId: 1,
      logisticsNo: "YT1",
      items: [{ orderItemId: "x", deliveryNum: 1 }],
    });
  });
});

describe("发货弹窗 UI 分支", () => {
  it("方式选择器：部分发货隐藏；可选方式须多于 1 个", () => {
    expect(
      canShowFulfillModeSelector("PARTS_DELIVERED", {
        fulfillWhole: true,
        fulfillSplit: true,
      }),
    ).toBe(false);
    expect(canShowFulfillModeSelector("UNDELIVERED", { fulfillWhole: true })).toBe(false);
    expect(
      canShowFulfillModeSelector("UNDELIVERED", {
        fulfillWhole: true,
        fulfillNoDelivery: true,
      }),
    ).toBe(true);
  });

  it("物流 / 备注 / 拆单表 / EP 校验路径随 mode 切换", () => {
    expect(shouldShowFulfillLogistics("WHOLE")).toBe(true);
    expect(shouldShowFulfillLogistics("NO_DELIVERY")).toBe(false);
    expect(shouldShowFulfillRemark("NO_DELIVERY")).toBe(true);
    expect(shouldShowFulfillRemark("SPLIT")).toBe(false);
    expect(shouldShowSplitItems("SPLIT")).toBe(true);
    expect(needsFulfillFormValidate("WHOLE")).toBe(true);
    expect(needsFulfillFormValidate("NO_DELIVERY")).toBe(false);
  });

  it("标签色与待发数量", () => {
    expect(getFulfillmentTagType("NO_DELIVERY")).toBe("info");
    expect(getFulfillmentTagType("SPLIT")).toBe("warning");
    expect(getFulfillmentTagType("WHOLE")).toBe("primary");

    expect(getRemainingDeliveryNum({ remainDeliverNumber: 2 })).toBe(2);
    expect(getRemainingDeliveryNum({ num: 5 }, 3)).toBe(2);
    expect(getRemainingDeliveryNum({ remainDeliverNumber: -1 })).toBe(0);
  });

  it("过滤可发货行", () => {
    const rows = [
      { id: "a", remain: 1 },
      { id: "", remain: 2 },
      { id: "c", remain: 0 },
    ];
    expect(
      filterDeliverableOrderItems(
        rows,
        (r) => r.id,
        (r) => r.remain,
      ),
    ).toEqual([{ id: "a", remain: 1 }]);
  });
});
