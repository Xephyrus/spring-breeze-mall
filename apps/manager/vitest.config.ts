import { defineConfig } from "vitest/config";
import vue from "@vitejs/plugin-vue";
import path from "node:path";
import { fileURLToPath } from "node:url";

const rootDir = path.dirname(fileURLToPath(import.meta.url));

/**
 * 单元测试配置（与 vite.config.ts 分开）。
 *
 * 分开的原因：vite.config 里挂着压缩、按需组件、雪碧图等构建插件，
 * 单测不需要它们，而且它们会拖慢（甚至干扰）测试启动。
 * 这里只保留 `@` 别名、vue SFC 插件与 jsdom 环境。
 */
export default defineConfig({
  plugins: [vue()],
  // axios.ts 用到构建期注入的全局 BASE（vite.config 里由插件/define 提供），单测里给一份最小实现
  define: {
    BASE: JSON.stringify({
      API_DEV: { manager: "http://127.0.0.1:8887", buyer: "http://127.0.0.1:8888" },
      API_PROD: { manager: "/manager", buyer: "/buyer" },
      PREFIX: "/manager",
    }),
  },
  resolve: {
    alias: {
      "@": path.resolve(rootDir, "src"),
    },
  },
  test: {
    environment: "jsdom",
    include: ["src/**/*.spec.ts"],
    reporters: ["default"],
    restoreMocks: true,
  },
});
