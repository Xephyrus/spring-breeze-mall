import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { formatDate, formatDateShort } from "./date";

/**
 * im 时间显示的单元测试。
 *
 * `formatDateShort` 有六个分支：刚刚 / 今天（时:分）/ 昨天 / 前天 / 7 天内星期 / 完整日期。
 * 这些分支依赖「当前时间」，所以用假定时器把 now 固定下来，避免测试在早上/深夜跑出不同结果。
 */
const at = (y: number, m: number, d: number, h = 0, min = 0, s = 0, ms = 0) =>
  new Date(y, m - 1, d, h, min, s, ms);

const dayMs = 24 * 60 * 60 * 1000;

// 固定「现在」为 2026-03-15 12:00:00（周日）
const FIXED_NOW = at(2026, 3, 15, 12, 0, 0);

describe("formatDate", () => {
  it("按占位符个数决定是否补零", () => {
    const d = at(2026, 3, 5, 8, 9, 4);
    expect(formatDate(d, "yyyy-MM-dd hh:mm:ss")).toBe("2026-03-05 08:09:04");
    expect(formatDate(d, "yyyy-M-d h:m:s")).toBe("2026-3-5 8:9:4");
  });

  it("支持季度与毫秒", () => {
    const d = at(2026, 8, 15, 0, 0, 0, 42);
    expect(formatDate(d, "q")).toBe("3");
    expect(formatDate(d, "S")).toBe("42");
  });

  it("yy 取年份后两位", () => {
    expect(formatDate(at(2026, 1, 1), "yy")).toBe("26");
  });
});

describe("formatDateShort", () => {
  beforeEach(() => {
    vi.useFakeTimers();
    vi.setSystemTime(FIXED_NOW);
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it("60 秒内显示「刚刚」", () => {
    expect(formatDateShort(FIXED_NOW.getTime() - 10_000)).toBe("刚刚");
  });

  it("今天更早的时间显示「时:分」", () => {
    expect(formatDateShort(at(2026, 3, 15, 9, 30).getTime())).toBe("09:30");
  });

  it("昨天显示「昨天」（默认不带时分）", () => {
    expect(formatDateShort(at(2026, 3, 14, 9, 30).getTime())).toBe("昨天");
  });

  it("mustIncludeTime=true 时昨天/前天带时分", () => {
    expect(formatDateShort(at(2026, 3, 14, 9, 30).getTime(), true)).toBe("昨天 09:30");
    expect(formatDateShort(at(2026, 3, 13, 9, 30).getTime(), true)).toBe("前天 09:30");
  });

  it("前天显示「前天」", () => {
    expect(formatDateShort(at(2026, 3, 13, 9, 30).getTime())).toBe("前天");
  });

  it("7 天内显示星期几", () => {
    // 2026-03-12 是周四
    expect(formatDateShort(at(2026, 3, 12, 9, 30).getTime())).toBe("星期四");
    expect(formatDateShort(at(2026, 3, 12, 9, 30).getTime(), true)).toBe("星期四 09:30");
  });

  it("超过 7 天且同年显示 yyyy/M/d", () => {
    expect(formatDateShort(FIXED_NOW.getTime() - 20 * dayMs)).toBe("2026/2/23");
  });

  it("往年显示完整日期，mustIncludeTime 时带时分", () => {
    const oldTimestamp = at(2020, 1, 2, 3, 4).getTime();
    expect(formatDateShort(oldTimestamp)).toBe("2020/1/2");
    expect(formatDateShort(oldTimestamp, true)).toBe("2020/1/2 03:04");
  });

  it("接受字符串时间戳", () => {
    expect(formatDateShort(String(at(2026, 3, 15, 9, 30).getTime()))).toBe("09:30");
  });
});
