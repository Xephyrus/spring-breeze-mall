/**
 * Vue / Element Plus 的类型补齐（strictTemplates 下必需）。
 *
 * 原则：只补「框架类型里确实缺的」，且给出真实类型 —— 不用 `any` 糊。
 *
 * 1) `v-loading` 等全局指令：模板校验走 `GlobalDirectives`，属性访问走 `ComponentCustomProperties`。
 * 2) 运行时会把未声明属性透传到根元素，所以原生 DOM 属性/事件可以补；
 *    但这里**只补原生事件**（带真实 `Event` 子类型），不补组件自己 emit 的事件 ——
 *    那类事件的载荷因组件而异，全局声明一个签名必然掩盖真实不匹配。
 * 3) `data-*` / `aria-*` / `width` 是原生属性。注意要增强 `@vue/runtime-dom`——
 *    `vue` 只做重导出，增强 `vue` 里的 HTMLAttributes 不会作用到 ThHTMLAttributes 等子接口。
 * 4) `breezeDialog` 是在 main.ts 里 app.component 注册的全局组件，
 *    `priceColorScheme` 来自 app.config.globalProperties。
 */
import { ElLoading } from "element-plus";

/** `data-*` / `aria-*` 允许的取值（浏览器会把它们转成字符串） */
type AttributeValue = string | number | boolean | null | undefined;

declare module "@vue/runtime-dom" {
  interface HTMLAttributes {
    [key: `data-${string}`]: AttributeValue;
    [key: `aria-${string}`]: AttributeValue;
    "aria-value"?: string | number;
    width?: string | number;
  }
  interface SVGAttributes {
    [key: `data-${string}`]: AttributeValue;
  }
}

declare module "vue" {
  interface ComponentCustomProperties {
    vLoading: typeof ElLoading.directive;
    /** 主题色方案（main.ts 挂在 globalProperties 上） */
    priceColorScheme?: "list" | "grid" | "card" | string;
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
    "aria-label"?: string;
    "aria-value"?: string | number;
    type?: string | number;
    /** 自定义富文本编辑器：是否过 XSS 过滤 */
    openXss?: boolean;
    /** vuedraggable 透传（其自身类型未声明这几个） */
    animation?: number;
    ghostClass?: string;
    disabled?: boolean;

    // ---- 原生 DOM 事件（透传到组件根元素，运行时有效；给出真实 Event 子类型）----
    onClick?: (e: MouseEvent) => void;
    onDblclick?: (e: MouseEvent) => void;
    onMouseenter?: (e: MouseEvent) => void;
    onMouseleave?: (e: MouseEvent) => void;
    onContextmenu?: (e: MouseEvent) => void;
    onKeyup?: (e: KeyboardEvent) => void;
    onKeydown?: (e: KeyboardEvent) => void;
    onFocusout?: (e: FocusEvent) => void;
    onSubmit?: (e: Event) => void;
  }

  interface GlobalComponents {
    /** 商品 / 链接选择弹窗（main.ts 注册） */
    breezeDialog: (typeof import("@/views/breeze-dialog/index.vue"))["default"];
  }
}

export {};
