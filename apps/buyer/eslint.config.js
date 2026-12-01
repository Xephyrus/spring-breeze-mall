import globals from "globals";
import js from "@eslint/js";
import pluginVue from "eslint-plugin-vue";
import tseslint from "typescript-eslint";

/**
 * ESLint 9 扁平配置（与 manager/seller 同构）。
 *
 * 两个关键点：
 * 1. `tseslint.configs.recommended` 的第一项不带 files，会把 parser 设成 TS 解析器并作用到所有文件，
 *    从而覆盖 Vue 解析器。所以顺序必须是「先 TS 配置，后 Vue 配置」，
 *    再给 .vue 显式指定 `parserOptions.parser = tseslint.parser`。
 * 2. `.eslintignore` 在 ESLint 9 已废弃，忽略项统一写在下面的 ignores 里。
 */
export default tseslint.config(
  {
    ignores: [
      "dist/**",
      "node_modules/**",
      "build/**",
      "config/**",
      "public/**",
      // 一次性迁移脚本，不纳入业务 lint
      "scripts/**",
      "src/scripts/**",
      // 遗留 MD5 实现，保持原样
      "src/plugins/md5.ts",
      // 类型声明文件交给 vue-tsc
      "src/**/*.d.ts",
    ],
  },
  js.configs.recommended,
  ...tseslint.configs.recommended,
  ...pluginVue.configs["flat/essential"],
  // monorepo 下 VS Code 会同时看到多个 eslint.config；显式锚定本包根目录
  {
    languageOptions: {
      parserOptions: {
        tsconfigRootDir: import.meta.dirname,
      },
    },
  },
  {
    files: ["**/*.vue"],
    languageOptions: {
      parserOptions: {
        parser: tseslint.parser,
        extraFileExtensions: [".vue"],
      },
      globals: {
        ...globals.browser,
      },
    },
  },
  {
    files: ["src/**/*.{js,ts,vue}"],
    languageOptions: {
      ecmaVersion: "latest",
      sourceType: "module",
      globals: {
        ...globals.browser,
      },
    },
    rules: {
      // 迁移期允许 any（表格行、接口响应、第三方 SDK）；B6 再视情况收紧
      "@typescript-eslint/no-explicit-any": "off",
      // lang=ts 推进中存量未使用变量较多，B6 收紧前先不阻断
      "@typescript-eslint/no-unused-vars": "off",
      "no-unused-vars": "off",
      "no-console": ["warn", { allow: ["warn", "error"] }],
      "no-empty": ["error", { allowEmptyCatch: false }],
      "no-undef": "off",
      "vue/no-parsing-error": ["error", { "x-invalid-end-tag": false }],
      // 页面组件通过路由按文件路径引用，组件名不参与解析
      "vue/multi-word-component-names": "off",
      // 存量代码大量使用与 HTML 保留名同名的组件
      "vue/no-reserved-component-names": "off",
      // 迁移期降为关闭，避免存量页面阻断门禁；逐批改造时再打开
      "vue/no-mutating-props": "off",
      "vue/no-side-effects-in-computed-properties": "off",
      // 全端已完成 Options API → <script setup> 迁移，防止新代码回退
      "vue/component-api-style": ["warn", ["script-setup"]],
      "@typescript-eslint/ban-ts-comment": [
        "warn",
        {
          "ts-ignore": "allow-with-description",
          "ts-nocheck": "allow-with-description",
          "ts-expect-error": "allow-with-description",
          minimumDescriptionLength: 10,
        },
      ],
      "@typescript-eslint/no-unused-expressions": "off",
      "no-useless-assignment": "off",
      "no-constant-binary-expression": "off",
      "no-redeclare": "off",
      "no-useless-escape": "off",
    },
  },
  {
    files: ["src/**/*.spec.ts", "src/**/*.test.ts"],
    rules: {
      "@typescript-eslint/no-explicit-any": "off",
    },
  },
);
