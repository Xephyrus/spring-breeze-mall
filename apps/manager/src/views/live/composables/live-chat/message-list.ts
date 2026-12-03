import { ref } from "vue";
import { MAX_MESSAGE_COUNT } from "./types";
import type { ChatMessage } from "./types";

/**
 * 消息列表：负责去重、按时间排序、以及超出上限时的裁剪。
 *
 * 从 useChat 里抽出来的原因：这段逻辑有明确的输入输出（加一条消息、列表状态变化），
 * 与 IM 连接、滚动无关，单独成模块后可以直接单测。
 *
 * 去重只用「有值的 messageId」：早先 `item.messageId === message.messageId` 在两边都是
 * undefined 时成立，无 id 的系统通知会互相顶掉。
 *
 * 裁剪必须先按时间排序再从头删：若先删再排，乱序插入一条更旧的消息时会误删「次旧、仍该保留」
 * 的条目，反而留下更旧的那条。
 */
export function createMessageList() {
  const messageList = ref<ChatMessage[]>([]);

  /** @returns 是否真正写入列表（重复 id 时为 false，供未读计数避免误加） */
  function addMessageToList(message: ChatMessage): boolean {
    const id = message.messageId;
    if (id != null && id !== "") {
      const exists = messageList.value.some((item) => item.messageId === id);
      if (exists) {
        return false;
      }
    }

    messageList.value.push(message);
    messageList.value.sort((a, b) => (a.time ?? 0) - (b.time ?? 0));

    if (messageList.value.length > MAX_MESSAGE_COUNT) {
      const removeCount = messageList.value.length - MAX_MESSAGE_COUNT;
      messageList.value.splice(0, removeCount);
    }

    // 若因「更旧于窗口」被裁掉，视为未写入（避免未读数对看不见的消息 +1）
    return messageList.value.includes(message);
  }

  /** 清空列表（重新初始化 IM 时用，避免上一场直播的消息残留） */
  function resetMessageList() {
    messageList.value = [];
  }

  return { messageList, addMessageToList, resetMessageList };
}
