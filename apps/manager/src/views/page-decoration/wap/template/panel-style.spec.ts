import { describe, expect, it } from "vitest";
import { hasPanelStyle } from "./panel-style";

/**
 * 面板级样式哨兵：决定渲染端走「面板样式」还是「条目旧样式」。
 *
 * 历史坑：只看 paddingTop 时，面板只改圆角/颜色整块新样式不生效。
 * 所以任一 PANEL_STYLE_KEYS 存在即视为已设置。
 */
describe("hasPanelStyle", () => {
  it("任一面板样式字段存在即为 true（含仅 borderRadius）", () => {
    expect(hasPanelStyle({ borderRadius: 8 })).toBe(true);
    expect(hasPanelStyle({ paddingTop: 0 })).toBe(true);
    expect(hasPanelStyle({ titleColor: "#333" })).toBe(true);
    expect(hasPanelStyle({ menuCols: 4 })).toBe(true);
  });

  it("空对象 / 非对象 / null 返回 false", () => {
    expect(hasPanelStyle({})).toBe(false);
    expect(hasPanelStyle(null)).toBe(false);
    expect(hasPanelStyle(undefined)).toBe(false);
    expect(hasPanelStyle("x")).toBe(false);
    expect(hasPanelStyle(1)).toBe(false);
  });

  it("无关字段不算面板样式", () => {
    expect(hasPanelStyle({ list: [], type: "menu", foo: 1 })).toBe(false);
  });
});
