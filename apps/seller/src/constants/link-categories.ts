/**
 * 「选择链接」弹窗里的分类（装修器与商品/文章选择共用）。
 *
 * `name` 与 `template/index.ts` 里的组件 key 对应；
 * `openGoods` 表示该分类会直接打开商品选择弹窗。
 */
export interface LinkCategory {
  title: string;
  url: string;
  name: string;
  openGoods?: boolean;
}

const WAP_LINK_CATEGORIES: LinkCategory[] = [
  { title: "商品", url: "0", openGoods: true, name: "goods" },
  { title: "分类", url: "1", name: "category" },
  { title: "活动", url: "3", name: "marketing" },
  { title: "文章", url: "3", name: "pages" },
  { title: "专题", url: "4", name: "special" },
  { title: "其他", url: "3", name: "other" },
];

export default WAP_LINK_CATEGORIES;
