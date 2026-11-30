/**
 * 商家端全局过滤器（挂在 `app.config.globalProperties.$filters`）。
 *
 * 富文本一律走 `sanitizeHtml`（packages/shared 的 DOMPurify 白名单）：
 * 历史上这里用的是 `xss` 包，和 web 端其它应用的清洗规则不一致；
 * 现在统一到一份实现，`xssFilter` 仅作为兼容别名保留。
 */
import type { RouteLocationRaw } from "vue-router";
import { sanitizeHtml } from "@spring-breeze/shared";
import { router } from "@/router/index";

export { formatPrice, unitPrice } from "@spring-breeze/shared/money";
export { secrecyMobile } from "@spring-breeze/shared/privacy";

/**
 * 富文本清洗（兼容旧调用）。
 *
 * @deprecated 模板里直接用 `$sanitizeHtml(x)` 即可；这里保留是为了不破坏老代码
 */
export function xssFilter(html: unknown): string {
  return sanitizeHtml(html);
}

/** 把 HTML 实体还原成字符（&#39; → '、&lt; → < 等），空格保持不变 */
export function enCode(v1: string): string {
  const entry: Record<string, string> = {
    "&#39;": "'",
    "&lt;": "<",
    "&gt;": ">",
    "&#40;": "(",
    "&#41;": ")",
  };
  return v1.replace(/(&#39;)|(&lt;)|(&gt;)|(&#40;)|(&#41;)|\s/gi, ($0) => entry[$0] || $0);
}

/**
 * 打开详情页面（新标签）。
 *
 * 商家后台固定关闭多标签页内嵌模式，不再读取旧浏览器偏好。
 */
export function customRouterPush(push: RouteLocationRaw): void {
  const url = router.resolve(push);
  window.open(url.href, "_blank");
}

/** 订单来源文案 */
export function clientTypeWay(val?: string): string | undefined {
  switch (val) {
    case "H5":
      return "移动端";
    case "PC":
      return "PC端";
    case "WECHAT_MP":
      return "小程序端";
    case "APP":
      return "移动应用端";
    default:
      return val;
  }
}

/** 秒级时间戳 → 可阅读时间（空值返回空串，老数据常见） */
export function unixToDate(unix?: number | string | null, format?: string): string {
  if (unix === undefined || unix === null || unix === "") return "";
  let _format = format || "yyyy-MM-dd hh:mm:ss";
  const d = new Date(Number(unix) * 1000);
  const o: Record<string, number> = {
    "M+": d.getMonth() + 1,
    "d+": d.getDate(),
    "h+": d.getHours(),
    "m+": d.getMinutes(),
    "s+": d.getSeconds(),
    "q+": Math.floor((d.getMonth() + 3) / 3),
    S: d.getMilliseconds(),
  };
  if (/(y+)/.test(_format)) {
    _format = _format.replace(RegExp.$1, (d.getFullYear() + "").substr(4 - RegExp.$1.length));
  }
  for (const k in o) {
    if (!new RegExp("(" + k + ")").test(_format)) continue;
    const value = String(o[k]);
    _format = _format.replace(RegExp.$1, RegExp.$1.length === 1 ? value : padLeftZero(value));
  }
  return _format;
}

/** YES / NO → 是 / 否 */
export function unixWhether(status: string): string | undefined {
  switch (status) {
    case "YES":
      return "是";
    case "NO":
      return "否";
    default:
      return undefined;
  }
}

/** 商家账单状态 */
export function unixSellerBillStatus(statusCode: string): string | undefined {
  switch (statusCode) {
    case "OUT":
      return "已出账";
    case "CHECK":
      return "已对账";
    case "PAY":
      return "已结算";
    case "COMPLETE":
      return "已完成";
    default:
      return undefined;
  }
}

/** 开关状态 */
export function unixSwitchStatus(statusCode: string): string | undefined {
  switch (statusCode) {
    case "OPEN":
      return "开启";
    case "CLOSE":
      return "关闭";
    default:
      return undefined;
  }
}

function padLeftZero(str: string): string {
  return ("00" + str).substr(str.length);
}

/** Date → 指定格式字符串 */
export function formatDate(date: Date, fmt: string): string {
  let result = fmt;
  if (/(y+)/.test(result)) {
    result = result.replace(RegExp.$1, (date.getFullYear() + "").substr(4 - RegExp.$1.length));
  }
  const o: Record<string, number> = {
    "M+": date.getMonth() + 1,
    "d+": date.getDate(),
    "h+": date.getHours(),
    "m+": date.getMinutes(),
    "s+": date.getSeconds(),
  };
  for (const k in o) {
    if (!new RegExp(`(${k})`).test(result)) continue;
    const str = o[k] + "";
    result = result.replace(RegExp.$1, RegExp.$1.length === 1 ? str : padLeftZero(str));
  }
  return result;
}

/** 装修器「选择链接」回填的链接项 */
export interface DecorLinkItem {
  ___type?: string;
  title?: string;
  url?: string;
  id?: string | number;
  goodsId?: string | number;
  allId?: string | number;
  [key: string]: unknown;
}

/**
 * 楼层装修：把「选择链接」的结果转成跳转地址。
 *
 * 分类依次为 商品、分类、店铺、活动、页面、其他。
 */
export function formatLinkType(item: DecorLinkItem): string {
  let url = "";
  switch (item.___type) {
    case "goods":
      url = `/goodsDetail?skuId=${item.id}&goodsId=${item.goodsId}`;
      break;
    case "category":
      url = `/goodsList?categoryId=${item.allId}`;
      break;
    case "shops":
      url = `/merchant?id=${item.id}`;
      break;
    case "marketing": // 暂无数据，需要后续修改
      url = `/seckill?id=${item.id}`;
      break;
    case "pages": // 暂无数据，需要后续修改
      url = `/article?id=${item.id}`;
      break;
    case "other":
      switch (item.title) {
        case "首页":
          url = "/";
          break;
        case "购物车":
          url = "/cart";
          break;
        case "我的订单":
          url = "/home/MyOrder";
          break;
        case "收藏商品":
          url = "/home/Favorites";
          break;
        case "个人中心":
          url = "/home";
          break;
        case "外部链接":
          url = item.url || "";
          break;
        case "秒杀频道":
          url = "/seckill";
          break;
        case "领券中心":
          url = "/coupon";
          break;
      }
      break;
  }
  return url;
}
