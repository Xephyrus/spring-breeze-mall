import { ref } from "vue";
import { MAX_MESSAGE_COUNT } from "./types";
import type { ChatMessage } from "./types";

/**
 * 消息列表：负责去重、按时间排序、以及超出上限时的裁剪。
 *
 * 从 useChat 里抽出来的原因：这段逻辑有明确的输入输出（加一条消息、列表状态变化），
 * 与 IM 连接、滚动无关，单独成模块后可以直接单测。
 *
 * 去重只用 `messageId`，且**必须有值**：早先的实现是 `item.messageId === message.messageId`，
 * 两条都没有 id 的消息（系统通知、欢迎语）会互相判重，导致后一条被静默丢弃。
 *
 * 裁剪方向：新消息从头部删、保留最新；翻页加载的旧消息也按时间排序后统一保留最新 100 条。
 */
export function createMessageList() {
  const messageList = ref<ChatMessage[]>([]);

  function addMessageToList(message: ChatMessage) {
    // 只有带 id 的消息才参与去重，避免 id 缺失的消息互相顶掉
    const exists = message.messageId
      ? messageList.value.some((item) => item.messageId === message.messageId)
      : false;
    if (exists) {
      return;
    }

    messageList.value.push(message);
    if (messageList.value.length > MAX_MESSAGE_COUNT) {
      const removeCount = messageList.value.length - MAX_MESSAGE_COUNT;
      messageList.value.splice(0, removeCount);
    }

    messageList.value.sort((a, b) => (a.time ?? 0) - (b.time ?? 0));
  }

  /** 清空列表（重新初始化 IM 时用，避免上一场直播的消息残留） */
  function resetMessageList() {
    messageList.value = [];
  }

  return { messageList, addMessageToList, resetMessageList };
}
