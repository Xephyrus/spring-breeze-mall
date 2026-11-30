import type { RouteLocationRaw } from "vue-router";
import { FilterXSS, whiteList } from "xss";
import { router } from "@/router/index";

// 富文本 XSS 过滤：默认白名单基础上放行 style 属性（内容由 cssfilter 过滤）
const richTextWhiteList = { ...whiteList };
Object.keys(richTextWhiteList).forEach((tag) => {
  richTextWhiteList[tag] = [...(richTextWhiteList[tag] || []), "style"];
});
const richTextFilter = new FilterXSS({
  whiteList: richTextWhiteList,
  css: true,
});

/** 渲染服务端 HTML 前过滤，配合 v-html 使用：v-html="$filters.xssFilter(html)" */
export function xssFilter(html: string | null | undefined): string {
  return html ? richTextFilter.process(html) : "";
}

export { formatPrice, unitPrice } from "@spring-breeze/shared/money";

export function enCode(v1: string): string {
  const entry: Record<string, string> = {
    "&#39;": "'",
    "&lt;": "<",
    "&gt;": ">",
    "&#40;": "(",
    "&#41;": ")",
  };

  return v1.replace(/(&#39;)|(&lt;)|(&gt;)|(&#40;)|(&#41;)|\s/gi, (matched: string) => {
    return entry[matched] ?? matched;
  });
}

/**
 * 打开详情页面；商家后台固定关闭多标签页内嵌模式，不再读取旧浏览器偏好。
 */
export function customRouterPush(push: RouteLocationRaw): void {
  const url = router.resolve(push);
  window.open(url.href, "_blank");
}

/** 订单来源 */
export function clientTypeWay(val: string): string {
  if (val === "H5") {
    return "移动端";
  } else if (val === "PC") {
    return "PC端";
  } else if (val === "WECHAT_MP") {
    return "小程序端";
  } else if (val === "APP") {
    return "移动应用端";
  }
  return val;
}

function padLeftZero(str: string): string {
  return ("00" + str).substr(str.length);
}

/** 处理 unix 时间戳，转换为可阅读时间格式 */
export function unixToDate(unix: number | string | undefined | null, format?: string): string {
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

export function unixWhether(status: string): string | undefined {
  switch (status) {
    case "YES":
      return "是";
    case "NO":
      return "否";
  }
}

export function unixSellerBillStatus(status_code: string): string | undefined {
  switch (status_code) {
    case "OUT":
      return "已出账";
    case "CHECK":
      return "已对账";
    case "PAY":
      return "已结算";
    case "COMPLETE":
      return "已完成";
  }
}

export function unixSwitchStatus(status_code: string): string | undefined {
  switch (status_code) {
    case "OPEN":
      return "开启";
    case "CLOSE":
      return "关闭";
  }
}

export { secrecyMobile } from "@spring-breeze/shared/privacy";

export function formatDate(date: Date, fmt: string): string {
  if (/(y+)/.test(fmt)) {
    fmt = fmt.replace(RegExp.$1, (date.getFullYear() + "").substr(4 - RegExp.$1.length));
  }
  const o: Record<string, number> = {
    "M+": date.getMonth() + 1,
    "d+": date.getDate(),
    "h+": date.getHours(),
    "m+": date.getMinutes(),
    "s+": date.getSeconds(),
  };
  for (const k in o) {
    if (new RegExp(`(${k})`).test(fmt)) {
      const str = String(o[k]);
      fmt = fmt.replace(RegExp.$1, RegExp.$1.length === 1 ? str : padLeftZero(str));
    }
  }
  return fmt;
}

/** 楼层装修里保存的链接结构 */
export type DecorLinkItem = {
  ___type?: string;
  id?: string | number;
  goodsId?: string | number;
  allId?: string | number;
  url?: string;
  title?: string;
};

/** 楼层装修，选择链接处理跳转方式 */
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
    case "marketing":
      url = `/seckill?id=${item.id}`;
      break;
    case "pages":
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
          url = item.url ?? "";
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
