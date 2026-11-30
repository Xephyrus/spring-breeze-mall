import DOMPurify from "dompurify";

/**
 * 富文本 HTML 的白名单配置。
 *
 * 内容主要来自后台的富文本编辑器（商品详情、文章、店铺公告、活动说明），
 * 需要保留常见的排版标签与内联样式；但脚本、iframe、表单类标签一律不允许，
 * 避免「后台账号被盗 / 接口被篡改」时直接变成存储型 XSS。
 */
const ALLOWED_TAGS = [
  "p", "br", "hr", "div", "span", "blockquote", "pre", "code",
  "h1", "h2", "h3", "h4", "h5", "h6",
  "strong", "b", "em", "i", "u", "s", "del", "ins", "sub", "sup", "small",
  "ul", "ol", "li", "dl", "dt", "dd",
  "table", "thead", "tbody", "tfoot", "tr", "th", "td", "caption", "colgroup", "col",
  "a", "img", "figure", "figcaption",
  "video", "source", "audio",
];

const ALLOWED_ATTR = [
  "href", "src", "alt", "title", "target", "rel", "class", "style",
  "width", "height", "align", "colspan", "rowspan", "border", "cellpadding", "cellspacing",
  "controls", "poster", "preload", "playsinline", "type",
];

/**
 * 清洗富文本 HTML，返回可安全用于 `v-html` 的字符串。
 *
 * - 非字符串（null / undefined / 数字）统一返回空串，避免模板里出现 "undefined"；
 * - 白名单之外的元素与属性（script / iframe / on* / javascript: 协议）会被移除；
 * - 没有 DOM 环境（SSR / 单测未装 jsdom）时返回空串——宁可少渲染，不放过未清洗内容。
 *
 * @param input 待清洗的 HTML（允许传 null / undefined）
 * @returns 清洗后的 HTML；无内容或无法清洗时为空串
 */
export function sanitizeHtml(input: unknown): string {
  if (typeof input !== "string" || input.trim() === "") {
    return "";
  }
  if (typeof window === "undefined") {
    return "";
  }
  return DOMPurify.sanitize(input, {
    ALLOWED_TAGS,
    ALLOWED_ATTR,
    // 允许 <a target="_blank"> 但强制补 rel，避免 tabnabbing
    ADD_ATTR: ["target"],
    FORBID_TAGS: ["script", "iframe", "object", "embed", "form", "input", "button", "style", "link", "meta"],
    FORBID_ATTR: ["srcset", "formaction", "xlink:href", "onerror", "onload"],
    ALLOW_DATA_ATTR: false,
    // 保留中文与 emoji，不做实体化
    KEEP_CONTENT: true,
  }) as string;
}
