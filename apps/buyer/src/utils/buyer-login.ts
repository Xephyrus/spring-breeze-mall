/**
 * 买家端内部链接跳转（首页装修、列表等共用）。
 *
 * 商品详情新开标签，其余站内页面在当前页打开；外链仍新开。
 *
 * 链接来源有两种形态：
 * - 路径：`/goods-detail?id=1`、`/home`
 * - 路由名：`goodsDetail`（装修器「选择链接」回填的就是路由名，没有前导斜杠）
 *
 * 两种形态都要能识别成「商品详情」。
 */
import type { Router, RouteLocationRaw } from "vue-router";

/** 需要新开标签的路由名 */
const NEW_TAB_ROUTE_NAMES = ["goodsDetail", "pointGoodsDetail"];

/** 需要新开标签的路径（kebab 与 camel 两种历史写法都认） */
const NEW_TAB_PATHS = ["/goods-detail", "/point-goods-detail", "/goodsDetail", "/pointGoodsDetail"];

function isExternalLink(url: string): boolean {
  return /^https?:\/\//i.test(url) || url.startsWith("//");
}

/**
 * 是否是「路由名」形态：没有前导斜杠、不是外链、不带查询串。
 *
 * 装修器回填的 `goodsDetail` / `pointGoodsDetail` 属于这种。
 */
function isRouteName(url: string): boolean {
  return (
    url.charAt(0) !== "/" &&
    !isExternalLink(url) &&
    !url.includes("?") &&
    !url.includes("#")
  );
}

function normalizeInternal(url: string): string {
  return url.charAt(0) === "/" ? url : `/${url}`;
}

function pathnameOf(url: string): string {
  return normalizeInternal(url).split("?")[0].split("#")[0];
}

export function shouldOpenNewTab(url: string): boolean {
  if (!url) return false;
  if (isExternalLink(url)) return true;
  if (isRouteName(url)) return NEW_TAB_ROUTE_NAMES.includes(url);
  const path = pathnameOf(url);
  return NEW_TAB_PATHS.indexOf(path) !== -1;
}

export function openLink(url: string, router: Router): void | Promise<unknown> {
  if (!url) return;
  if (isExternalLink(url)) {
    window.open(url, "_blank");
    return;
  }
  // 路由名按 name 解析；路径按 path 解析
  const target: RouteLocationRaw = isRouteName(url) ? { name: url } : normalizeInternal(url);
  if (shouldOpenNewTab(url)) {
    window.open(router.resolve(target).href, "_blank");
    return;
  }
  return router.push(target);
}
