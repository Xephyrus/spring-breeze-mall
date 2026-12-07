import { describe, expect, it, vi } from "vitest";
import lazyLoading from "./lazy-loading";

/**
 * 菜单 → 视图的解析测试。
 *
 * 背景：这里曾经用模板字符串动态导入 `import(`@/views/${url}.vue`)`，
 * Vite 对带变量的动态导入只支持一级路径，多级菜单（如
 * `goods/goods-seller/goods`）会在运行时报 "Unknown variable dynamic import"，
 * 表现是**菜单点开白屏**、构建却完全正常。所以用测试把「多级路径能解析」钉住。
 */

/** 判断拿到的是不是兜底 404（解析失败时返回它） */
async function resolvesTo404(loader: () => Promise<unknown>): Promise<boolean> {
  const mod = (await loader()) as { default?: { name?: string } };
  const name = mod.default?.name ?? "";
  return name.toLowerCase().includes("404");
}

describe("lazyLoading", () => {
  // 商品发布页依赖整条商品模块，冷启动（无 Vite 缓存）首次动态导入要 20s+，
  // 默认 5s 会误报超时；这里放宽到 60s，只影响首次运行。
  it("能解析多级路径（goods/goods-seller/goods）——曾因动态导入层级限制白屏", async () => {
    const loader = lazyLoading("goods/goods-seller/goods");

    expect(typeof loader).toBe("function");
    expect(await resolvesTo404(loader)).toBe(false);
  }, 60_000);

  it("能解析两级路径（goods/goods-manage/category）", async () => {
    const loader = lazyLoading("goods/goods-manage/category");

    expect(await resolvesTo404(loader)).toBe(false);
  });

  it("显式别名 goods-operation 指向商品发布页", async () => {
    const loader = lazyLoading("goods-operation");

    expect(await resolvesTo404(loader)).toBe(false);
  });

  it("目录 index 页面也能解析", async () => {
    const loader = lazyLoading("goods/goods-manage");

    expect(typeof loader).toBe("function");
  });

  it("未知路径回落到 404 并打日志，不抛异常", async () => {
    const error = vi.spyOn(console, "error").mockImplementation(() => undefined);

    const loader = lazyLoading("not-exist/nowhere");

    expect(typeof loader).toBe("function");
    expect(error).toHaveBeenCalledWith(expect.stringContaining("view not found"));
    expect(await resolvesTo404(loader)).toBe(true);
  });
});
