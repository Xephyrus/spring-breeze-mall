import { describe, expect, it } from "vitest";
import { sanitizeHtml } from "../src/sanitize";

/**
 * 富文本清洗的单元测试。
 *
 * 这些用例对应真实攻击面：后台富文本被塞进 <script> / onerror / javascript: 链接时，
 * 前端渲染必须把它们剥掉，而不是原样 v-html 出去。
 */
describe("sanitizeHtml", () => {
  it("保留正常富文本结构", () => {
    const input = '<p>你好 <strong>世界</strong></p><ul><li>a</li></ul>';
    expect(sanitizeHtml(input)).toBe(input);
  });

  it("剥离 script 标签及其内容", () => {
    const out = sanitizeHtml('<p>hi</p><script>alert(1)</script>');
    expect(out).toBe("<p>hi</p>");
    expect(out).not.toContain("script");
  });

  it("剥离事件属性（onerror / onclick）", () => {
    const out = sanitizeHtml('<img src="x.png" onerror="alert(1)"><a onclick="x()">链接</a>');
    expect(out).not.toContain("onerror");
    expect(out).not.toContain("onclick");
    expect(out).toContain("<img");
    expect(out).toContain("链接");
  });

  it("剥离 javascript: 协议链接", () => {
    const out = sanitizeHtml('<a href="javascript:alert(1)">点我</a>');
    expect(out).not.toContain("javascript:");
  });

  it("剥离 iframe / form / input 等交互标签", () => {
    const out = sanitizeHtml('<iframe src="https://evil"></iframe><form><input></form>');
    expect(out).not.toContain("iframe");
    expect(out).not.toContain("<form");
    expect(out).not.toContain("<input");
  });

  it("保留图片与视频标签", () => {
    const out = sanitizeHtml('<img src="a.png" alt="a"><video src="b.mp4" controls poster="p.png"></video>');
    expect(out).toContain("<img");
    expect(out).toContain("<video");
    expect(out).toContain("controls");
  });

  it("保留内联样式（富文本排版需要）", () => {
    expect(sanitizeHtml('<p style="color: red">红</p>')).toContain("style=");
  });

  it("非字符串与空值返回空串", () => {
    expect(sanitizeHtml(null)).toBe("");
    expect(sanitizeHtml(undefined)).toBe("");
    expect(sanitizeHtml(123)).toBe("");
    expect(sanitizeHtml("")).toBe("");
    expect(sanitizeHtml("   ")).toBe("");
  });

  it("保留中文与 emoji 文本", () => {
    expect(sanitizeHtml("<p>商品😀描述</p>")).toBe("<p>商品😀描述</p>");
  });
});
