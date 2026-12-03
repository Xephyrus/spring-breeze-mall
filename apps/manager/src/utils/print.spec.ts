import { afterEach, describe, expect, it, vi } from "vitest";
import { printElement } from "./print";

describe("printElement", () => {
  afterEach(() => {
    document.body.innerHTML = "";
    vi.useRealTimers();
  });

  it("找不到节点时不抛错、不挂 iframe", () => {
    printElement("missing-id");
    expect(document.querySelectorAll("iframe")).toHaveLength(0);
  });

  it("title 中的 HTML 特殊字符应转义进 <title>", () => {
    vi.useFakeTimers();
    const host = document.createElement("div");
    host.id = "print-host";
    host.innerHTML = "<p>body</p>";
    document.body.appendChild(host);

    const write = vi.fn();
    const fakeDoc = { open: vi.fn(), write, close: vi.fn() };
    const fakeWin = {
      document: fakeDoc,
      focus: vi.fn(),
      print: vi.fn(),
    };
    const iframe = document.createElement("iframe");
    Object.defineProperty(iframe, "contentWindow", { value: fakeWin });
    const createEl = document.createElement.bind(document);
    vi.spyOn(document, "createElement").mockImplementation((tag: string) => {
      if (tag === "iframe") return iframe;
      return createEl(tag);
    });

    printElement("print-host", `发货单</title><script>alert(1)</script>`);

    expect(write).toHaveBeenCalledTimes(1);
    const html = String(write.mock.calls[0][0]);
    expect(html).toContain("<title>发货单&lt;/title&gt;&lt;script&gt;alert(1)&lt;/script&gt;</title>");
    expect(html).not.toContain("<title>发货单</title><script>");
  });
});
