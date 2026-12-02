import { describe, expect, it } from "vitest";
import { shouldOpenNewTab } from "./buyer-login";

/**
 * 装修/列表跳转：商品详情外链新开，其它站内当前页。
 */
describe("shouldOpenNewTab", () => {
  it("空串不新开", () => {
    expect(shouldOpenNewTab("")).toBe(false);
  });

  it("外链与协议相对地址新开", () => {
    expect(shouldOpenNewTab("https://example.com/a")).toBe(true);
    expect(shouldOpenNewTab("http://example.com/a")).toBe(true);
    expect(shouldOpenNewTab("//cdn.example/a")).toBe(true);
  });

  it("商品/积分商品详情新开；其它站内路径当前页", () => {
    expect(shouldOpenNewTab("/goods-detail?id=1")).toBe(true);
    expect(shouldOpenNewTab("goodsDetail")).toBe(true);
    expect(shouldOpenNewTab("/point-goods-detail")).toBe(true);
    expect(shouldOpenNewTab("/goods")).toBe(false);
    expect(shouldOpenNewTab("/home")).toBe(false);
  });
});
