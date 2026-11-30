import { describe, expect, it, vi, beforeEach } from "vitest";

vi.mock("element-plus", () => {
  return {
    ElMessage: {
      success: vi.fn((msg: string) => msg),
      error: vi.fn((msg: string) => msg),
      warning: vi.fn((msg: string) => msg),
      info: vi.fn((msg: string) => msg),
    },
    ElMessageBox: {
      confirm: vi.fn(() => Promise.resolve()),
      alert: vi.fn(() => Promise.resolve()),
      close: vi.fn(),
    },
  };
});

import { ElMessage, ElMessageBox } from "element-plus";
import { Message, Modal, Notice } from "./message";

describe("Message", () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it("字符串内容直接透传", () => {
    Message.success("ok");
    expect(ElMessage.success).toHaveBeenCalledWith("ok");
  });

  it("兼容 { content } 对象", () => {
    Message.error({ content: "失败" });
    expect(ElMessage.error).toHaveBeenCalledWith("失败");
  });
});

describe("Notice", () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it("open 按 type 分发，缺省走 info", () => {
    Notice.open({ type: "warning", desc: "注意" });
    expect(ElMessage.warning).toHaveBeenCalledWith("注意");
    Notice.open({ title: "提示" });
    expect(ElMessage.info).toHaveBeenCalledWith("提示");
  });
});

describe("Modal", () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it("confirm 调用 ElMessageBox.confirm", async () => {
    await Modal.confirm({ title: "提示", content: "确认？" });
    expect(ElMessageBox.confirm).toHaveBeenCalled();
  });

  it("remove 关闭 MessageBox", () => {
    Modal.remove();
    expect(ElMessageBox.close).toHaveBeenCalled();
  });
});
