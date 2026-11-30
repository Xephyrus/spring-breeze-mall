import { describe, expect, it } from "vitest";
import { cubeGapStyle, cubeImgStyle, cubeWrapperStyle } from "./cube-style";

/**
 * 图片魔方预览样式：画布按 375px≈750rpx，数值一律 /2 转 px。
 * 老数据缺哨兵字段时返回空对象，保持原 CSS 不动。
 */
describe("cubeWrapperStyle", () => {
  it("缺 paddingTop 返回空对象（老数据保底）", () => {
    expect(cubeWrapperStyle()).toEqual({});
    expect(cubeWrapperStyle(null)).toEqual({});
    expect(cubeWrapperStyle({ bgColor1: "#fff" })).toEqual({});
  });

  it("有 paddingTop 时按 /2 换算 padding / 半径 / 间距", () => {
    const style = cubeWrapperStyle({
      paddingTop: 20,
      paddingX: 10,
      paddingBottom: 16,
      borderRadius: 8,
      pageGap: 12,
      bgColor1: "#ff0000",
      bgColor2: "#ff0000",
    });
    expect(style).toEqual({
      padding: "10px 5px 8px",
      background: "#ff0000",
      borderRadius: "4px",
      marginBottom: "6px",
      overflow: "hidden",
    });
  });

  it("双色不同时用线性渐变；圆角为 0 时 overflow 为 visible", () => {
    const style = cubeWrapperStyle({
      paddingTop: 0,
      paddingX: 0,
      paddingBottom: 0,
      borderRadius: 0,
      pageGap: 0,
      bgColor1: "#111",
      bgColor2: "#222",
    });
    expect(style.background).toBe("linear-gradient(180deg, #111, #222)");
    expect(style.overflow).toBe("visible");
  });
});

describe("cubeImgStyle", () => {
  it("缺 imgRadius 返回空对象", () => {
    expect(cubeImgStyle()).toEqual({});
    expect(cubeImgStyle({ paddingTop: 10 })).toEqual({});
  });

  it("有 imgRadius 时换算并强制 overflow hidden", () => {
    expect(cubeImgStyle({ imgRadius: 16 })).toEqual({
      borderRadius: "8px",
      overflow: "hidden",
    });
  });
});

describe("cubeGapStyle", () => {
  it("缺 contentGap 返回空对象", () => {
    expect(cubeGapStyle()).toEqual({});
  });

  it("有 contentGap 时换算 gap", () => {
    expect(cubeGapStyle({ contentGap: 20 })).toEqual({ gap: "10px" });
  });
});
