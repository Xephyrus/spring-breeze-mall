/**
 * Vue / Element Plus 类型补齐（strictTemplates 下必需）。
 * 对齐 seller：禁止 LooseValue；原生事件用真实 Event 类型；组件专属 props 下沉到组件。
 */
import { ElLoading } from "element-plus";

/** `data-*` / `aria-*` 允许的取值 */
type AttributeValue = string | number | boolean | null | undefined;

declare module "@vue/runtime-dom" {
  interface HTMLAttributes {
    [key: `data-${string}`]: AttributeValue;
    [key: `aria-${string}`]: AttributeValue;
    type?: string;
    width?: string | number;
    height?: string | number;
    id?: string;
    onerror?: ((e: Event) => void) | null;
    /** 历史布局 / 第三方属性 */
    justify?: string;
    nctype?: string;
    mode?: string;
    alt?: string;
  }
  interface ImgHTMLAttributes {
    onerror?: ((e: Event) => void) | null;
    mode?: string;
  }
  interface LiHTMLAttributes {
    alt?: string;
  }
  interface SVGAttributes {
    [key: `data-${string}`]: AttributeValue;
    "xlink:href"?: string;
    onerror?: ((e: Event) => void) | null;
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
    Cookies: typeof import("js-cookie");
    $inputMaxLength: number | string;
    linkTo: (url: string) => void;
    connectCs: (...args: unknown[]) => void;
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
    type?: string | number;
    modelValue?: unknown;
    /**
     * 不在全局声明 onUpdate:modelValue（对齐 seller）。
     * Element Plus 各组件模型载荷不同，全局兜底会掩盖真实不匹配。
     */
    onClick?: (e: MouseEvent) => void;
    onDblclick?: (e: MouseEvent) => void;
    onMouseenter?: (e: MouseEvent) => void;
    onMouseleave?: (e: MouseEvent) => void;
    onContextmenu?: (e: MouseEvent) => void;
    onKeyup?: (e: KeyboardEvent) => void;
    onKeydown?: (e: KeyboardEvent) => void;
    onChange?: (value: unknown) => void;
    onInput?: (value: unknown) => void;
    onSubmit?: (e: Event) => void;
    onEnd?: (...args: unknown[]) => void;
    onFocusout?: (e: FocusEvent) => void;
    animation?: number;
    ghostClass?: string;
    disabled?: boolean;
    size?: string | number;
    fix?: string | number | boolean;
    /** el-upload 历史透传：允许字符串或扩展名数组 */
    format?: string | string[];
    number?: boolean | number;
    buttonStyle?: string;
    offsetTop?: number;
    offset?: number;
    /** iView Cascader 残留：`:data` / `:load-data` */
    data?: unknown;
    loadData?: unknown;
    mode?: string;
    alt?: string;
    "aria-label"?: string;
    [key: `aria-${string}`]: AttributeValue;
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
