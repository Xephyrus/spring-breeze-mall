import { describe, expect, it } from "vitest";
import { createMessageList } from "./message-list";
import type { ChatMessage } from "./types";

/** 造一条消息 */
function msg(id: string | undefined, time: number, text = `m${id}`): ChatMessage {
  return { username: "u", message: text, avatar: null, messageId: id, time, isSystem: false };
}

describe("createMessageList", () => {
  describe("去重", () => {
    it("同 messageId 只保留第一条", () => {
      const { messageList, addMessageToList } = createMessageList();

      addMessageToList(msg("a", 1, "第一次"));
      addMessageToList(msg("a", 1, "第二次"));

      expect(messageList.value).toHaveLength(1);
      expect(messageList.value[0].message).toBe("第一次");
    });

    it("没有 messageId 的消息不参与去重，两条都保留（F1 修复）", () => {
      const { messageList, addMessageToList } = createMessageList();

      addMessageToList(msg(undefined, 1, "系统通知一"));
      addMessageToList(msg(undefined, 2, "系统通知二"));

      expect(messageList.value.map((m) => m.message)).toEqual(["系统通知一", "系统通知二"]);
    });
  });

  describe("排序", () => {
    it("按 time 升序排列，乱序插入也会被纠正", () => {
      const { messageList, addMessageToList } = createMessageList();

      addMessageToList(msg("b", 200, "后"));
      addMessageToList(msg("a", 100, "先"));

      expect(messageList.value.map((m) => m.message)).toEqual(["先", "后"]);
    });

    it("time 缺失按 0 处理，不会抛异常", () => {
      const { messageList, addMessageToList } = createMessageList();

      addMessageToList({
        username: "u",
        message: "无时间",
        avatar: null,
        messageId: "x",
        isSystem: false,
      });
      addMessageToList(msg("y", 5, "有时间"));

      expect(messageList.value.map((m) => m.message)).toEqual(["无时间", "有时间"]);
    });
  });

  describe("上限裁剪", () => {
    it("超过 100 条时从头裁剪，保留最新", () => {
      const { messageList, addMessageToList } = createMessageList();

      for (let i = 0; i < 105; i++) addMessageToList(msg(`m${i}`, i, `第${i}条`));

      expect(messageList.value).toHaveLength(100);
      expect(messageList.value[0].message).toBe("第5条");
      expect(messageList.value[99].message).toBe("第104条");
    });

    it("已满时插入更旧的消息应被丢掉，不得挤掉仍属最新窗口的条目", () => {
      const { messageList, addMessageToList } = createMessageList();

      for (let i = 1; i <= 100; i++) addMessageToList(msg(`m${i}`, i, `第${i}条`));
      // 历史错误顺序是先 splice(0) 再 sort：会删掉 time=1，留下 time=0
      const kept = addMessageToList(msg("old", 0, "更旧"));

      expect(kept).toBe(false);
      expect(messageList.value).toHaveLength(100);
      expect(messageList.value[0].message).toBe("第1条");
      expect(messageList.value[99].message).toBe("第100条");
      expect(messageList.value.some((m) => m.message === "更旧")).toBe(false);
    });

    it("重复 messageId 返回 false 且不改列表", () => {
      const { messageList, addMessageToList } = createMessageList();
      expect(addMessageToList(msg("a", 1, "第一次"))).toBe(true);
      expect(addMessageToList(msg("a", 1, "第二次"))).toBe(false);
      expect(messageList.value).toHaveLength(1);
      expect(messageList.value[0].message).toBe("第一次");
    });
  });

  describe("清空", () => {
    it("resetMessageList 后列表为空", () => {
      const { messageList, addMessageToList, resetMessageList } = createMessageList();
      addMessageToList(msg("a", 1));

      resetMessageList();

      expect(messageList.value).toHaveLength(0);
    });
  });
});
