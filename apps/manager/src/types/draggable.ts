/**
 * `vuedraggable` 的类型补齐（manager）。
 *
 * 第三方包自带的 d.ts 把 `emits` 声明成了 `any[]`，所以模板里的
 * `@change` / `@end` / `@add` 在 strictTemplates 下全都报「does not exist」。
 * 这里本地重新导出「props + emits 都明确」的组件类型，各页面从这个文件导入：
 *
 * ```ts
 * import Draggable from "@/types/draggable";
 * ```
 *
 * 回调形参用 `never`：拖拽组件会把任意列表项原样回传给 `itemKey` / `clone` / `move`，
 * 而现有处理函数各自声明了更具体的入参。`never` 满足逆变规则，
 * 同时处理函数自己的参数类型依然完整保留。
 */
import type { DefineComponent } from "vue";
import rawDraggable from "vuedraggable";

/** 拖拽事件里描述「哪个元素从哪个位置到了哪个位置」 */
export interface DraggableItemEvent<T = unknown> {
  element?: T;
  /** end / change 事件里不一定带下标（例如仅调整了可见性） */
  newIndex?: number;
  oldIndex?: number;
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

/** 拖拽组件支持的 props */
export interface DraggableProps {
  list?: unknown[];
  modelValue?: unknown[];
  itemKey?: string | ((item: never) => string | number | undefined);
  tag?: string;
  clone?: (original: never) => unknown;
  move?: (event: never, originalEvent: never) => boolean | void;
  group?: string | DraggableGroup;
  sort?: boolean;
  disabled?: boolean;
  ghostClass?: string;
  handle?: string;
  animation?: number;
  componentData?: Record<string, unknown>;
}

/**
 * 拖拽组件 emit 的事件。
 *
 * 用 type 而不是 interface：Vue 的 `EmitsOptions` 约束要求对象能当索引签名用，
 * TS 只会给类型别名自动补隐式索引签名。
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
  "update:modelValue": (value: never[]) => void;
};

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
