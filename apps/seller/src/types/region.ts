/**
 * 地区（省/市）树与运费模板地区选择的共享类型。
 *
 * multiple-region 组件会把后端 `/common/regions` 的树直接渲染成 el-tree，
 * 同时把「运费模板里已配置的地区」读进来做禁用/勾选，所以 AppState 里也用它。
 */

/** 地区树节点（el-tree 的 data 项） */
export interface RegionNode {
  id?: string | number;
  /** 后端字段：地区名 */
  name?: string;
  /** el-tree 展示字段（组件里由 name 回填） */
  title?: string;
  level?: string;
  parentId?: string | number;
  /** 是否已被其它运费模板占用 */
  disabled?: boolean;
  /** 是否勾选 */
  checked?: boolean;
  children?: RegionNode[];
  /** 提交时回填：该省下选中的市 */
  selectedList?: RegionNode[];
  /** 提交时回填：是否整省选中 */
  selectedAll?: boolean;
  [key: string]: unknown;
}

/** 运费模板里的地区配置项（shipTemplates 的元素） */
export interface ShipAreaRef {
  area?: string;
  areaId?: string;
  selectedAll?: boolean;
  selectedList?: RegionNode[];
  [key: string]: unknown;
}
