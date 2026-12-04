/**
 * uniapp 侧的 HTML 清洗入口。
 *
 * 为什么单独包一层：小程序 / App 端没有 `window`，`$sanitizeHtml`（DOMPurify）用不了，
 * 但 `v-html` 在 H5 与 App(webview) 上依然会执行 HTML。这里导出不依赖 DOM 的白名单实现，
 * 让所有 `v-html` 都走同一个入口，方便 `scripts/check-v-html-sanitize.mjs` 统一检查。
 *
 * 注意：服务端已经清洗过一轮，这里定位是**客户端兜底**（防接口被绕过、历史脏数据）。
 */
export { sanitizeHtmlStrict as sanitizeHtml } from "@spring-breeze/shared/sanitize";
