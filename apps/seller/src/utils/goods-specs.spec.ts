import { describe, expect, it } from "vitest";
import { formatGoodsSpecs } from "./goods-specs";

/**
 * 规格快照展示：JSON / 纯文本兼容；过滤 images 与空值，错了订单行会显示默认规格或空白。
 */
describe("formatGoodsSpecs", () => {
  it("空 / null / 数组 → 占位符", () => {
    expect(formatGoodsSpecs(null)).toBe("-");
    expect(formatGoodsSpecs(undefined)).toBe("-");
    expect(formatGoodsSpecs("")).toBe("-");
    expect(formatGoodsSpecs("   ")).toBe("-");
    expect(formatGoodsSpecs([])).toBe("-");
  });

  it("历史纯文本原样返回；非法 JSON 当纯文本", () => {
    expect(formatGoodsSpecs("红色，XL")).toBe("红色，XL");
  });

  it("对象拼「键：值」，过滤 images / 空值 / 非标量", () => {
    expect(
      formatGoodsSpecs({
        颜色: "红",
        尺码: "L",
        images: ["a.png"],
        备注: "",
        nested: { a: 1 },
      }),
    ).toBe("颜色：红，尺码：L");
  });

  it("JSON 字符串先解析再格式化", () => {
    expect(formatGoodsSpecs('{"颜色":"蓝","尺码":"M"}')).toBe("颜色：蓝，尺码：M");
  });

  it("标量非对象直接 String", () => {
    expect(formatGoodsSpecs(12)).toBe("12");
    expect(formatGoodsSpecs(true)).toBe("true");
  });
});
