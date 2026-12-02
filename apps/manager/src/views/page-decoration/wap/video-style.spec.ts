import { describe, expect, it } from "vitest";
import {
  ensureVideoItem,
  getAspectPadding,
  getVideoBoxStyle,
  getVideoGradient,
  getVideoWrapperStyle,
  type VideoItem,
} from "./video-style";

/**
 * 视频楼层样式：面板与预览共用，ensureVideoItem 会就地补默认值。
 * 历史坑集中在「圆角/渐变/宽高比」缺字段时静默失效。
 */
describe("ensureVideoItem", () => {
  it("缺 aspectRatio 与 style 时写入默认值", () => {
    const item: VideoItem = {};
    ensureVideoItem(item);
    expect(item.aspectRatio).toBe("16:9");
    expect(item.style?.bgType).toBe("color");
    expect(item.style?.bgColorStart).toBe("#F5F5F5");
  });

  it("已有部分 style 字段时只补缺省键，不覆盖已有值", () => {
    const item: VideoItem = {
      aspectRatio: "1:1",
      style: { bgRadius: 12, bgColorStart: "#abc" },
    };
    ensureVideoItem(item);
    expect(item.aspectRatio).toBe("1:1");
    expect(item.style?.bgRadius).toBe(12);
    expect(item.style?.bgColorStart).toBe("#abc");
    expect(item.style?.borderShow).toBe(false);
  });
});

describe("getVideoGradient", () => {
  it("按方向生成渐变，未知方向回退水平", () => {
    const style = { bgColorStart: "#111", bgColorEnd: "#222" };
    expect(getVideoGradient({ ...style, bgGradientDir: "horizontal" })).toBe(
      "linear-gradient(to right, #111, #222)",
    );
    expect(getVideoGradient({ ...style, bgGradientDir: "vertical" })).toBe(
      "linear-gradient(to bottom, #111, #222)",
    );
    expect(getVideoGradient({ ...style, bgGradientDir: "skewLeft" })).toBe(
      "linear-gradient(135deg, #111, #222)",
    );
    expect(getVideoGradient({ ...style, bgGradientDir: "skewRight" })).toBe(
      "linear-gradient(45deg, #111, #222)",
    );
    expect(getVideoGradient({ ...style, bgGradientDir: "nope" })).toBe(
      "linear-gradient(to right, #111, #222)",
    );
  });
});

describe("getVideoWrapperStyle", () => {
  it("输出 margin/padding/底部背景色", () => {
    const item: VideoItem = {
      style: { margin: 8, padding: 4, bottomBgColor: "#eee" },
    };
    expect(getVideoWrapperStyle(item)).toEqual({
      margin: "8px",
      padding: "4px",
      background: "#eee",
      boxSizing: "border-box",
    });
  });
});

describe("getVideoBoxStyle", () => {
  it("颜色背景走渐变，打开边框与阴影", () => {
    const item: VideoItem = {
      style: {
        bgType: "color",
        bgColorStart: "#aaa",
        bgColorEnd: "#bbb",
        bgGradientDir: "vertical",
        bgRadius: 10,
        borderShow: true,
        borderWidth: 2,
        borderStyle: "dashed",
        borderColor: "#000",
        shadowShow: true,
        shadowX: 1,
        shadowY: 2,
        shadowBlur: 3,
        shadowSpread: 4,
        shadowColor: "rgba(0,0,0,0.2)",
      },
    };
    const box = getVideoBoxStyle(item);
    expect(box.borderRadius).toBe("10px");
    expect(box.background).toBe("linear-gradient(to bottom, #aaa, #bbb)");
    expect(box.border).toBe("2px dashed #000");
    expect(box.boxShadow).toBe("1px 2px 3px 4px rgba(0,0,0,0.2)");
  });

  it("图片背景优先于渐变", () => {
    const item: VideoItem = {
      style: {
        bgType: "image",
        bgImage: "https://example.com/a.png",
        bgColorStart: "#111",
        bgColorEnd: "#222",
      },
    };
    const box = getVideoBoxStyle(item);
    expect(box.backgroundImage).toBe("url(https://example.com/a.png)");
    expect(box.backgroundSize).toBe("cover");
    expect(box.background).toBeUndefined();
  });
});

describe("getAspectPadding", () => {
  it("已知比例返回对应 padding-top 百分比，未知回退 16:9", () => {
    expect(getAspectPadding("16:9")).toBe(56.25);
    expect(getAspectPadding("4:3")).toBe(75);
    expect(getAspectPadding("1:1")).toBe(100);
    expect(getAspectPadding("9:16")).toBe(56.25);
    expect(getAspectPadding()).toBe(56.25);
  });
});
