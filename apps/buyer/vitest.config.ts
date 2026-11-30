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
  resolve: {
    alias: {
      "@": path.resolve(rootDir, "src"),
    },
  },
  // 与 vite.config 对齐：SFC 的 scss 块依赖 variables（$theme_color / mixin）
  css: {
    preprocessorOptions: {
      scss: {
        additionalData: (content: string, filepath: string) => {
          const normalized = filepath.replace(/\\/g, "/");
          if (
            normalized.endsWith("/assets/styles/variables.scss") ||
            normalized.endsWith("/assets/styles/global.scss")
          ) {
            return content;
          }
          return `@import "@/assets/styles/variables.scss";\n${content}`;
        },
      },
    },
  },
  test: {
    environment: "jsdom",
    include: ["src/**/*.spec.ts"],
    reporters: ["default"],
    restoreMocks: true,
  },
});
