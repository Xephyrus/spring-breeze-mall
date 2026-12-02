import { describe, expect, it } from "vitest";
import { goodsDisplayPrice, secrecyMobile, unixToDate, unitAddress, unitPrice } from "./filters";

/**
 * buyer 全局过滤器（$filters）的单元测试。
 *
 * 买家端商品价、地址、手机号都走这些函数：价格显示错一位、地址里的逗号没替换，
 * 都是用户能直接看到的问题，所以纳入首批单测。
 *
 * `unitPrice` / `secrecyMobile` 来自 @spring-breeze/shared。
 */
describe("unitPrice", () => {
  it("默认输出单位 + 千分位金额", () => {
    expect(unitPrice(2999)).toBe("2,999.00");
    expect(unitPrice(2999, "¥")).toBe("¥2,999.00");
  });

  it("before 只取整数部分，after 只取小数部分", () => {
    expect(unitPrice(2999.5, undefined, "before")).toBe("2,999");
    expect(unitPrice(2999.5, undefined, "after")).toBe("50");
  });

  it("空值按 0 处理", () => {
    expect(unitPrice(null)).toBe("0.00");
    expect(unitPrice(undefined)).toBe("0.00");
  });
});

describe("unixToDate", () => {
  it("秒级时间戳按格式输出", () => {
    const text = unixToDate(1700028800);
    expect(text).toMatch(/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/);
  });

  it("空时间戳返回空串", () => {
    expect(unixToDate()).toBe("");
    expect(unixToDate(null)).toBe("");
    expect(unixToDate(0)).toBe("");
  });

  it("支持自定义格式", () => {
    expect(unixToDate(1700028800, "yyyy/MM/dd")).toMatch(/^\d{4}\/\d{2}\/\d{2}$/);
  });
});

describe("unitAddress", () => {
  it("逗号替换成空格", () => {
    expect(unitAddress("浙江省,杭州市,西湖区")).toBe("浙江省 杭州市 西湖区");
  });

  it("空值返回空串", () => {
    expect(unitAddress(null)).toBe("");
    expect(unitAddress("")).toBe("");
  });
});

describe("secrecyMobile", () => {
  it("11 位手机号中间四位打码", () => {
    expect(secrecyMobile("13888888888")).toBe("138****8888");
    expect(secrecyMobile(13888888888)).toBe("138****8888");
  });

  it("非手机号原样返回", () => {
    expect(secrecyMobile("010-12345678")).toBe("010-12345678");
  });
});

describe("goodsDisplayPrice", () => {
  it("有单品立减且活动价大于 0 时用活动价", () => {
    expect(
      goodsDisplayPrice({
        promotionMap: { "SINGLE_REDUCTION-1": {} },
        promotionPrice: 88,
        price: 100,
      }),
    ).toBe(88);
  });

  it("没有单品立减时用原价", () => {
    expect(
      goodsDisplayPrice({ promotionMap: { FULL_MINUS: {} }, promotionPrice: 88, price: 100 }),
    ).toBe(100);
  });

  it("活动价非法（0 / 空）时回落到原价", () => {
    expect(
      goodsDisplayPrice({
        promotionMap: { "SINGLE_REDUCTION-1": {} },
        promotionPrice: 0,
        price: 100,
      }),
    ).toBe(100);
    expect(goodsDisplayPrice({ price: 100 })).toBe(100);
  });

  it("空对象返回 undefined", () => {
    expect(goodsDisplayPrice()).toBeUndefined();
  });
});
