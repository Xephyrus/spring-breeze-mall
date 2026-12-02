/**
 * 店铺装修器的数据结构（PC / WAP 共用）。
 *
 * 这两个 `config.ts` 是「数据 schema」而不是逻辑：组件清单、默认 options、
 * 默认样式都写在里面。类型放在这里，是为了让面板、画布、保存链路共用同一份契约。
 */

/** 组件面板分组（PC） */
export interface ComponentGroup {
  key: string;
  title: string;
  description?: string;
  icon: string;
}

/** 组件样式（PC 画布） */
export interface ComponentStyle {
  /** 宽度占比，形如 `100%` / `50%` */
  widthRatio?: string;
  backgroundColor?: string;
  backgroundImage?: string;
  height?: number | string;
  /** 上右下左 */
  margin?: number[];
  padding?: number[];
  radius?: number[];
  [key: string]: unknown;
}

/** 组件定义（组件库里的「模板」，不含实例 id） */
export interface ComponentDefinition {
  type: string;
  name: string;
  group: string;
  icon: string;
  description?: string;
  /** 默认行高；老数据里可能是空串 */
  defaultRowHeight?: number | string;
  defaultOptions?: Record<string, unknown>;
  defaultComponentStyle?: ComponentStyle;
}

/** 组件实例（画布上的一行里的组件） */
export interface ComponentInstance {
  id: string;
  type: string;
  name: string;
  icon: string;
  componentStyle: ComponentStyle;
  options: Record<string, unknown>;
}

/** 行样式（PC 画布） */
export interface RowStyle {
  width: number;
  height: number | string;
  gap: number;
  margin: number[];
  padding: number[];
  radius: number[];
}

/** 画布行 */
export interface CanvasRow {
  id: string;
  rowStyle: RowStyle;
  components: ComponentInstance[];
}

/** WAP 楼层里的一项内容（轮播图、商品列表、公告等） */
export interface WapModelItem {
  type: string;
  name: string;
  icon?: string;
  /** 面板分组；没有 group 的条目不在组件面板显示，仅供抽屉使用 */
  group?: string;
  /** 广告右侧打开抽屉中显示 */
  drawer?: boolean;
  /** 没有添加入口 */
  notAdd?: boolean;
  /** 没有链接功能 */
  notLink?: boolean;
  /** 没有选择图片功能 */
  notImg?: boolean;
  /** 只有图片 */
  onlyImg?: boolean;
  /** 没有标题 */
  notTitle?: boolean;
  /** 右侧有关闭按钮 */
  close?: boolean;
  /** 预览占位图（md-image 等） */
  img?: string;
  /** 楼层默认配置 */
  options?: Record<string, unknown>;
  [key: string]: unknown;
}

/**
 * WAP 装修楼层（配置面板收到的整条数据）。
 *
 * `options` 是面板与画布的契约：面板在 setup 阶段用默认值补齐后直接改它，
 * 保存链路自动感知。这里把它声明成**必有**，避免模板里到处判空。
 */
export interface WapFloor<P extends Record<string, unknown> = Record<string, unknown>> {
  name?: string;
  type?: string;
  options: P;
  [key: string]: unknown;
}
