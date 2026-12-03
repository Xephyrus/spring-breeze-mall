import { describe, expect, it, vi } from "vitest";

/**
 * `formatReceivedMessage()` 的分支测试。
 *
 * 这个函数决定了一条 IM 消息在聊天面板里长什么样，分支多且都有真实场景；
 * 拆分重构时它是"必须保持逐字等价"的部分，所以用表驱动把每种输入的行为钉死。
 */

vi.mock("@tencentcloud/chat", () => ({
  default: {
    TYPES: {
      MSG_TEXT: "TIMTextElem",
      MSG_CUSTOM: "TIMCustomElem",
    },
  },
}));

async function load() {
  const mod = await import("./format-message");
  return mod.formatReceivedMessage;
}

async function loadHelpers() {
  return import("./format-message");
}

describe("formatReceivedMessage", () => {
  describe("用户名与头像", () => {
    it("优先用 nick，其次 from，最后兜底「用户」", async () => {
      const format = await load();

      expect(
        format({ type: "TIMTextElem", nick: "甲", from: "u1", payload: { text: "x" } }).username,
      ).toBe("甲");
      expect(format({ type: "TIMTextElem", from: "u1", payload: { text: "x" } }).username).toBe(
        "u1",
      );
      expect(format({ type: "TIMTextElem", payload: { text: "x" } }).username).toBe("用户");
    });

    it("保留原始头像，缺省时给 null", async () => {
      const format = await load();

      expect(
        format({ type: "TIMTextElem", avatar: "https://a/1.png", payload: { text: "x" } }).avatar,
      ).toBe("https://a/1.png");
      expect(format({ type: "TIMTextElem", payload: { text: "x" } }).avatar).toBeNull();
    });
  });

  describe("系统来源", () => {
    it("from 为 @TIM#SYSTEM 时标记系统消息，并清空头像", async () => {
      const format = await load();

      const result = format({
        type: "TIMTextElem",
        from: "@TIM#SYSTEM",
        avatar: "https://a/1.png",
        payload: { text: "直播已开始" },
      });

      expect(result).toMatchObject({
        username: "系统消息",
        message: "直播已开始",
        avatar: null,
        isSystem: true,
      });
    });
  });

  describe("消息体", () => {
    it("文本消息取 payload.text，缺省为空串", async () => {
      const format = await load();

      expect(format({ type: "TIMTextElem", payload: { text: "你好" } }).message).toBe("你好");
      expect(format({ type: "TIMTextElem" }).message).toBe("");
    });

    it("自定义消息从 JSON 的 content 取内容", async () => {
      const format = await load();

      const result = format({
        type: "TIMCustomElem",
        from: "u1",
        nick: "甲",
        payload: { data: JSON.stringify({ content: "系统通知" }) },
      });

      expect(result).toMatchObject({ message: "系统通知", username: "系统消息", isSystem: true });
    });

    it("自定义消息 JSON 合法但没有 content 时回落「系统消息」", async () => {
      const format = await load();

      const result = format({ type: "TIMCustomElem", payload: { data: "{}" } });

      expect(result).toMatchObject({ message: "系统消息", isSystem: true });
    });

    it("自定义消息 JSON 非法时也回落「系统消息」，不抛异常", async () => {
      const format = await load();

      const result = format({ type: "TIMCustomElem", payload: { data: "{不是 JSON" } });

      expect(result).toMatchObject({ message: "系统消息", username: "系统消息", isSystem: true });
    });

    it("未知类型统一显示欢迎语，且不标记为系统消息", async () => {
      const format = await load();

      const result = format({ type: "TIMImageElem", from: "u1", nick: "甲" });

      expect(result).toMatchObject({ message: "欢迎加入直播间", username: "甲", isSystem: false });
    });
  });

  describe("透传字段", () => {
    it("messageId / time / type 原样带出", async () => {
      const format = await load();

      const result = format({
        ID: "m1",
        type: "TIMTextElem",
        time: 1730000000000,
        payload: { text: "x" },
      });

      expect(result.messageId).toBe("m1");
      expect(result.time).toBe(1730000000000);
      expect(result.type).toBe("TIMTextElem");
    });
  });
});

describe("isDisplayableMessage", () => {
  it("空/空白非系统丢弃；有文案或系统消息保留", async () => {
    const { isDisplayableMessage } = await loadHelpers();
    const base = { username: "u", avatar: null, isSystem: false };

    expect(isDisplayableMessage({ ...base, message: "" })).toBe(false);
    expect(isDisplayableMessage({ ...base, message: "   " })).toBe(false);
    expect(isDisplayableMessage({ ...base, message: "hi" })).toBe(true);
    expect(isDisplayableMessage({ ...base, message: "", isSystem: true })).toBe(true);
  });
});
