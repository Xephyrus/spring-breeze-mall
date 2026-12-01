/**
 * 热区编辑器的共享类型（指令与组件之间通过 `binding.instance` 传递上下文）。
 */
import type { ZonePercent } from "@/utils/hotzone-geometry";

/** 热区设置（百分比坐标 + 宽高） */
export interface HotzoneSetting extends ZonePercent {
  topPer: number;
  leftPer: number;
  widthPer: number;
  heightPer: number;
}

/**
 * 指令里能拿到的组件上下文。
 *
 * 这些方法是热区编辑器（`index.vue`）暴露给指令的：
 * 新增 / 修改 / 删除热区、隐藏拖拽辅助线、越界提示等。
 */
export interface HotzoneDirectiveContext {
  /** 当前热区的百分比设置 */
  setting: HotzoneSetting;
  /** 当前热区在 zones 里的下标 */
  index: number;
  /** 全部热区（页面级） */
  zones: ZonePercent[];
  /** Vue 组件实例上的父级（指令里历史上通过 $parent 取 zones） */
  $parent: { zones: ZonePercent[] };
  /** 新增热区 */
  addItem(setting: Partial<ZonePercent>): void;
  /** 修改热区（isNew 表示刚从空白拖出来） */
  changeItem(perInfo: Partial<ZonePercent>, isNew?: boolean): void;
  /** 更新当前热区坐标 */
  changeInfo(perInfo: Partial<ZonePercent>): void;
  /** 丢弃当前热区 */
  eraseItem(): void;
  /** 是否超出画布 */
  isOverRange(): boolean;
  /** 越界提示 */
  overRange(): void;
  /** 拖拽过程中隐藏/恢复辅助元素 */
  handlehideZone(hide: boolean): void;
}

/** 指令挂在元素上的销毁函数（beforeUnmount 时调用） */
declare global {
  interface HTMLElement {
    __hotzoneAddDestroy?: () => void;
    __hotzoneResizeDestroy?: () => void;
    __hotzoneDragDestroy?: () => void;
  }
}
