import type { MaybeRef } from "vue";
import { createMessageList } from "./live-chat/message-list";
import { useChatScroll } from "./live-chat/scroll";
import { useImConnection } from "./live-chat/connection";
import { formatReceivedMessage, isDisplayableMessage } from "./live-chat/format-message";
import type { AdminUserInfo, ImRawMessage, LiveDetailLike } from "./live-chat/types";

/**
 * 直播间聊天能力的门面。
 *
 * 具体职责已拆到 live-chat/ 下：
 * - connection.ts：IM 连接、登录、入群、拉历史、事件与清理
 * - message-list.ts：去重、按时间排序、超出上限裁剪
 * - scroll.ts：贴底判定、滚到底、未读清零
 * - format-message.ts / types.ts：消息格式化与公共类型
 *
 * 对外返回的字段保持不变（live-chat-panel.vue 依赖其中 11 个）。
 */
export function useChat(
  liveId: MaybeRef<string | number | undefined>,
  userInfo: AdminUserInfo | null | undefined,
  liveDetail: MaybeRef<LiveDetailLike | undefined>,
) {
  const { messageList, addMessageToList, resetMessageList } = createMessageList();

  const {
    chatListRef,
    bottomAnchorRef,
    isAtBottom,
    unreadCount,
    scrollToBottom,
    scrollToBottomAndClearUnread,
    onScroll,
    resetScrollState,
  } = useChatScroll(messageList);

  /** 清列表同时复位贴底/未读，供 IM 重新初始化使用 */
  function resetSessionMessages() {
    resetMessageList();
    resetScrollState();
  }

  /**
   * 收到 IM 消息：格式化后入列表。
   *
   * 是否滚动 / 是否累加未读，取决于用户当前是否贴着底部：
   * - 贴底：跟随最新消息（清空未读并滚到底）；
   * - 已上滑：**不动视图、不强制回底**，只把未读数 +1，由"N 条新消息"提示用户。
   * 早先的实现无条件把 isAtBottom 置 true 并把未读清零，导致未读徽标永远不出现。
   * 重复 messageId（SDK 重投）不得再加未读或触发滚动。
   */
  function onMessageReceived(event: unknown) {
    const msgList = (event as { data?: ImRawMessage[] } | undefined)?.data ?? [];

    msgList.forEach((message) => {
      const formattedMessage = formatReceivedMessage(message);
      if (!isDisplayableMessage(formattedMessage)) {
        return;
      }

      const added = addMessageToList(formattedMessage);
      if (!added) {
        return;
      }

      if (isAtBottom.value) {
        unreadCount.value = 0;
        scrollToBottom(true);
      } else {
        unreadCount.value += 1;
      }
    });
  }

  const {
    chat,
    groupID,
    imReady,
    initError,
    isLoadingHistory,
    initTencentIm,
    setGroupID,
    cleanup,
  } = useImConnection({
    liveId,
    userInfo,
    liveDetail,
    addMessageToList,
    resetMessageList: resetSessionMessages,
    scrollToBottom,
    onMessageReceived,
  });

  return {
    chat,
    groupID,
    messageList,
    chatListRef,
    bottomAnchorRef,
    isAtBottom,
    unreadCount,
    isLoadingHistory,
    imReady,
    initError,
    initTencentIm,
    scrollToBottom,
    scrollToBottomAndClearUnread,
    onScroll,
    setGroupID,
    cleanup,
  };
}
