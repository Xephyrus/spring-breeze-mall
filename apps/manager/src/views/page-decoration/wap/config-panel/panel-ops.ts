/**
 * 装修配置面板共用纯操作（列表上下移/删除、链接文案、链接回写清洗）。
 * 各 panel-*.vue 里复制过多，抽到这里避免拖拽边界与空 list 行为漂移。
 */

export type DecorateLink = {
  ___type?: string;
  url?: string;
  title?: string;
  name?: string;
  goodsName?: string;
  memberName?: string;
  selected?: unknown;
  intro?: unknown;
  mobileIntro?: unknown;
  [key: string]: unknown;
};

export type LinkWay = { name?: string; title?: string };

/** 保证 options.list 是数组（老数据缺字段时补空数组，不覆盖已有条目） */
export function ensureOptionsList<T>(
  options: { list?: T[] | null } | null | undefined
): T[] {
  return Array.isArray(options?.list) ? options.list : [];
}

/**
 * 列表上下移；越界不改动。
 * 与历史实现一致：用 splice 交换，就地修改。
 */
export function moveListItem<T>(list: T[], index: number, dir: number): boolean {
  const target = index + dir;
  if (!Array.isArray(list) || target < 0 || target >= list.length) return false;
  list.splice(target, 1, ...list.splice(index, 1, list[target]));
  return true;
}

/** 按索引删除；越界返回 false */
export function removeListItem<T>(list: T[], index: number): boolean {
  if (!Array.isArray(list) || index < 0 || index >= list.length) return false;
  list.splice(index, 1);
  return true;
}

/** 链接对象展示文案：类型标题 + 名称；未知类型用 fallbackTitle（多数面板「发现」，首页组合「链接」） */
export function formatDecorateLinkText(
  url: DecorateLink | null | undefined,
  ways: LinkWay[] = [],
  fallbackTitle = "发现"
): string {
  if (!url) return fallbackTitle;
  const way = ways.find((e) => e.name === url.___type);
  const typeTitle = way ? way.title || fallbackTitle : fallbackTitle;
  const name = url.name || url.goodsName || url.memberName || url.title || "";
  return name ? `${typeTitle} - ${name}` : typeTitle;
}

/** 去掉选择器回写里的脏字段（selected / intro / mobileIntro） */
export function cleanDecorateLink(val: DecorateLink): DecorateLink {
  const next = { ...val };
  delete next.selected;
  delete next.intro;
  delete next.mobileIntro;
  return next;
}

/**
 * 链接选择器回写到条目的 url。
 * 返回清洗后的对象；无目标条目时返回 null。
 */
export function applySelectedLink<T extends { url?: DecorateLink }>(
  item: T | null | undefined,
  val: DecorateLink | null | undefined
): DecorateLink | null {
  if (!item || !val) return null;
  const next = cleanDecorateLink(val);
  item.url = next;
  return next;
}

/**
 * 链接选择器回写到「更多」类字段 moreUrl（标题 / 店铺 / 促销面板）。
 */
export function applySelectedMoreUrl<T extends { moreUrl?: DecorateLink }>(
  item: T | null | undefined,
  val: DecorateLink | null | undefined
): DecorateLink | null {
  if (!item || !val) return null;
  const next = cleanDecorateLink(val);
  item.moreUrl = next;
  return next;
}
