import { describe, expect, it } from "vitest";
import { formatPrice, secrecyMobile, unixToDate, unixWhether } from "./filters";

/**
 * manager 通用过滤器的单元测试。
 *
 * 选这几个函数做首批覆盖，是因为它们被列表/详情页大量复用，
 * 且都是纯函数——出问题时表现是「金额少个 0」「手机号没打码」这类难察觉的显示错误。
 */
describe("formatPrice", () => {
  it("保留两位小数并加千分位", () => {
    expect(formatPrice(1234.5)).toBe("1,234.50");
    expect(formatPrice("1234567.891")).toBe("1,234,567.89");
  });

  it("空值与非法值统一返回 0.00", () => {
    expect(formatPrice(null)).toBe("0.00");
    expect(formatPrice(undefined)).toBe("0.00");
    expect(formatPrice("")).toBe("0.00");
    expect(formatPrice("abc")).toBe("0.00");
  });

  it("0 不会被当成空值", () => {
    expect(formatPrice(0)).toBe("0.00");
  });
});

describe("secrecyMobile", () => {
  it("11 位手机号中间四位打码", () => {
    expect(secrecyMobile("13800138000")).toBe("138****8000");
  });

  it("非 11 位数字原样返回（不误伤固定电话/工号）", () => {
    expect(secrecyMobile("010-12345678")).toBe("010-12345678");
    expect(secrecyMobile("")).toBe("");
  });
});

describe("unixToDate", () => {
  it("秒级时间戳按 yyyy-MM-dd hh:mm:ss 输出", () => {
    // 2023-11-15 06:13:20 UTC → 本地时区不同，这里只断言「结构正确」
    const text = unixToDate(1700028800);
    expect(text).toMatch(/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/);
  });

  it("空时间戳返回空串而不是 Invalid Date", () => {
    expect(unixToDate(undefined)).toBe("");
    expect(unixToDate(0) === "" || /^\d{4}-/.test(unixToDate(0))).toBe(true);
  });

  it("支持自定义格式", () => {
    expect(unixToDate(1700028800, "yyyy/MM/dd")).toMatch(/^\d{4}\/\d{2}\/\d{2}$/);
  });
});

describe("unixWhether", () => {
  it("YES / NO 映射为中文", () => {
    expect(unixWhether("YES")).toBe("是");
    expect(unixWhether("NO")).toBe("否");
  });

  it("未知状态返回 undefined（模板里会显示空）", () => {
    expect(unixWhether("UNKNOWN")).toBeUndefined();
  });
});
