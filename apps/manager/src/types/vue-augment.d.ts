/**
 * Vue / Element Plus 的类型补齐（strictTemplates 下必需）。
 *
 * 1) `v-loading` 等全局指令：模板校验走 `GlobalDirectives`，属性访问走 `ComponentCustomProperties`。
 * 2) 运行时会把未声明属性透传到根元素，但类型系统默认拒绝。事件一律用
 *    `(...args: LooseArray) => any`，避免与组件自身的事件签名求交后不可赋值。
 * 3) `data-*` / `aria-*` / `width` 是原生属性。注意要增强 `@vue/runtime-dom`——
 *    `vue` 只做重导出，增强 `vue` 里的 HTMLAttributes 不会作用到 ThHTMLAttributes 等子接口。
 * 4) `liliDialog` 是在 main.ts 里 app.component 注册的全局组件；
 *    `priceColorScheme` 来自 app.config.globalProperties。
 */
import { ElLoading } from "element-plus";
import type { LooseArray, LooseValue } from './loose';

declare module "@vue/runtime-dom" {
  interface HTMLAttributes {
    [key: `data-${string}`]: LooseValue;
    "aria-value"?: string | number;
    width?: string | number;
  }
  interface SVGAttributes {
    [key: `data-${string}`]: LooseValue;
  }
}

declare module "vue" {
  interface ComponentCustomProperties {
    vLoading: typeof ElLoading.directive;
    priceColorScheme?: LooseValue;
    /** main.ts 里注册的全局过滤器集合（filters.ts） */
    $filters: typeof import("@/utils/filters");
    /** main.ts 里注册的富文本清洗函数（packages/shared 的 sanitizeHtml） */
    $sanitizeHtml: typeof import("@spring-breeze/shared").sanitizeHtml;
  }

  interface GlobalDirectives {
    vLoading: typeof ElLoading.directive;
  }

  interface ComponentCustomProps {
    title?: string;
    width?: string | number;
    onClick?: (...args: LooseArray) => any;
    onDblclick?: (...args: LooseArray) => any;
    onMouseenter?: (...args: LooseArray) => any;
    onMouseleave?: (...args: LooseArray) => any;
    onContextmenu?: (...args: LooseArray) => any;
    onKeyup?: (...args: LooseArray) => any;
    onKeydown?: (...args: LooseArray) => any;
    onChange?: (...args: LooseArray) => any;
    onSubmit?: (...args: LooseArray) => any;
    onEnd?: (...args: LooseArray) => any;
    /** vuedraggable 透传属性（其类型定义未声明） */
    animation?: number;
    ghostClass?: string;
    disabled?: boolean;
    /** 自定义富文本编辑器透传属性 */
    openXss?: boolean;
    /** 页面装修组件透传属性 */
    zonesInit?: LooseValue;
    image?: LooseValue;
    "aria-label"?: string;
    "aria-value"?: string | number;
    priceColorScheme?: LooseValue;
    type?: LooseValue;
  }

  interface GlobalComponents {
    liliDialog: LooseValue;
    priceColorScheme: LooseValue;
  }
}
