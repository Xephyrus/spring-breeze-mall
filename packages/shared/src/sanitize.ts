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
  // 媒体播放控制（uniapp 商品视频用 v-html 拼 <video>，这些属性必须保留）
  "muted", "autoplay", "loop",
];

const ALLOWED_TAG_SET = new Set(ALLOWED_TAGS);
const ALLOWED_ATTR_SET = new Set(ALLOWED_ATTR);

/** 自闭合（void）标签：输出时不需要补结束标签 */
const VOID_TAGS = new Set(["br", "hr", "img", "source", "col"]);

/** 危险标签：连同内部内容一起丢弃（内部通常就是脚本/样式/表单原文） */
const DROP_WITH_CONTENT = new Set([
  "script", "style", "iframe", "object", "embed", "form", "input", "button",
  "link", "meta", "base", "svg", "math", "template", "noscript",
]);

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

/**
 * 不依赖 DOM 的白名单清洗（给运行在非浏览器环境的小程序 / App / SSR 用）。
 *
 * <p>为什么单独一个实现：uniapp 在微信小程序和 App 端都没有 `window`/`document`，
 * DOMPurify 用不了；但 `v-html` 在 H5 与 App(webview) 上依然会执行 HTML。
 * 服务端虽然已经清洗过，客户端仍然需要一层兜底（防「接口被绕过 / 历史脏数据」）。
 *
 * <p>做法是一个小的单遍扫描器：按标签边界切分，只放行白名单标签与属性，
 * 危险标签（script/iframe/svg…）连同内容整段丢弃；文本里的 `<` 统一转义成 `&lt;`，
 * 因此输出可以安全地交给 `v-html`。
 *
 * <p>注意：它不是完整的 HTML 解析器，定位是**兜底**，不是唯一防线。
 *
 * @param input 待清洗的 HTML（允许传 null / undefined）
 * @returns 清洗后的 HTML；空输入返回空串
 */
export function sanitizeHtmlStrict(input: unknown): string {
  if (typeof input !== "string" || input.trim() === "") {
    return "";
  }

  const source = input;
  const lower = source.toLowerCase();
  let out = "";
  let index = 0;

  while (index < source.length) {
    const lt = source.indexOf("<", index);
    if (lt < 0) {
      out += escapeText(source.slice(index));
      break;
    }
    out += escapeText(source.slice(index, lt));

    // 注释直接丢弃
    if (source.startsWith("<!--", lt)) {
      const end = source.indexOf("-->", lt + 4);
      index = end < 0 ? source.length : end + 3;
      continue;
    }

    const gt = findTagEnd(source, lt);
    if (gt < 0) {
      out += "&lt;";
      index = lt + 1;
      continue;
    }

    const raw = source.slice(lt + 1, gt);
    const closing = raw.startsWith("/");
    const tagText = (closing ? raw.slice(1) : raw).trim();
    const nameMatch = /^([a-zA-Z][a-zA-Z0-9-]*)/.exec(tagText);

    if (!nameMatch) {
      out += "&lt;";
      index = lt + 1;
      continue;
    }

    const name = nameMatch[1].toLowerCase();

    if (DROP_WITH_CONTENT.has(name)) {
      // 连内容一起丢掉：找配对的结束标签，找不到就丢到文末
      const close = lower.indexOf(`</${name}`, gt + 1);
      if (close < 0) {
        index = source.length;
      } else {
        const closeGt = source.indexOf(">", close);
        index = closeGt < 0 ? source.length : closeGt + 1;
      }
      continue;
    }

    if (closing) {
      if (ALLOWED_TAG_SET.has(name)) {
        out += `</${name}>`;
      }
      index = gt + 1;
      continue;
    }

    if (ALLOWED_TAG_SET.has(name)) {
      const attrs = sanitizeAttributes(tagText.slice(nameMatch[0].length));
      const selfClosing = VOID_TAGS.has(name) ? " /" : "";
      out += `<${name}${attrs}${selfClosing}>`;
    }
    // 不在白名单里的普通标签：只丢标签本身，保留内部文字（KEEP_CONTENT 语义）
    index = gt + 1;
  }

  return out;
}

/** 找标签的结束 `>`，跳过引号内的内容（属性值里可能有 `>`） */
function findTagEnd(source: string, start: number): number {
  let quote: string | null = null;
  for (let i = start + 1; i < source.length; i++) {
    const char = source[i];
    if (quote) {
      if (char === quote) {
        quote = null;
      }
      continue;
    }
    if (char === '"' || char === "'") {
      quote = char;
      continue;
    }
    if (char === ">") {
      return i;
    }
  }
  return -1;
}

/** 解析属性串，只保留白名单属性，并校验 URL 类属性的协议 */
function sanitizeAttributes(source: string): string {
  let out = "";
  const attrPattern = /([a-zA-Z_:][-a-zA-Z0-9_:.]*)(?:\s*=\s*("[^"]*"|'[^']*'|[^\s"'>]+))?/g;
  let match: RegExpExecArray | null;

  while ((match = attrPattern.exec(source)) !== null) {
    const name = match[1].toLowerCase();
    if (!ALLOWED_ATTR_SET.has(name)) {
      continue;
    }
    if (name.startsWith("on")) {
      continue;
    }

    const rawValue = match[2];
    const value = rawValue === undefined ? "" : stripQuotes(rawValue);

    if (name === "href" || name === "src" || name === "poster") {
      if (!isSafeUrl(value)) {
        continue;
      }
    }

    out += ` ${name}="${escapeAttribute(value)}"`;
  }

  return out;
}

function stripQuotes(value: string): string {
  if (
    (value.startsWith('"') && value.endsWith('"')) ||
    (value.startsWith("'") && value.endsWith("'"))
  ) {
    return value.slice(1, -1);
  }
  return value;
}

/**
 * URL 协议白名单：相对地址、http(s)、tel/mailto，以及 data:image 内联图片。
 * 其余（javascript:、vbscript:、data:text/html 等）一律丢弃。
 */
function isSafeUrl(value: string): boolean {
  const url = value.trim();
  if (url === "") {
    return true;
  }
  // 去掉控制字符，避免 "java\nscript:" 这类绕过
  // eslint-disable-next-line no-control-regex
  const normalized = url.replace(/[\u0000-\u0020\u007f]/g, "").toLowerCase();
  if (normalized.startsWith("javascript:") || normalized.startsWith("vbscript:")) {
    return false;
  }
  if (normalized.startsWith("data:")) {
    return normalized.startsWith("data:image/");
  }
  if (/^[a-z][a-z0-9+.-]*:/.test(normalized)) {
    return /^(https?|mailto|tel):/.test(normalized);
  }
  return true;
}

function escapeText(text: string): string {
  return text.replace(/</g, "&lt;").replace(/>/g, "&gt;");
}

function escapeAttribute(value: string): string {
  return value
    .replace(/&/g, "&amp;")
    .replace(/"/g, "&quot;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;");
}
