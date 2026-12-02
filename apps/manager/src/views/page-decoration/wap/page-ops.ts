import type { CSSProperties } from "vue";
import type { WapComponent } from "../types";

/**
 * H5 装修交互层纯函数。
 *
 * 从 `wap/index.vue` 抽出：合并页面设置、魔方默认风格、克隆/移动/复制楼层、
 * 画布样式。Vue 文件只负责绑事件与副作用（消息、路由、store）。
 */

/** 页面设置默认值（老数据没有这些字段，加载时合并） */
export const PAGE_SETTING_DEFAULTS = {
  name: "",
  title: "",
  bgType: "color",
  bgColor: "#F5F5F5",
  bgImage: "",
  bgFill: "stretch",
  topColor: "#ffffff",
  titleColor: "black",
} as const;

export type PageSetting = {
  name?: string;
  title: string;
  bgType: string;
  bgColor: string;
  bgImage: string;
  bgFill: string;
  topColor: string;
  titleColor: string;
};

export type ContentData = PageSetting & { list: WapComponent[] };

/** 组件库条目（带分组 / 抽屉风格标记；catalog 里 drawer 常为 boolean） */
export type ComponentModel = Omit<WapComponent, "drawer"> & {
  group?: string;
  drawer?: boolean | Record<string, unknown>;
};

export type ModelGroup = { key: string; title: string };

const DEFAULT_MODEL_GROUPS: ModelGroup[] = [
  { key: "base", title: "基础组件" },
  { key: "marketing", title: "营销组件" },
  { key: "tools", title: "工具组件" },
];

/**
 * 解析 page_data 文本。
 * - 空值 → null
 * - 非字符串 → 原样当作已解析对象
 * - JSON 非法 → 抛错（由 UI 层弹提示）
 */
export function safeParsePageData(text: unknown): Partial<ContentData> | null {
  if (!text) return null;
  if (typeof text !== "string") return text as Partial<ContentData>;
  return JSON.parse(text) as Partial<ContentData>;
}

/** 老数据缺页面设置字段时补默认值；list 非数组时置空 */
export function mergePageData(data: Partial<ContentData> | null | undefined): ContentData {
  const source = data && typeof data === "object" ? data : {};
  return {
    ...PAGE_SETTING_DEFAULTS,
    ...source,
    list: Array.isArray(source.list) ? (source.list as WapComponent[]) : [],
  };
}

/**
 * 插入组件时的默认风格解析。
 * 图片魔方（tpl_ad_list）本身没有内容，落到「左一右二」风格才有格子。
 */
export function resolveInsertModel(
  model: ComponentModel,
  catalog: ComponentModel[],
): ComponentModel {
  if (model.type !== "tpl_ad_list") return model;
  const fallback = catalog.find((item) => item.type === "leftOneRightTwo");
  return fallback ?? model;
}

function makeFloorKey(now = Date.now(), rand = Math.ceil(Math.random() * 99999)) {
  return `${now}_${rand}`;
}

/** 从组件库克隆一份可插入画布的楼层（含魔方默认风格） */
export function cloneModel(
  model: ComponentModel,
  catalog: ComponentModel[],
  key = makeFloorKey(),
): ComponentModel {
  const source = resolveInsertModel(model, catalog);
  const cloned = JSON.parse(JSON.stringify(source)) as ComponentModel;
  return {
    ...cloned,
    key,
    model: `${cloned.type}_${key}`,
  };
}

/** 拖拽占位后封装楼层字段（与 cloneModel 共用魔方解析） */
export function packageFloorModel(
  val: ComponentModel,
  catalog: ComponentModel[],
  key = makeFloorKey(),
): WapComponent {
  const source = JSON.parse(JSON.stringify(resolveInsertModel(val, catalog))) as ComponentModel;
  const floorKey = source.key || key;
  return {
    ...source,
    options: {
      ...((source.options as Record<string, unknown>) || {}),
    },
    key: floorKey,
    model: source.model || `${source.type}_${floorKey}`,
  };
}

/** 复制已有楼层到 index+1，返回新列表与新选中下标 */
export function copyFloorAt(
  list: WapComponent[],
  index: number,
  key = makeFloorKey(),
): { list: WapComponent[]; selected: number } {
  const next = list.slice();
  const cloned = JSON.parse(JSON.stringify(next[index])) as WapComponent;
  cloned.key = key;
  cloned.model = `${cloned.type}_${key}`;
  next.splice(index + 1, 0, cloned);
  return { list: next, selected: index + 1 };
}

/** 上移/下移楼层；越界时原样返回 */
export function moveFloorAt(
  list: WapComponent[],
  index: number,
  dir: number,
): { list: WapComponent[]; selected: number } | null {
  const target = index + dir;
  if (target < 0 || target >= list.length) return null;
  const next = list.slice();
  [next[index], next[target]] = [next[target], next[index]];
  return { list: next, selected: target };
}

/** 切换楼层 hidden（不改动原对象引用以外的字段） */
export function toggleFloorHidden(item: WapComponent): boolean {
  item.hidden = !item.hidden;
  return !!item.hidden;
}

/** 画布背景样式 */
export function buildCanvasStyle(
  d: Pick<PageSetting, "bgType" | "bgImage" | "bgFill" | "bgColor">,
): CSSProperties {
  if (d.bgType === "image" && d.bgImage) {
    const size =
      ({ stretch: "100% 100%", contain: "contain", cover: "cover" } as Record<string, string>)[
        d.bgFill
      ] || "100% 100%";
    return {
      backgroundImage: `url(${d.bgImage})`,
      backgroundSize: size,
      backgroundRepeat: "no-repeat",
      backgroundColor: d.bgColor || "#F5F5F5",
    };
  }
  return { backgroundColor: d.bgColor || "#F5F5F5" };
}

/** 画布顶部标题栏样式 */
export function buildTitleBarStyle(d: Pick<PageSetting, "topColor" | "titleColor">): CSSProperties {
  return {
    background: d.topColor || "#ffffff",
    color: d.titleColor === "black" ? "#000" : "#fff",
  };
}

/** 左侧组件库分组（drawer 风格不进面板） */
export function buildModelGroups(
  catalog: ComponentModel[],
  groups: ModelGroup[] = DEFAULT_MODEL_GROUPS,
) {
  return groups.map((group) => ({
    ...group,
    list: catalog.filter((model) => model.group === group.key && !model.drawer),
  }));
}
