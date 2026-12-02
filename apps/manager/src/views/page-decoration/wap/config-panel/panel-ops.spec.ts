import { describe, expect, it } from "vitest";
import {
  applySelectedLink,
  applySelectedMoreUrl,
  cleanDecorateLink,
  ensureOptionsList,
  formatDecorateLinkText,
  moveListItem,
  removeListItem,
} from "./panel-ops";

/**
 * 装修面板列表/链接共用操作：边界与清洗行为错了会清空画布或链接文案乱。
 */
describe("ensureOptionsList", () => {
  it("缺 list / 非数组时给空数组；已有 list 原样返回", () => {
    expect(ensureOptionsList(null)).toEqual([]);
    expect(ensureOptionsList({ list: null })).toEqual([]);
    const list = [{ a: 1 }];
    expect(ensureOptionsList({ list })).toBe(list);
  });
});

describe("moveListItem / removeListItem", () => {
  it("上下移交换；越界不动", () => {
    const list = ["a", "b", "c"];
    expect(moveListItem(list, 0, -1)).toBe(false);
    expect(list).toEqual(["a", "b", "c"]);

    expect(moveListItem(list, 0, 1)).toBe(true);
    expect(list).toEqual(["b", "a", "c"]);

    expect(moveListItem(list, 2, 1)).toBe(false);
  });

  it("删除指定下标；越界返回 false", () => {
    const list = ["a", "b", "c"];
    expect(removeListItem(list, 1)).toBe(true);
    expect(list).toEqual(["a", "c"]);
    expect(removeListItem(list, 9)).toBe(false);
  });
});

describe("formatDecorateLinkText / applySelectedLink", () => {
  const ways = [
    { name: "goods", title: "商品" },
    { name: "shops", title: "店铺" },
  ];

  it("按 ___type 取标题，拼名称；未知类型回退「发现」或自定义", () => {
    expect(formatDecorateLinkText({ ___type: "goods", goodsName: "耳机" }, ways)).toBe(
      "商品 - 耳机",
    );
    expect(formatDecorateLinkText({ ___type: "shops", title: "旗舰店" }, ways)).toBe(
      "店铺 - 旗舰店",
    );
    expect(formatDecorateLinkText({ ___type: "other" }, ways)).toBe("发现");
    expect(formatDecorateLinkText(null, ways)).toBe("发现");
    expect(formatDecorateLinkText({ ___type: "other" }, ways, "链接")).toBe("链接");
  });

  it("cleanDecorateLink 去掉 selected/intro/mobileIntro", () => {
    expect(
      cleanDecorateLink({
        ___type: "goods",
        selected: true,
        intro: "x",
        mobileIntro: "y",
        goodsName: "耳机",
      }),
    ).toEqual({ ___type: "goods", goodsName: "耳机" });
  });

  it("回写 url / moreUrl；无目标返回 null", () => {
    const item: { url?: Record<string, unknown> } = {};
    const cleaned = applySelectedLink(item, {
      ___type: "goods",
      url: "/g/1",
      selected: true,
      intro: "x",
      mobileIntro: "y",
      goodsName: "耳机",
    });
    expect(cleaned).toEqual({
      ___type: "goods",
      url: "/g/1",
      goodsName: "耳机",
    });
    expect(item.url).toBe(cleaned);
    expect(applySelectedLink(null, { url: "a" })).toBeNull();

    const more: { moreUrl?: Record<string, unknown> } = {};
    const moreCleaned = applySelectedMoreUrl(more, {
      ___type: "shops",
      title: "旗舰店",
      selected: 1,
    });
    expect(more.moreUrl).toEqual({ ___type: "shops", title: "旗舰店" });
    expect(moreCleaned).toBe(more.moreUrl);
    expect(applySelectedMoreUrl(null, { url: "a" })).toBeNull();
  });
});
