/**
 * Vue / Element Plus 类型补齐（strictTemplates 下必需）。
 * 对齐 manager / buyer：指令、透传 props、装修/拖拽/编辑器自定义属性。
 */
import { ElLoading } from "element-plus";
import type { LooseArray, LooseValue } from "./loose";

/** `data-*` / `aria-*` 允许的取值（浏览器会把它们转成字符串） */
type AttributeValue = string | number | boolean | null | undefined;

declare module "@vue/runtime-dom" {
  interface HTMLAttributes {
    [key: `data-${string}`]: AttributeValue;
    [key: `aria-${string}`]: AttributeValue;
    "aria-value"?: string | number;
    width?: string | number;
    height?: string | number;
  }
  interface SVGAttributes {
    [key: `data-${string}`]: AttributeValue;
  }
}

declare module "vue" {
  interface ComponentCustomProperties {
    vLoading: typeof ElLoading.directive;
  }

  interface GlobalDirectives {
    vLoading: typeof ElLoading.directive;
  }

  /** wap 装修面板 Options API 自定义字段（decorate.vue 会读） */
  interface ComponentCustomOptions {
    hideDecorateTitle?: boolean;
  }

  interface ComponentCustomProps {
    title?: string;
    width?: string | number;
    height?: string | number;
    modelValue?: unknown;
    "onUpdate:modelValue"?: (...args: LooseArray) => void;
    onClick?: (...args: LooseArray) => any;
    onDblclick?: (...args: LooseArray) => any;
    onMouseenter?: (...args: LooseArray) => any;
    onMouseleave?: (...args: LooseArray) => any;
    onContextmenu?: (...args: LooseArray) => any;
    onKeyup?: (...args: LooseArray) => any;
    onKeydown?: (...args: LooseArray) => any;
    onChange?: (...args: LooseArray) => any;
    onInput?: (...args: LooseArray) => any;
    onSubmit?: (...args: LooseArray) => any;
    onEnd?: (...args: LooseArray) => any;
    onAdd?: (...args: LooseArray) => any;
    onSelectedLink?: (...args: LooseArray) => any;
    selectedLink?: (...args: LooseArray) => any;
    onSelectedGoods?: (...args: LooseArray) => any;
    "aria-label"?: string;
    "aria-value"?: string | number;
    type?: string | number;
    size?: string | number;
    disabled?: boolean;
    /** vuedraggable 透传 */
    animation?: number;
    ghostClass?: string;
    /** 自定义富文本编辑器 */
    openXss?: boolean;
    /** 页面装修 / 选图弹窗 */
    zonesInit?: LooseValue;
    image?: LooseValue;
    onlyImage?: LooseValue;
    mediaType?: LooseValue;
    reviewed?: LooseValue;
    href?: string;
    target?: string;
  }

  interface GlobalComponents {
    liliDialog: LooseValue;
  }
}

export {};
