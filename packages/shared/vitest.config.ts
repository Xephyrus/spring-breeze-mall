import { defineConfig } from "vitest/config";
import vue from "@vitejs/plugin-vue";

/** shared 包单测：utils + 跨端 Vue 组件（`test/*.spec.ts`，kebab-case）。 */
export default defineConfig({
  plugins: [vue()],
  test: {
    environment: "jsdom",
    include: ["test/**/*.spec.ts"],
    restoreMocks: true,
  },
});
