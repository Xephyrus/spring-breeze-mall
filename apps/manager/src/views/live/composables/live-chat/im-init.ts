import { unref } from "vue";
import TencentCloudChat from "@tencentcloud/chat";
import { errorMessage } from "./format-message";
import { resolveImCredentials, type ImAuth } from "./im-auth";
import type { ImEvents } from "./im-events";
import type { ImHistory } from "./im-history";
import type { ImSessionCtx } from "./im-session-ctx";
import type { ImChatInstance } from "./types";

export function createImInit(
  ctx: ImSessionCtx,
  events: ImEvents,
  auth: ImAuth,
  history: ImHistory,
) {
  function resetSessionState() {
    ctx.imReady.value = false;
    ctx.resetMessageList();
    ctx.flags.loginPromise = null;
    ctx.flags.historyLoaded = false;
    ctx.isLoadingHistory.value = false;
  }

  /** 初始化失败或清理时拆掉半成品实例，避免继续收事件 */
  function teardownChatInstance() {
    if (!ctx.chat.value) return;
    events.detachChatEvents(ctx.chat.value);
    try {
      ctx.chat.value.logout?.();
    } catch (error) {
      console.warn("IM logout error:", error);
    }
    ctx.chat.value = null;
  }

  async function initTencentIm() {
    // 先校验再清会话：凭证/群组失败时不得抹掉上一场仍在看的消息（历史实现会先 reset）
    if (!ctx.groupID.value) {
      const fallbackGroupId = unref(ctx.liveId);
      if (fallbackGroupId) {
        ctx.groupID.value = `${fallbackGroupId}`;
      }
    }
    if (!ctx.groupID.value) {
      ctx.initError.value = "直播间群组 ID 不存在";
      return;
    }

    const credentials = resolveImCredentials(unref(ctx.liveDetail) || {});
    if (!credentials.ok) {
      ctx.initError.value = credentials.error;
      return;
    }

    ctx.initError.value = "";
    resetSessionState();

    if (ctx.chat.value) {
      events.detachChatEvents(ctx.chat.value);
      try {
        await ctx.chat.value.logout?.();
      } catch (error) {
        console.warn("IM logout error:", error);
      }
      ctx.chat.value = null;
    }

    const chatInstance = TencentCloudChat.create({
      SDKAppID: credentials.sdkAppId,
    }) as unknown as ImChatInstance;
    ctx.chat.value = chatInstance;
    chatInstance.setLogLevel(1);
    events.attachChatEvents(chatInstance);

    try {
      await auth.loginChat(credentials.userSig);
      await auth.waitForSdkReady();
      await history.joinGroupAndLoadHistory();
    } catch (error) {
      // 保留 loginChat 等已写入的更具体错误，避免被「初始化失败」盖掉
      ctx.initError.value = ctx.initError.value || errorMessage(error, "IM 初始化失败");
      console.warn("initTencentIm error:", error);
      teardownChatInstance();
    }
  }

  function cleanup() {
    resetSessionState();
    teardownChatInstance();
  }

  return { resetSessionState, initTencentIm, cleanup };
}
