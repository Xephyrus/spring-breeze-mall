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

    it("描述现状：两条都没有 messageId 时也只保留一条", () => {
      const { messageList, addMessageToList } = createMessageList();

      addMessageToList(msg(undefined, 1, "第一条"));
      addMessageToList(msg(undefined, 2, "第二条"));

      expect(messageList.value).toHaveLength(1);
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
    it("append 超过 100 条时从头裁剪，保留最新", () => {
      const { messageList, addMessageToList } = createMessageList();

      for (let i = 0; i < 105; i++) addMessageToList(msg(`m${i}`, i, `第${i}条`));

      expect(messageList.value).toHaveLength(100);
      expect(messageList.value[0].message).toBe("第5条");
      expect(messageList.value[99].message).toBe("第104条");
    });

    it("描述现状：prepend 超过 100 条时删的是「插入前数组的末尾元素」，最终留下早期 99 条 + 最后插入的那条", () => {
      const { messageList, addMessageToList } = createMessageList();

      for (let i = 0; i < 105; i++) addMessageToList(msg(`p${i}`, i, `第${i}条`), "prepend");

      expect(messageList.value).toHaveLength(100);
      // 每次 prepend 都先 unshift 再删末尾（此时尚未排序），于是丢掉的是上一轮的末尾元素，
      // 结果既不是"最新 100 条"也不是"最早 100 条"。prepend 目前没有调用方（见 F5）。
      expect(messageList.value[0].message).toBe("第0条");
      expect(messageList.value[98].message).toBe("第98条");
      expect(messageList.value[99].message).toBe("第104条");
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
