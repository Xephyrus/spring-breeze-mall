import { describe, expect, it } from "vitest";
import { InfoFilled, ShoppingCart } from "@element-plus/icons-vue";
import { resolveIcon } from "./icon-map";

/**
 * 旧 iView type → EP 图标；未知 type 必须落到 InfoFilled，否则空图标空白。
 */
describe("resolveIcon", () => {
  it("已知 type 映射到对应图标", () => {
    expect(resolveIcon("ios-cart-outline")).toBe(ShoppingCart);
  });

  it("未知 type 回退 InfoFilled", () => {
    expect(resolveIcon("not-a-real-icon")).toBe(InfoFilled);
    expect(resolveIcon("")).toBe(InfoFilled);
  });
});
