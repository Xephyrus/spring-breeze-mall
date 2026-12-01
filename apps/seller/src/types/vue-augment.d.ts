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
    /**
     * v-model 回写。
     *
     * 这是本文件**最后一个**宽松签名，原因不是偷懒，而是 Element Plus 2.14.8
     * 把一批组件的模型载荷类型写得比业务字段宽：
     *   - el-switch        → string | number | boolean
     *   - el-input-number  → number | undefined
     *   - el-radio-group   → string | number | boolean | undefined
     *   - el-cascader      → CascaderValue | null | undefined
     *   - el-checkbox      → CheckboxValueType
     * 收紧要逐处判断「是字段该放宽，还是模板该收窄」，实测需要改 100 处左右。
     * 已在 `docs/type-debt.md` 记录，按组件家族分批收敛。
     */
    "onUpdate:modelValue"?: (...args: LooseArray) => void;
    onClick?: (e: MouseEvent) => void;
    onDblclick?: (e: MouseEvent) => void;
    onMouseenter?: (e: MouseEvent) => void;
    onMouseleave?: (e: MouseEvent) => void;
    onContextmenu?: (e: MouseEvent) => void;
    onKeyup?: (e: KeyboardEvent) => void;
    onKeydown?: (e: KeyboardEvent) => void;
    onSubmit?: (e: Event) => void;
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
    href?: string;
    target?: string;
  }

  interface GlobalComponents {
    /** 商品 / 链接选择弹窗（views/lili-dialog/index.vue） */
    liliDialog: typeof import("@/views/lili-dialog/index.vue")["default"];
  }
}

export {};
