/**
 * 「选择链接」弹窗的分类 → 组件映射。
 *
 * key 与 `../wap.ts` 里的 `name` 对应；用 `markRaw` 避免组件被响应式包装。
 */
import { markRaw, type Component } from "vue";
import category from "./category.vue";
import pages from "./pages.vue";
import goods from "../goods-dialog.vue";
import other from "./other.vue";

const linkTemplateMap: Record<string, Component> = {
  category: markRaw(category),
  goods: markRaw(goods),
  other: markRaw(other),
  pages: markRaw(pages),
};

export default linkTemplateMap;
