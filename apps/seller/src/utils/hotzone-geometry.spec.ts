import { describe, expect, it } from "vitest";
import {
  dealBR,
  dealEdgeValue,
  dealTL,
  decimalPoint,
  getOffset,
  handleEgdeCollisions,
  type Rect,
} from "@/utils/hotzone-geometry";

/**
 * 热区编辑器的几何工具测试。
 *
 * 这些函数决定「拖拽热区时能不能跑到画布外」「两个热区会不会重叠」「最小尺寸是多少」，
 * 出问题表现为热区飞出画布或被压成 0 宽——肉眼不易发现，但保存进数据库后就很难修。
 */
const rect = (left: number, top: number, width: number, height: number): Rect => ({
  left,
  top,
  width,
  height,
});

describe("decimalPoint", () => {
  it("默认保留 4 位小数，并消掉浮点误差", () => {
    expect(decimalPoint(1 / 3)).toBe(0.3333);
    expect(decimalPoint(0.1 + 0.2)).toBe(0.3);
  });

  it("非数字返回 0", () => {
    expect(decimalPoint(Number.NaN)).toBe(0);
    expect(decimalPoint()).toBe(0);
  });
});

describe("getOffset", () => {
  it("取元素宽高", () => {
    expect(getOffset({ clientWidth: 375, clientHeight: 200 })).toEqual({ width: 375, height: 200 });
  });

  it("缺字段补 0", () => {
    expect(getOffset()).toEqual({ width: 0, height: 0 });
    expect(getOffset({ clientWidth: 100 })).toEqual({ width: 100, height: 0 });
  });
});

describe("handleEgdeCollisions", () => {
  it("相交返回 true", () => {
    expect(handleEgdeCollisions(rect(0, 0, 100, 100), rect(50, 50, 100, 100))).toBe(true);
  });

  it("贴边也算碰撞（实现用 > 而非 >=）", () => {
    expect(handleEgdeCollisions(rect(0, 0, 100, 100), rect(100, 0, 100, 100))).toBe(true);
  });

  it("完全分离返回 false", () => {
    expect(handleEgdeCollisions(rect(0, 0, 100, 100), rect(300, 300, 50, 50))).toBe(false);
  });
});

describe("dealEdgeValue", () => {
  const container = { width: 375, height: 200 };

  it("left 为负时顶回 0，并同步修正宽度", () => {
    const item = rect(10, 10, 100, 100);
    const result = dealEdgeValue(
      item,
      { left: -20 },
      container,
      [{ leftPer: 0.5, topPer: 0.5 }],
      0,
    );
    expect(result.left).toBe(0);
    expect(result.width).toBe(110);
  });

  it("右侧超出画布时截断宽度", () => {
    const item = rect(300, 10, 100, 100);
    const result = dealEdgeValue(
      item,
      { width: 200 },
      container,
      [{ leftPer: 0.9, topPer: 0.5 }],
      0,
    );
    expect(result.width).toBe(75);
  });

  it("与其它热区重叠时放弃本次改动", () => {
    const item = rect(0, 0, 100, 100);
    // 另一个热区占满右半边
    const zones = [
      { leftPer: 0.5, topPer: 0, widthPer: 0.5, heightPer: 1 },
      { leftPer: 0, topPer: 0, widthPer: 0.3, heightPer: 0.5 },
    ];
    const result = dealEdgeValue(item, { width: 300 }, container, zones, 1);
    expect(result.width).toBe(100);
  });

  it("只有一个热区时不做碰撞检测", () => {
    const item = rect(0, 0, 100, 100);
    const result = dealEdgeValue(
      item,
      { width: 120 },
      container,
      [{ leftPer: 0.9, topPer: 0.9 }],
      0,
    );
    expect(result.width).toBe(120);
  });
});

describe("拖拽方向的最小尺寸限制", () => {
  const item = rect(50, 50, 100, 100);

  it("左上角拖拽：宽/高分别判定最小尺寸", () => {
    // 宽度被压到 20（< 48）不生效，高度没变仍会写回
    expect(dealTL(item, 80, 0)).toEqual({ height: 100, top: 50 });
    // 反向拖拽是放大，两个方向都生效
    expect(dealTL(item, -10, -10)).toEqual({ width: 110, left: 40, height: 110, top: 40 });
  });

  it("右下角拖拽：放大生效", () => {
    expect(dealBR(item, 20, 30)).toEqual({ width: 120, height: 130 });
  });

  it("右下角拖拽：小于最小尺寸的分量被忽略", () => {
    expect(dealBR(item, -80, 10)).toEqual({ height: 110 });
  });
});
