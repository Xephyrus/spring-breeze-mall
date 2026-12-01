/**
 * 全局属性的类型声明。
 *
 * 运行期在 `main.ts` 里注册（app.config.globalProperties）；这里补类型，
 * 模板与 `getCurrentInstance().proxy` 访问时才不会报「属性不存在」。
 *
 * 注意：请求方法 / store 方法 / md5 / 主题色都已改成显式 import，
 * 只剩 `$sanitizeHtml`、`$filters`、`linkTo`、`wapLinkTo` 四个全局属性
 * （见 `scripts/check-global-properties.mjs` 白名单）。
 */
declare module "vue" {
  interface ComponentCustomProperties {
    /** packages/shared 的 sanitizeHtml：富文本白名单清洗 */
    $sanitizeHtml: typeof import("@spring-breeze/shared").sanitizeHtml;
    /** `@/utils/filters` 的全量导出（unitPrice / unixToDate / formatter 等） */
    $filters: typeof import("@/utils/filters");
    /** 打开 PC 商品详情（新标签） */
    linkTo: (goodsId: string | number, skuId: string | number) => void;
    /** 生成 WAP 商品详情链接 */
    wapLinkTo: (goodsId: string | number, skuId: string | number) => string;
  }
}

export {};
