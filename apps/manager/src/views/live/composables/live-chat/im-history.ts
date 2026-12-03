import TencentCloudChat from "@tencentcloud/chat";
import { formatReceivedMessage, isDisplayableMessage } from "./format-message";
import type { ImSessionCtx } from "./im-session-ctx";

export function createImHistory(ctx: ImSessionCtx) {
  async function joinGroup() {
    if (!ctx.chat.value || !ctx.imReady.value || !ctx.groupID.value) {
      return;
    }

    try {
      await ctx.chat.value.joinGroup({
        groupID: ctx.groupID.value,
        type: String(TencentCloudChat.TYPES.GRP_AVCHATROOM),
      });
    } catch (imError) {
      console.warn("joinGroup error:", imError);
      throw imError;
    }
  }

  /**
   * 加载首屏历史消息。
   *
   * 早先的实现留了 nextReqMessageID / hasMoreHistory 的翻页分支，但整个工程里
   * 没有任何地方触发翻页（只有首屏调用一次），属于死代码；顺带那段"拉完历史无条件
   * scrollToBottom(true)"也就永远只在首屏生效，不是 bug。这里把翻页分支删掉，
   * 只保留首屏加载，避免留下误导性的 API。
   */
  async function getHistoryMessageList() {
    if (!ctx.chat.value || !ctx.imReady.value || !ctx.groupID.value) {
      return;
    }
    if (ctx.isLoadingHistory.value || ctx.flags.historyLoaded) {
      return;
    }

    ctx.isLoadingHistory.value = true;

    try {
      const imResponse = await ctx.chat.value.getMessageList({
        conversationID: `GROUP${ctx.groupID.value}`,
        direction: 0,
      });

      imResponse.data.messageList.forEach((msg) => {
        const formatted = formatReceivedMessage(msg);
        if (isDisplayableMessage(formatted)) {
          ctx.addMessageToList(formatted);
        }
      });

      ctx.scrollToBottom(true);
      ctx.flags.historyLoaded = true;
    } catch (imError) {
      console.warn("getMessageList error:", imError);
      throw imError;
    } finally {
      ctx.isLoadingHistory.value = false;
    }
  }

  async function joinGroupAndLoadHistory() {
    if (!ctx.chat.value || !ctx.imReady.value || !ctx.groupID.value) {
      return;
    }
    await joinGroup();
    await getHistoryMessageList();
  }

  return { joinGroup, getHistoryMessageList, joinGroupAndLoadHistory };
}

export type ImHistory = ReturnType<typeof createImHistory>;
