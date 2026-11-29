import type { App } from "vue";
import SvgIcon from "@/components/svg-icon/index.vue";

/**
 * 注册全局 svg-icon 组件。
 *
 * 图标本身由 `vite-plugins/svg-sprite.ts` 在构建时扫描 `src/icons/svg` 打成雪碧图，
 * 运行时由插件把 <symbol> 注入 index.html（无需再 import virtual 模块），
 * symbolId 仍是 `icon-[name]`。
 */
export function registerIcons(app: App): void {
  app.component("svg-icon", SvgIcon);
}
