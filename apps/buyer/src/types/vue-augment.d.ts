/**
 * Vue / Element Plus 类型补齐（strictTemplates 下必需）。
 * 对齐 apps/manager 与 apps/im 的 vue-augment 思路。
 */
import { ElLoading } from "element-plus";
import type { LooseArray, LooseValue } from "./loose";

declare module "@vue/runtime-dom" {
  interface HTMLAttributes {
    [key: `data-${string}`]: LooseValue;
    [key: `aria-${string}`]: LooseValue;
    type?: string;
    width?: string | number;
    height?: string | number;
    id?: string;
    onerror?: LooseValue;
    /** 历史布局 / 第三方属性 */
    justify?: string;
    nctype?: string;
    mode?: string;
    alt?: string;
  }
  interface ImgHTMLAttributes {
    onerror?: LooseValue;
    mode?: string;
  }
  interface LiHTMLAttributes {
    alt?: string;
  }
  interface SVGAttributes {
    [key: `data-${string}`]: LooseValue;
    "xlink:href"?: string;
    onerror?: LooseValue;
    "p-id"?: string | number;
    /** 图标 SVG 导出残留属性 */
    t?: string | number;
  }
}

/** 模板里实际用到的 $filters 形状（main / setupFilters 挂载的子集） */
type BuyerFilters = {
  unitPrice: typeof import("@/plugins/filters").unitPrice;
  formatPrice: typeof import("@/plugins/filters").formatPrice;
  unixToDate: typeof import("@/plugins/filters").unixToDate;
  unitAddress: typeof import("@/plugins/filters").unitAddress;
  secrecyMobile: typeof import("@/plugins/filters").secrecyMobile;
  goodsDisplayPrice: typeof import("@/plugins/filters").goodsDisplayPrice;
};

declare module "vue" {
  interface ComponentCustomProperties {
    /** main.ts / setupFilters 挂载 */
    $filters: BuyerFilters;
    /** packages/shared sanitizeHtml（main.ts 已挂载） */
    $sanitizeHtml: typeof import("@spring-breeze/shared").sanitizeHtml;
    Cookies: LooseValue;
    $inputMaxLength: number | string;
    linkTo: (url: string) => void;
    connectCs: (...args: LooseArray) => void;
    /** Element Plus loading 指令在 proxy 上的访问 */
    vLoading: typeof ElLoading.directive;
  }

  interface GlobalDirectives {
    vLoading: typeof ElLoading.directive;
  }

  interface ComponentCustomProps {
    title?: string;
    width?: string | number;
    height?: string | number;
    id?: string;
    type?: LooseValue;
    modelValue?: LooseValue;
    "onUpdate:modelValue"?: (...args: LooseArray) => void;
    onClick?: (...args: LooseArray) => void;
    onDblclick?: (...args: LooseArray) => void;
    onMouseenter?: (...args: LooseArray) => void;
    onMouseleave?: (...args: LooseArray) => void;
    onContextmenu?: (...args: LooseArray) => void;
    onKeyup?: (...args: LooseArray) => void;
    onKeydown?: (...args: LooseArray) => void;
    onChange?: (...args: LooseArray) => void;
    onInput?: (...args: LooseArray) => void;
    onSubmit?: (...args: LooseArray) => void;
    onEnd?: (...args: LooseArray) => void;
    onFocusout?: (...args: LooseArray) => void;
    animation?: number;
    ghostClass?: string;
    disabled?: boolean;
    /** 历史 Element / iView 残留透传（strictTemplates 下需声明） */
    size?: LooseValue;
    fix?: LooseValue;
    format?: LooseValue;
    number?: LooseValue;
    buttonStyle?: LooseValue;
    offsetTop?: LooseValue;
    offset?: LooseValue;
    data?: LooseValue;
    loadData?: LooseValue;
    mode?: LooseValue;
    alt?: LooseValue;
    "aria-label"?: string;
    [key: `aria-${string}`]: LooseValue;
  }

  /** components/global.ts 注册的全局组件 */
  interface GlobalComponents {
    empty: (typeof import("@/components/empty/main.vue"))["default"];
    drawer: (typeof import("@/components/drawer/main.vue"))["default"];
    BaseHeader: (typeof import("@/components/header/header.vue"))["default"];
    FixedTopPage: (typeof import("@/components/advertising/fixed-top.vue"))["default"];
    BaseFooter: (typeof import("@/components/footer/footer.vue"))["default"];
    Search: (typeof import("@/components/search.vue"))["default"];
    card: (typeof import("@/components/card/index.vue"))["default"];
    UserCenterLayout: (typeof import("@/components/user-center/layout.vue"))["default"];
    cateNav: (typeof import("@/components/nav/cate-nav.vue"))["default"];
  }
}

export {};
