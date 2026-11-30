import { describe, expect, it } from "vitest";
import {
  findPcComponent,
  findWapComponent,
  getPcOptions,
  getWapOptions,
  isPcComponentType,
  isWapComponentType,
  parsePageData,
  type PcPageData,
  type WapPageData,
} from "./types";

/**
 * 装修器 page_data 结构层工具函数。
 *
 * 这些函数是 PC/H5 装修页共用的入口：解析脏数据、按 key/id 查找、类型收窄。
 * 解析失败必须回退空结构，否则整页装修会崩。
 */
describe("isWapComponentType / isPcComponentType", () => {
  it("已登记类型返回 true", () => {
    expect(isWapComponentType("search")).toBe(true);
    expect(isWapComponentType("homeComb")).toBe(true);
    expect(isPcComponentType("topBar")).toBe(true);
    expect(isPcComponentType("carousel")).toBe(true);
  });

  it("未知类型与 undefined 返回 false", () => {
    expect(isWapComponentType("unknown")).toBe(false);
    expect(isWapComponentType(undefined)).toBe(false);
    expect(isWapComponentType("")).toBe(false);
    expect(isPcComponentType("goodsList")).toBe(false);
    expect(isPcComponentType(undefined)).toBe(false);
  });
});

describe("getWapOptions / getPcOptions", () => {
  it("类型匹配时返回 options", () => {
    const wapOpts = { placeWords: "搜商品" };
    expect(getWapOptions({ type: "search", options: wapOpts }, "search")).toBe(wapOpts);

    const pcOpts = { welcomeText: "你好" };
    expect(getPcOptions({ type: "topBar", options: pcOpts }, "topBar")).toBe(pcOpts);
  });

  it("类型不符、缺 options、空组件返回 null", () => {
    expect(getWapOptions({ type: "menu", options: { list: [] } }, "search")).toBeNull();
    expect(getWapOptions({ type: "search" }, "search")).toBeNull();
    expect(getWapOptions(null, "search")).toBeNull();
    expect(getPcOptions({ type: "video", options: {} }, "topBar")).toBeNull();
    expect(getPcOptions(undefined, "topBar")).toBeNull();
  });
});

describe("findWapComponent", () => {
  it("按 key 查找组件", () => {
    const pageData: WapPageData = {
      list: [
        { type: "search", key: "a", options: {} },
        { type: "menu", key: "b", options: {} },
      ],
    };
    expect(findWapComponent(pageData, "b")?.type).toBe("menu");
  });

  it("空 pageData 或找不到时安全返回 undefined", () => {
    expect(findWapComponent(null, "a")).toBeUndefined();
    expect(findWapComponent(undefined, "a")).toBeUndefined();
    expect(findWapComponent({ list: [] }, "missing")).toBeUndefined();
  });
});

describe("findPcComponent", () => {
  it("穿透 row.components 按 id 查找，返回 component/row/index", () => {
    const row = {
      id: "row_1",
      rowStyle: {},
      components: [
        { id: "cmp_a", type: "topBar", options: {} },
        { id: "cmp_b", type: "carousel", options: {} },
      ],
    };
    const pageData: PcPageData = { version: 2, list: [row] };
    const hit = findPcComponent(pageData, "cmp_b");
    expect(hit).toEqual({ component: row.components[1], row, index: 1 });
  });

  it("空 pageData 或找不到时返回 undefined", () => {
    expect(findPcComponent(null, "x")).toBeUndefined();
    expect(findPcComponent({ version: 2, list: [] }, "x")).toBeUndefined();
  });
});

describe("parsePageData", () => {
  it("合法 JSON 原样返回", () => {
    const h5 = { list: [{ type: "search", key: "1" }] };
    expect(parsePageData<WapPageData>(JSON.stringify(h5), "H5")).toEqual(h5);

    const pc = { version: 2, list: [{ id: "r1", components: [] }] };
    expect(parsePageData<PcPageData>(JSON.stringify(pc), "PC")).toEqual(pc);
  });

  it("空串 / null / undefined 回退空结构", () => {
    expect(parsePageData(null, "PC")).toEqual({ version: 2, list: [] });
    expect(parsePageData(undefined, "H5")).toEqual({ list: [] });
    expect(parsePageData("", "PC")).toEqual({ version: 2, list: [] });
  });

  it("非法 JSON 或 list 非数组时回退空结构", () => {
    expect(parsePageData("{bad", "H5")).toEqual({ list: [] });
    expect(parsePageData(JSON.stringify({ list: "oops" }), "PC")).toEqual({
      version: 2,
      list: [],
    });
    expect(parsePageData(JSON.stringify({ version: 2 }), "PC")).toEqual({
      version: 2,
      list: [],
    });
  });
});
