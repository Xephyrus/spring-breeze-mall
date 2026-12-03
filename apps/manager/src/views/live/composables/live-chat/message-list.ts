import { ref } from "vue";
import { MAX_MESSAGE_COUNT } from "./types";
import type { AddMode, ChatMessage } from "./types";

/**
 * 消息列表：负责去重、按时间排序、以及超出上限时的裁剪。
 *
 * 从 useChat 里抽出来的原因：这段逻辑有明确的输入输出（加一条消息、列表状态变化），
 * 与 IM 连接、滚动无关，单独成模块后可以直接单测。
 *
 * 裁剪方向是刻意的：
 * - `append`（新收到的消息）超出上限时**从头删**，保留最新；
 * - `prepend`（翻页加载的旧消息）超出上限时**从尾删**，保留最新。
 * 两种模式最终都只保留"最新 100 条"，然后统一按时间排序。
 */
export function createMessageList() {
  const messageList = ref<ChatMessage[]>([]);

  function addMessageToList(message: ChatMessage, mode: AddMode = "append") {
    const exists = messageList.value.some((item) => item.messageId === message.messageId);
    if (exists) {
      return;
    }

    if (mode === "append") {
      messageList.value.push(message);
      if (messageList.value.length > MAX_MESSAGE_COUNT) {
        const removeCount = messageList.value.length - MAX_MESSAGE_COUNT;
        messageList.value.splice(0, removeCount);
      }
    } else {
      messageList.value.unshift(message);
      if (messageList.value.length > MAX_MESSAGE_COUNT) {
        const removeCount = messageList.value.length - MAX_MESSAGE_COUNT;
        messageList.value.splice(-removeCount, removeCount);
      }
    }

    messageList.value.sort((a, b) => (a.time ?? 0) - (b.time ?? 0));
  }

  /** 清空列表（重新初始化 IM 时用，避免上一场直播的消息残留） */
  function resetMessageList() {
    messageList.value = [];
  }

  return { messageList, addMessageToList, resetMessageList };
}
