import { describe, expect, it } from "vitest";
import type { PcComponent, PcRow } from "../types";
import {
  canMergeRows,
  canMergeWithPrev,
  mergeRowWithPrev,
  normalizeRows,
  suggestWidthRatio,
  sumWidthRatio,
} from "./row-ops";

/**
 * PC 装修行操作：行高规范化、同行宽度、合并到上一行、剩余宽度建议。
 */
function comp(id: string, type: string, widthRatio?: string): PcComponent {
  return {
    id,
    type,
    options: {},
    componentStyle: widthRatio ? { widthRatio } : {},
  };
}

function row(id: string, components: PcComponent[], height?: string | number): PcRow {
  return {
    id,
    components,
    rowStyle: height === undefined ? {} : { height },
  };
}

describe("sumWidthRatio / suggestWidthRatio", () => {
  it("缺 widthRatio 按 100 计", () => {
    expect(sumWidthRatio([comp("a", "topBar"), comp("b", "carousel", "50%")])).toBe(150);
    expect(sumWidthRatio([])).toBe(0);
  });

  it("显式 0 保留为 0，非法回落 100", () => {
    expect(sumWidthRatio([comp("a", "x", "0%"), comp("b", "y", "50%")])).toBe(50);
    expect(sumWidthRatio([comp("a", "x", "nope")])).toBe(100);
  });

  it("按剩余宽度分段建议 ratio", () => {
    expect(suggestWidthRatio(50)).toBe("50%");
    expect(suggestWidthRatio(33)).toBe("33.33%");
    expect(suggestWidthRatio(16.67)).toBe("16.67%");
    expect(suggestWidthRatio(66)).toBe("66.67%");
    expect(suggestWidthRatio(40)).toBeNull();
  });
});

describe("normalizeRows", () => {
  it("非数组返回空", () => {
    expect(normalizeRows(null)).toEqual([]);
    expect(normalizeRows(undefined)).toEqual([]);
  });

  it("height 为 40 时清空", () => {
    const list = [row("r1", [comp("c1", "topBar")], 40)];
    const out = normalizeRows(list);
    expect(out[0].rowStyle?.height).toBe("");
  });

  it("自适应组件碰上 legacy 固定高度时清空", () => {
    const list = [row("r1", [comp("c1", "goodsList")], 560)];
    normalizeRows(list);
    expect(list[0].rowStyle?.height).toBe("");
  });

  it("非自适应组件保留非 40 的高度", () => {
    const list = [row("r1", [comp("c1", "topBar")], 120)];
    normalizeRows(list);
    expect(list[0].rowStyle?.height).toBe(120);
  });
});

describe("canMerge / mergeRowWithPrev", () => {
  it("宽度合计 ≤ 101 可合并", () => {
    const prev = row("p", [comp("a", "channelGrid", "50%")]);
    const cur = row("c", [comp("b", "channelGrid", "50%")]);
    expect(canMergeRows(prev, cur)).toBe(true);
    expect(canMergeRows(prev, row("c", [comp("b", "x", "60%")]))).toBe(false);
  });

  it("下标 0 或越界不可合并", () => {
    const list = [row("p", [comp("a", "x", "50%")]), row("c", [comp("b", "x", "50%")])];
    expect(canMergeWithPrev(list, 0)).toBe(false);
    expect(canMergeWithPrev(list, 1)).toBe(true);
  });

  it("合并后组件并入上一行并删当前行", () => {
    const list = [
      row("p", [comp("a", "x", "50%")]),
      row("c", [comp("b", "y", "50%")]),
      row("d", [comp("e", "z")]),
    ];
    const merged = mergeRowWithPrev(list, 1)!;
    expect(merged.selectedRowId).toBe("p");
    expect(merged.list).toHaveLength(2);
    expect(merged.list[0].components.map((c) => c.id)).toEqual(["a", "b"]);
    expect(merged.list[1].id).toBe("d");
    // 原列表不被直接 splice 掉（返回新数组）
    expect(list).toHaveLength(3);
  });

  it("不可合并时返回 null", () => {
    const list = [row("p", [comp("a", "x")]), row("c", [comp("b", "y")])];
    expect(mergeRowWithPrev(list, 1)).toBeNull();
  });
});
