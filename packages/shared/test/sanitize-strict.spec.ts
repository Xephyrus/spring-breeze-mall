import { describe, expect, it } from "vitest";
import { sanitizeHtmlStrict } from "../src/sanitize";

/**
 * 不依赖 DOM 的白名单清洗（uniapp 兜底）。
 *
 * 与 `sanitizeHtml`（DOMPurify）互补：小程序 / App 端没有 `window`，
 * 但 `v-html` 在 H5 与 App(webview) 依然会执行 HTML，所以需要这个纯 TS 版本。
 */
describe("sanitizeHtmlStrict", () => {
  it("保留正常富文本结构", () => {
    const input = '<p>你好 <strong>世界</strong></p><ul><li>a</li></ul>';
    expect(sanitizeHtmlStrict(input)).toBe(input);
  });

  it("script 标签连同内容一起丢弃", () => {
    const out = sanitizeHtmlStrict('<p>hi</p><script>alert(1)</script><p>ok</p>');
    expect(out).toBe("<p>hi</p><p>ok</p>");
    expect(out).not.toContain("alert");
  });

  it("未闭合的 script 丢到文末，不会把后文当正文", () => {
    const out = sanitizeHtmlStrict('<p>a</p><script>alert(1)<p>b</p>');
    expect(out).toBe("<p>a</p>");
  });

  it("剥离事件属性与 style 里的表达式", () => {
    const out = sanitizeHtmlStrict('<img src="a.png" onerror="alert(1)"><p onclick="x()">hi</p>');
    expect(out).not.toContain("onerror");
    expect(out).not.toContain("onclick");
    expect(out).toContain('src="a.png"');
  });

  it("剥离 javascript: / vbscript: / data:text 链接", () => {
    expect(sanitizeHtmlStrict('<a href="javascript:alert(1)">x</a>')).not.toContain("javascript");
    expect(sanitizeHtmlStrict('<a href="JaVaScRiPt:alert(1)">x</a>')).not.toContain("lert");
    expect(sanitizeHtmlStrict('<a href="java\nscript:alert(1)">x</a>')).not.toContain("script:");
    expect(sanitizeHtmlStrict('<img src="data:text/html;base64,xxx">')).not.toContain("data:text");
  });

  it("允许 http(s)、相对地址与 data:image 内联图", () => {
    expect(sanitizeHtmlStrict('<a href="https://a.com/x">x</a>')).toContain('href="https://a.com/x"');
    expect(sanitizeHtmlStrict('<a href="/pages/x?id=1">x</a>')).toContain('href="/pages/x?id=1"');
    expect(sanitizeHtmlStrict('<img src="data:image/png;base64,AAA">')).toContain("data:image/png");
  });

  it("普通未知标签只丢标签、保留文字", () => {
    expect(sanitizeHtmlStrict("<custom>文字</custom>")).toBe("文字");
  });

  it("iframe / form / svg 整段丢弃", () => {
    const out = sanitizeHtmlStrict('<iframe src="https://evil"></iframe><p>ok</p><svg><script>x</script></svg>');
    expect(out).toBe("<p>ok</p>");
  });

  it("文本里的 < > 被转义，避免被当成标签", () => {
    expect(sanitizeHtmlStrict("5 < 3 > 2")).toBe("5 &lt; 3 &gt; 2");
  });

  it("注释被丢弃", () => {
    expect(sanitizeHtmlStrict("<p>a</p><!-- 注释 --><p>b</p>")).toBe("<p>a</p><p>b</p>");
  });

  it("空输入返回空串", () => {
    expect(sanitizeHtmlStrict("")).toBe("");
    expect(sanitizeHtmlStrict(null)).toBe("");
    expect(sanitizeHtmlStrict(123)).toBe("");
  });

  it("幂等：清洗结果再清洗一次不变", () => {
    const once = sanitizeHtmlStrict('<p class="a">x <strong>y</strong></p>');
    expect(sanitizeHtmlStrict(once)).toBe(once);
  });

  it("支持 uniapp 里的 span 高亮与 img 表情", () => {
    expect(sanitizeHtmlStrict('<span style="color:#E93323">关键字</span>')).toBe(
      '<span style="color:#E93323">关键字</span>'
    );
    expect(sanitizeHtmlStrict("<img src='https://res.wx.qq.com/a.gif'>")).toContain(
      'src="https://res.wx.qq.com/a.gif"'
    );
  });
  it("保留商品视频需要的属性（muted / autoplay / loop / playsinline）", () => {
    const out = sanitizeHtmlStrict(
      '<video muted="muted" style="width:100%;" src="https://a.com/v.mp4" autoplay loop playsinline=""></video>'
    );
    expect(out).toContain("<video");
    expect(out).toContain("muted");
    expect(out).toContain("autoplay");
    expect(out).toContain("loop");
    expect(out).toContain("playsinline");
    expect(out).toContain('src="https://a.com/v.mp4"');
  });
});
