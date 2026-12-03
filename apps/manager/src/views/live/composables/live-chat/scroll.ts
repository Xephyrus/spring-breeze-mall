import { nextTick, ref } from "vue";
import { watch, type Ref } from "vue";
import type { ChatMessage, ScrollDetail } from "./types";

/**
 * 聊天列表的滚动行为：贴底判定、滚到底、未读数清零。
 *
 * 从 useChat 抽出的原因：这一组逻辑只依赖"消息列表长度"与两个 DOM 引用，
 * 与 IM 连接无关，单独成模块后可以脱离 SDK 单测。
 */
export function useChatScroll(messageList: Ref<ChatMessage[]>) {
  const chatListRef = ref<HTMLElement | null>(null);
  const bottomAnchorRef = ref<HTMLElement | null>(null);
  const isAtBottom = ref(true);
  const unreadCount = ref(0);

  /**
   * 滚到底部。
   *
   * 这里刻意"多跑几遍"（立即、下一帧、50ms、150ms）：图片/表情加载会改变高度，
   * 只滚一次经常停在半路。这是既有的折中做法，保持不变。
   */
  function scrollToBottom(force: boolean = false) {
    if (!force && !isAtBottom.value) {
      return;
    }

    nextTick(() => {
      const run = () => {
        const anchor = bottomAnchorRef.value;
        if (anchor?.scrollIntoView) {
          anchor.scrollIntoView({ block: "end" });
        }
        const el = chatListRef.value;
        if (el) {
          el.scrollTop = el.scrollHeight;
        }
      };

      run();
      requestAnimationFrame(run);
      setTimeout(run, 50);
      setTimeout(run, 150);
    });
  }

  watch(
    () => messageList.value.length,
    () => {
      if (isAtBottom.value) {
        scrollToBottom(true);
      }
    },
  );

  /** 依据滚动位置更新"是否在底部"，回到底部时清空未读 */
  function checkIfAtBottom(scrollDetail: ScrollDetail) {
    const { scrollTop, scrollHeight, clientHeight } = scrollDetail;
    const isNearBottom = scrollTop + clientHeight >= scrollHeight - 10;

    if (isNearBottom && !isAtBottom.value) {
      isAtBottom.value = true;
      unreadCount.value = 0;
    } else if (!isNearBottom && isAtBottom.value) {
      isAtBottom.value = false;
    }
  }

  function onScroll() {
    const el = chatListRef.value;
    if (!el) {
      return;
    }

    checkIfAtBottom({
      scrollTop: el.scrollTop,
      scrollHeight: el.scrollHeight,
      clientHeight: el.clientHeight,
    });
  }

  /** 点"N 条新消息"时调用：清未读并回到底部 */
  function scrollToBottomAndClearUnread() {
    unreadCount.value = 0;
    isAtBottom.value = true;
    scrollToBottom(true);
  }

  /**
   * 切换直播间 / 重新 init 时重置阅读位置。
   * 只清 messageList 不够：历史里 force 滚底不会改 isAtBottom，未读徽标会残留且新消息不再跟随。
   */
  function resetScrollState() {
    unreadCount.value = 0;
    isAtBottom.value = true;
  }

  return {
    chatListRef,
    bottomAnchorRef,
    isAtBottom,
    unreadCount,
    scrollToBottom,
    scrollToBottomAndClearUnread,
    onScroll,
    resetScrollState,
  };
}
