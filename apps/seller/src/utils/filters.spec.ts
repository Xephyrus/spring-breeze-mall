import { describe, expect, it } from "vitest";
import { formatPrice, secrecyMobile, unixToDate, unixWhether, xssFilter } from "./filters";

/**
 * seller 通用过滤器的单元测试（与 manager 同源断言）。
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

  it("非 11 位数字原样返回", () => {
    expect(secrecyMobile("010-12345678")).toBe("010-12345678");
    expect(secrecyMobile("")).toBe("");
  });
});

describe("unixToDate", () => {
  it("秒级时间戳按 yyyy-MM-dd hh:mm:ss 输出", () => {
    const text = unixToDate(1700028800);
    expect(text).toMatch(/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/);
  });

  it("空时间戳返回空串而不是 Invalid Date", () => {
    expect(unixToDate(undefined)).toBe("");
    expect(unixToDate(null)).toBe("");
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

  it("未知状态返回 undefined", () => {
    expect(unixWhether("UNKNOWN")).toBeUndefined();
  });
});

describe("xssFilter", () => {
  it("空值返回空串", () => {
    expect(xssFilter(null)).toBe("");
    expect(xssFilter(undefined)).toBe("");
  });

  it("剥离 script 标签", () => {
    const out = xssFilter('<p>ok</p><script lang="ts">alert(1)</script>');
    expect(out).toContain("<p>ok</p>");
    expect(out.toLowerCase()).not.toContain("<script");
  });
});
