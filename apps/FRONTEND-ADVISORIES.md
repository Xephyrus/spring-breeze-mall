# 前端依赖 CVE 扫描与处置

> 更新时间：2026-11-30
> 范围：整个 pnpm workspace（manager / seller / im / buyer / uniapp + packages/shared）
> 结果：**47 条公告 → 0 条**

## 一、怎么扫

pnpm 默认源是 `registry.npmmirror.com`，它**没有实现 audit 端点**，直接跑会报：

```
ERR_PNPM_AUDIT_ENDPOINT_NOT_EXISTS  The audit endpoint ... doesn't exist
```

所以要显式指到官方源（只影响这一次查询，不改安装源）：

```bash
pnpm audit --json --registry=https://registry.npmjs.org
# 只看高危以上：
pnpm audit --registry=https://registry.npmjs.org --audit-level high
```

根 `package.json` 里也放了快捷命令：`pnpm audit:frontend`。

## 二、扫描结果（初次）

| 严重度 | 数量 | 涉及包 |
|---|---:|---|
| critical | 0 | — |
| high | 19 | axios(31 公告)、postcss(6)、decode-uri-component(2)、@intlify/core-base(2)、vue-i18n(2)、braces(1)、@intlify/shared(1) |
| moderate | 25 | micromatch(1)、minimatch(1) |
| low | 3 | 同上若干包的叠加 |

> 注：公告数与包数不是一回事——47 条公告集中在 9 个包上，其中 axios 一个包就占 31 条。

## 三、处置（逐项）

### 1. axios 1.2.3 → 1.21.1（消掉 31 条）

- **来源**：`dplayer` 把 axios **精确锁定**在 `"axios": "1.2.3"`，所以它绕过了 catalog 里的 `axios ^1.21.1`。
- **处置**：`pnpm-workspace.yaml` 增加 `overrides: { axios: ^1.21.1 }`，强制整棵树用 catalog 版本。
- **验证**：manager / seller / buyer 的播放器页面构建通过；`axios@1.2.3` 从 lockfile 消失。

### 2. vue-i18n 9.14.5 → 11.4.24（消掉 3 条）

- **公告**：`escapeParameter` 未转义具名参数 / 未防 `srcdoc` XSS（修复于 11.4.14）。
- **处置**：`apps/manager` 的 `vue-i18n` 升到 `^11.4.24`（只 manager 用，涉及 `src/locale/index.ts` 与 `tags-page-opened.vue` 的 `useI18n`）。
- **兼容性**：配置用的 `legacy: false` + `globalInjection: true` 在 v11 下行为一致；typecheck / 构建 / lint 全部通过。

### 3. 替换 `vite-plugin-svg-icons`（消掉 10 条：postcss 6 + decode-uri-component 2 + braces 1 + micromatch 1）

- **根因**：`vite-plugin-svg-icons@2.0.1`（最新）依赖 `svg-baker@1.7.0`（2020 年后停更），
  svg-baker 又拖进 `postcss@5.2.18` / `braces@2.3.2` / `micromatch@3.1.0` / `decode-uri-component@0.2.2`。
  这四个包都没有「既能修 CVE、又不破坏 svg-baker」的版本。
- **处置**：写了一个 60 行的雪碧图插件 `apps/im/vite-plugins/svg-sprite.ts` 取代它：
  - 扫描 `src/icons/svg`，按文件名生成 `<symbol id="icon-xxx" viewBox="…">`；
  - 通过 `transformIndexHtml` 注入 index.html（**dev 与 build 都生效**）；
  - 顺手去掉 svg 里的 `<script>` 与 `on*` 属性。
- **验证**：
  - `dist/index.html` 与 dev server 的 HTML 里都能看到 6 个 symbol：
    `mention-down / not-data / not-fount / note-book / note / zhuangfa`；
  - `main.ts` 移除了 `import "virtual:svg-icons-register"`（不再需要）；
  - im 的 typecheck / lint / build 全绿。
- **维护提示**：以后加图标只放 `.svg` 到 `src/icons/svg` 即可，符号名仍是 `icon-[文件名]`；
  若要支持多色图标或 nested viewBox，需要扩展这个插件。

### 4. minimatch 9.0.9 → 11.0.9（消掉 1 条）

- **公告**：globparts amplification 导致的 DoS（修复于 11.0.1）。
- **来源**：eslint / vue-tsc 的工具链（**仅开发期，不进产物**）。
- **处置**：overrides 里 `minimatch: ^11.0.1`（原来是 `^9.0.5`）。
- **验证**：四端 lint / typecheck / build 全部通过——eslint 9 与 vue-tsc 对 minimatch 11 没有不兼容表现。

## 四、最终状态

```bash
pnpm audit --json --registry=https://registry.npmjs.org
# {"info":0,"low":0,"moderate":0,"high":0,"critical":0}
```

| 指标 | 处置前 | 处置后 |
|---|---:|---:|
| 公告 | 47 | **0** |
| 受影响包 | 9 | **0** |
| high | 19 | **0** |

## 五、后续注意

1. **dplayer 的 axios 锁定**：我们用 override 强行覆盖。如果以后升级 dplayer，先看它是否还锁旧版；
   锁定被上游去掉后，这条 override 可以删。
2. **vue-i18n 11**：只用了 `createI18n` + `useI18n` + `$t`，属于最基础的用法，
   如果后续要上 `escapeParameter` 之类的 API，按 v11 文档来（v9 的某些选项已移除）。
3. **自研雪碧图插件**：替换第三方插件是为了切断停更依赖，代价是这块归我们自己维护；
   `apps/im/vite-plugins/svg-sprite.ts` 里有注释说明行为与限制。
4. **审计要指官方源**：npmmirror 没有 audit 端点，CI 里如果要接，需要显式 `--registry`；
   目前没把它放进 CI（避免网络抖动导致误报失败），按需手动跑。
5. **uniapp**：依赖较特殊（HBuilderX 构建），本次扫描未发现公告；`uview-plus` 的补丁仍由
   `scripts/apply-uview-patch.js` 维护。
