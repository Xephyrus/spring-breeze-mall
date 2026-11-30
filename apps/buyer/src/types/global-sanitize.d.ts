/**
 * 全局属性 `$sanitizeHtml` 的类型声明。
 *
 * 运行期在 `main.ts` 里注册（app.config.globalProperties），
 * 这里是类型补齐：以后开启 strictTemplates 时模板里的 `v-html="$sanitizeHtml(x)"` 不会报错。
 */
declare module "vue" {
  interface ComponentCustomProperties {
    /** packages/shared 的 sanitizeHtml：富文本白名单清洗 */
    $sanitizeHtml: typeof import("@spring-breeze/shared").sanitizeHtml;
  }
}

export {};
