/**
 * 热区编辑器的几何工具（拖拽 / 缩放 / 碰撞检测）。
 *
 * 全部是纯函数，入参出参都是普通对象，便于单测；
 * 坐标一律相对容器（热区编辑器画布）。
 */

/** 热区的最小尺寸（px） */
const MIN_LIMIT = 48;
/** 热区百分比坐标保留 4 位小数 */
const DECIMAL_PLACES = 4;

/** 矩形（px） */
export interface Rect {
  left: number;
  top: number;
  width: number;
  height: number;
}

/** 容器尺寸（px） */
export interface Size {
  width: number;
  height: number;
}

/** 热区（百分比坐标，后端存储格式） */
export interface ZonePercent {
  leftPer?: number;
  topPer?: number;
  widthPer?: number;
  heightPer?: number;
  img?: string;
  link?: string;
  type?: string;
  title?: string;
  [key: string]: unknown;
}

/** 鼠标或触摸事件（取 pageX/pageY） */
type PointerLike = MouseEvent | TouchEvent;

/** 10 的 n 次方（避免浮点误差时先放大再缩小的倍数） */
export function getMultiple(decimalPlaces: number = DECIMAL_PLACES): number {
  return Math.pow(10, decimalPlaces);
}

/** 四舍五入到指定小数位（处理 js 小数点计算不精确） */
export function decimalPoint(val = 0): number {
  const multiple = getMultiple();
  return Math.round(val * multiple) / multiple || 0;
}

/** 取元素宽高（取不到按 0） */
export function getOffset(elem: { clientWidth?: number; clientHeight?: number } = {}): Size {
  return {
    width: elem.clientWidth || 0,
    height: elem.clientHeight || 0,
  };
}

function isTouchEvent(e: PointerLike): e is TouchEvent {
  return "touches" in e;
}

/** 取 pageX（触摸事件取第一个触点） */
export function getPageX(e: PointerLike): number {
  return isTouchEvent(e) ? e.touches[0].pageX : e.pageX;
}

/** 取 pageY（触摸事件取第一个触点） */
export function getPageY(e: PointerLike): number {
  return isTouchEvent(e) ? e.touches[0].pageY : e.pageY;
}

/** 相对容器左边的距离 */
export function getDistanceX(e: PointerLike, container: HTMLElement): number {
  return getPageX(e) - (container.getBoundingClientRect().left + window.pageXOffset);
}

/** 相对容器上边的距离 */
export function getDistanceY(e: PointerLike, container: HTMLElement): number {
  return getPageY(e) - (container.getBoundingClientRect().top + window.pageYOffset);
}

/** 两个矩形是否有交集（true 表示碰撞） */
export function handleEgdeCollisions(rect1: Rect, rect2: Rect): boolean {
  const l1 = { left: rect1.left, top: rect1.top };
  const r1 = { left: rect1.left + rect1.width, top: rect1.top + rect1.height };
  const l2 = { left: rect2.left, top: rect2.top };
  const r2 = { left: rect2.left + rect2.width, top: rect2.top + rect2.height };
  return !(l1.left > r2.left || l2.left > r1.left || l1.top > r2.top || l2.top > r1.top);
}

/**
 * 改变热区大小时的边界处理。
 *
 * - 超出左/上边界时把热区顶回 0，并同步缩减宽/高；
 * - 只改宽/高时，不能超出容器右/下边界；
 * - 与其它热区重叠时放弃本次改动（返回原 itemInfo）。
 */
export function dealEdgeValue(
  itemInfo: Rect,
  styleInfo: Partial<Rect>,
  container: Size,
  zones: ZonePercent[],
  currentIndex: number = zones.length - 1,
): Rect {
  if (Object.prototype.hasOwnProperty.call(styleInfo, "left") && (styleInfo.left ?? 0) < 0) {
    styleInfo.left = 0;
    styleInfo.width = itemInfo.width + itemInfo.left;
  }

  if (Object.prototype.hasOwnProperty.call(styleInfo, "top") && (styleInfo.top ?? 0) < 0) {
    styleInfo.top = 0;
    styleInfo.height = itemInfo.height + itemInfo.top;
  }

  if (
    !Object.prototype.hasOwnProperty.call(styleInfo, "left") &&
    Object.prototype.hasOwnProperty.call(styleInfo, "width")
  ) {
    if (itemInfo.left + (styleInfo.width ?? 0) > container.width) {
      styleInfo.width = container.width - itemInfo.left;
    }
  }

  if (
    !Object.prototype.hasOwnProperty.call(styleInfo, "top") &&
    Object.prototype.hasOwnProperty.call(styleInfo, "height")
  ) {
    if (itemInfo.top + (styleInfo.height ?? 0) > container.height) {
      styleInfo.height = container.height - itemInfo.top;
    }
  }

  // 与其他热区重叠，则修正：检测是否发生碰撞
  if (zones.length > 1) {
    const currentZones: Rect[] = zones.map((zone) => ({
      left: (zone.leftPer || 0) * container.width,
      top: (zone.topPer || 0) * container.height,
      width: (zone.widthPer || 0) * container.width,
      height: (zone.heightPer || 0) * container.height,
    }));
    const current: Rect = { ...itemInfo, ...styleInfo };
    for (let i = 0; i < currentZones.length; i++) {
      if (currentIndex !== i && handleEgdeCollisions(currentZones[i], current)) {
        return itemInfo;
      }
    }
  }

  return Object.assign(itemInfo, styleInfo);
}

/** 左上角拖拽 */
export function dealTL(
  itemInfo: Rect,
  moveX: number,
  moveY: number,
  minLimit = MIN_LIMIT,
): Partial<Rect> {
  const styleInfo: Partial<Rect> = {};
  const width = itemInfo.width - moveX;
  const height = itemInfo.height - moveY;

  if (width >= Math.min(minLimit, itemInfo.width)) {
    Object.assign(styleInfo, { width, left: itemInfo.left + moveX });
  }
  if (height >= Math.min(minLimit, itemInfo.height)) {
    Object.assign(styleInfo, { height, top: itemInfo.top + moveY });
  }
  return styleInfo;
}

/** 上边中点拖拽 */
export function dealTC(
  itemInfo: Rect,
  _moveX: number,
  moveY: number,
  minLimit = MIN_LIMIT,
): Partial<Rect> {
  const height = itemInfo.height - moveY;
  if (height >= Math.min(minLimit, itemInfo.height)) {
    return { height, top: itemInfo.top + moveY };
  }
  return {};
}

/** 右上角拖拽 */
export function dealTR(
  itemInfo: Rect,
  moveX: number,
  moveY: number,
  minLimit = MIN_LIMIT,
): Partial<Rect> {
  const styleInfo: Partial<Rect> = {};
  const width = itemInfo.width + moveX;
  const height = itemInfo.height - moveY;

  if (width >= Math.min(minLimit, itemInfo.width)) {
    Object.assign(styleInfo, { width });
  }
  if (height >= Math.min(minLimit, itemInfo.height)) {
    Object.assign(styleInfo, { height, top: itemInfo.top + moveY });
  }
  return styleInfo;
}

/** 左边中点拖拽 */
export function dealCL(
  itemInfo: Rect,
  moveX: number,
  _moveY: number,
  minLimit = MIN_LIMIT,
): Partial<Rect> {
  const width = itemInfo.width - moveX;
  if (width >= Math.min(minLimit, itemInfo.width)) {
    return { width, left: itemInfo.left + moveX };
  }
  return {};
}

/** 右边中点拖拽 */
export function dealCR(
  itemInfo: Rect,
  moveX: number,
  _moveY: number,
  minLimit = MIN_LIMIT,
): Partial<Rect> {
  const width = itemInfo.width + moveX;
  if (width >= Math.min(minLimit, itemInfo.width)) {
    return { width };
  }
  return {};
}

/** 左下角拖拽 */
export function dealBL(
  itemInfo: Rect,
  moveX: number,
  moveY: number,
  minLimit = MIN_LIMIT,
): Partial<Rect> {
  const styleInfo: Partial<Rect> = {};
  const width = itemInfo.width - moveX;
  const height = itemInfo.height + moveY;

  if (width >= Math.min(minLimit, itemInfo.width)) {
    Object.assign(styleInfo, { width, left: itemInfo.left + moveX });
  }
  if (height >= Math.min(minLimit, itemInfo.height)) {
    Object.assign(styleInfo, { height });
  }
  return styleInfo;
}

/** 下边中点拖拽 */
export function dealBC(
  itemInfo: Rect,
  _moveX: number,
  moveY: number,
  minLimit = MIN_LIMIT,
): Partial<Rect> {
  const height = itemInfo.height + moveY;
  if (height >= Math.min(minLimit, itemInfo.height)) {
    return { height };
  }
  return {};
}

/** 右下角拖拽（新建热区时用：宽高同时增大） */
export function dealBR(
  itemInfo: Rect,
  moveX: number,
  moveY: number,
  minLimit = MIN_LIMIT,
): Partial<Rect> {
  const styleInfo: Partial<Rect> = {};
  const width = itemInfo.width + moveX;
  const height = itemInfo.height + moveY;

  if (width >= Math.min(minLimit, itemInfo.width)) {
    Object.assign(styleInfo, { width });
  }
  if (height >= Math.min(minLimit, itemInfo.height)) {
    Object.assign(styleInfo, { height });
  }
  return styleInfo;
}

/** 默认导出保留原调用方式（`import _ from "@/views/shop/hotzone/utils"`） */
const hotzoneUtils = {
  MIN_LIMIT,
  DECIMAL_PLACES,
  getMultiple,
  decimalPoint,
  getOffset,
  getPageX,
  getPageY,
  getDistanceX,
  getDistanceY,
  handleEgdeCollisions,
  dealEdgeValue,
  dealTL,
  dealTC,
  dealTR,
  dealCL,
  dealCR,
  dealBL,
  dealBC,
  dealBR,
};

export default hotzoneUtils;
