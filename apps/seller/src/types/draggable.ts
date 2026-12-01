/**
 * `vuedraggable` 的类型补齐。
 *
 * 第三方包自带的 d.ts（`node_modules/vuedraggable/src/vuedraggable.d.ts` 第 57 行）
 * 把 `emits` 声明成了 `any[]`，于是模板里的 `@change` / `@end` / `@add`
 * 在 strictTemplates 下全都报「does not exist in type ...」。
 *
 * 这里不改 node_modules、也不做全局事件兜底（那会让**所有组件**的 `@change`
 * 都不再检查），而是本地重新导出一个「props + emits 都明确」的组件类型，
 * 各页面从这个文件导入：
 *
 * ```ts
 * import Draggable from "@/types/draggable";
 * ```
 *
 * 关于回调参数里的 `never`：
 * 拖拽组件会把**任意**列表项原样回传给 `itemKey` / `clone` / `move`。
 * 现有页面的处理函数各自声明了更具体的入参（如 `Record<string, unknown>`），
 * 直接把 prop 写成 `(item: unknown) => …` 反而会判为不兼容。
 * 用 `never` 作形参即可满足逆变规则（`never` 可赋给任何类型），
 * 同时处理函数**自己的**参数类型依然完整保留、函数体里照样受检查。
 */
import type { DefineComponent } from "vue";
import rawDraggable from "vuedraggable";

/** 拖拽事件里描述「哪个元素从哪个位置到了哪个位置」 */
export interface DraggableItemEvent<T = unknown> {
  element?: T;
  newIndex: number;
  oldIndex: number;
}

/** `@change` 的载荷 */
export interface DraggableChangeEvent<T = unknown> {
  added?: DraggableItemEvent<T>;
  removed?: DraggableItemEvent<T>;
  moved?: DraggableItemEvent<T>;
}

/** 分组配置 */
export interface DraggableGroup {
  name?: string;
  pull?: boolean | "clone" | string;
  put?: boolean | string;
}

/** 拖拽组件支持的 props（按项目里实际用到的写全） */
export interface DraggableProps {
  /** 绑定的列表（`v-model` 或 `:list` 二选一） */
  list?: unknown[];
  /** `v-model` 绑定的列表 */
  modelValue?: unknown[];
  /** 列表项唯一键 */
  itemKey?: string | ((item: never) => string | number);
  /** 渲染容器标签 */
  tag?: string;
  /** 从左侧拖出时复制一份 */
  clone?: (original: never) => unknown;
  /** 是否允许落位 */
  move?: (event: never, originalEvent: never) => boolean | void;
  /** 分组：组名可以直接给字符串，也可以给配置对象（跨列表拖拽用） */
  group?: string | DraggableGroup;
  /** 是否允许组内排序 */
  sort?: boolean;
  disabled?: boolean;
  /** 拖拽中元素的 class */
  ghostClass?: string;
  /** 指定拖拽把手 */
  handle?: string;
  /** 动画时长（毫秒）；注意它属于组件自身，不属于 group */
  animation?: number;
  componentData?: Record<string, unknown>;
}

/**
 * 拖拽组件 emit 的事件。
 *
 * 用 type 而不是 interface：Vue 的 `EmitsOptions` 约束要求对象能当索引签名用，
 * 而 TS 只会给「类型别名」的对象字面量自动补隐式索引签名。
 */
export type DraggableEmits = {
  change: (event: DraggableChangeEvent) => void;
  start: (event: DraggableItemEvent) => void;
  end: (event: DraggableItemEvent) => void;
  add: (event: DraggableItemEvent) => void;
  update: (event: DraggableItemEvent) => void;
  remove: (event: DraggableItemEvent) => void;
  sort: (event: DraggableItemEvent) => void;
  filter: (event: DraggableItemEvent) => void;
  move: (event: never, originalEvent: never) => void;
  /** v-model 回写；`never[]` 表示「不会把未知数组写回调用方的具体列表」 */
  "update:modelValue": (value: never[]) => void;
};

/**
 * 带类型的拖拽组件。
 *
 * 第三方 d.ts 的 props/emits 是固定产物，这里用双重断言把它改成
 * 「props + emits 都明确」的形状；运行时仍是同一个组件。
 */
const Draggable = rawDraggable as unknown as DefineComponent<
  DraggableProps,
  Record<string, never>,
  Record<string, never>,
  Record<string, never>,
  Record<string, never>,
  Record<string, never>,
  Record<string, never>,
  DraggableEmits
>;

export default Draggable;
