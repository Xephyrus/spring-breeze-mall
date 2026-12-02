import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import {
  applyThemeToDocument,
  cacheTheme,
  fetchAndApplyTheme,
  getDefaultTheme,
  loadCachedTheme,
  normalizeTheme,
} from "./theme";

/**
 * 买家端主题：缺字段要打底默认红；缓存过期必须失效，否则站点换色不生效。
 */
describe("normalizeTheme / getDefaultTheme", () => {
  it("缺字段用默认色；完整对象原样规范化", () => {
    expect(normalizeTheme({})).toEqual(getDefaultTheme());
    expect(normalizeTheme({ themeColor: "#111" })).toEqual({
      themeColor: "#111",
      lightColor: "#ff6b35",
      aiderLightColor: "#ff9f28",
    });
  });
});

describe("cacheTheme / loadCachedTheme", () => {
  beforeEach(() => {
    localStorage.clear();
    vi.useFakeTimers();
    vi.setSystemTime(new Date("2026-11-30T12:00:00"));
  });
  afterEach(() => {
    vi.useRealTimers();
    localStorage.clear();
  });

  it("缓存 1 小时内可读；过期返回 null", () => {
    const theme = getDefaultTheme();
    cacheTheme(theme);
    expect(loadCachedTheme()).toEqual(theme);

    vi.setSystemTime(new Date("2026-11-30T13:30:00"));
    expect(loadCachedTheme()).toBeNull();
  });
});

describe("applyThemeToDocument", () => {
  it("写入 CSS 变量（含 danger 映射）", () => {
    applyThemeToDocument({
      themeColor: "#abcabc",
      lightColor: "#111111",
      aiderLightColor: "#222222",
    });
    const style = document.documentElement.style;
    expect(style.getPropertyValue("--theme-color")).toBe("#abcabc");
    expect(style.getPropertyValue("--el-color-primary")).toBe("#abcabc");
    expect(style.getPropertyValue("--el-color-danger")).toBe("#abcabc");
  });
});

describe("fetchAndApplyTheme", () => {
  beforeEach(() => {
    localStorage.clear();
    vi.useFakeTimers();
    vi.setSystemTime(new Date("2026-11-30T12:00:00"));
  });
  afterEach(() => {
    vi.useRealTimers();
    localStorage.clear();
  });

  it("成功解析 settingValue 并缓存；并发共用一次请求", async () => {
    let calls = 0;
    const requestFn = async () => {
      calls += 1;
      return {
        success: true,
        result: {
          settingValue: JSON.stringify({ themeColor: "#00aa00" }),
        },
      };
    };
    const [a, b] = await Promise.all([
      fetchAndApplyTheme(requestFn),
      fetchAndApplyTheme(requestFn),
    ]);
    expect(calls).toBe(1);
    expect(a.themeColor).toBe("#00aa00");
    expect(b.themeColor).toBe("#00aa00");
    expect(loadCachedTheme()?.themeColor).toBe("#00aa00");
  });

  it("失败回退默认主题", async () => {
    const warn = vi.spyOn(console, "warn").mockImplementation(() => {});
    const theme = await fetchAndApplyTheme(async () => {
      throw new Error("network");
    });
    expect(theme).toEqual(getDefaultTheme());
    warn.mockRestore();
  });
});
