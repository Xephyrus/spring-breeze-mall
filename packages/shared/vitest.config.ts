import { defineConfig } from "vitest/config";

/**
 * shared 包的单测配置。
 *
 * 这里放「跨端共用、且值得钉住行为」的东西：regexp（另有 node 脚本跑）、
 * sanitizeHtml（富文本白名单，涉及 XSS 面）。用 jsdom 因为 DOMPurify 需要 DOM。
 */
export default defineConfig({
  test: {
    environment: "jsdom",
    include: ["test/**/*.spec.ts"],
    restoreMocks: true,
  },
});
