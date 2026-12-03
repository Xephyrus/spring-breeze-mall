import type { MaybeRef } from "vue";
import { createMessageList } from "./live-chat/message-list";
import { useChatScroll } from "./live-chat/scroll";
import { useImConnection } from "./live-chat/connection";
import { formatReceivedMessage } from "./live-chat/format-message";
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
  } = useChatScroll(messageList);

  /** 收到 IM 消息：格式化后入列表，并把视图标记为贴底、清空未读 */
  function onMessageReceived(event: unknown) {
    const msgList = (event as { data?: ImRawMessage[] } | undefined)?.data ?? [];

    msgList.forEach((message) => {
      const formattedMessage = formatReceivedMessage(message);
      if (!formattedMessage.message?.trim() && !formattedMessage.isSystem) {
        return;
      }

      addMessageToList(formattedMessage);
      isAtBottom.value = true;
      unreadCount.value = 0;
      scrollToBottom(true);
    });
  }

  const {
    chat,
    groupID,
    imReady,
    initError,
    isLoadingHistory,
    hasMoreHistory,
    initTencentIm,
    setGroupID,
    cleanup,
  } = useImConnection({
    liveId,
    userInfo,
    liveDetail,
    addMessageToList,
    resetMessageList,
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
    hasMoreHistory,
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
