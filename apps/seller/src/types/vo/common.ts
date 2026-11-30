/**
 * 跨模块共用的 VO 类型（seller）。
 *
 * 与 manager 的 `src/types/vo/common.ts` 保持一致：api 层要标返回类型，
 * 就得有一份能被 import 的权威定义，而不是每个页面各写一遍。
 */

/** 通用行：字段由后端契约决定，未收敛的模块先用它兜底 */
export type VoRow = { id?: string | number; [key: string]: unknown };

/** 通用分页返回（对应后端 PageResult） */
export type PageRows<T = VoRow> = {
  records: T[];
  total: number;
  current?: number;
  size?: number;
  pages?: number;
  [key: string]: unknown;
};

/** 分类树节点（商品分类 / 店铺分类共用） */
export type CategoryNode = {
  id?: string | number;
  name?: string;
  level?: number;
  parentId?: string | number;
  sortOrder?: number;
  commissionRate?: number;
  image?: string;
  children?: CategoryNode[];
  [key: string]: unknown;
};

/** 地区节点（省 / 市 / 区 / 街道） */
export type RegionNode = {
  id?: string | number;
  name?: string;
  level?: string;
  children?: RegionNode[];
  [key: string]: unknown;
};
