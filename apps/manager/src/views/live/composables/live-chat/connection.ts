import { ref, type MaybeRef } from "vue";
import { createImAuth } from "./im-auth";
import { createImEvents } from "./im-events";
import { createImHistory } from "./im-history";
import { createImInit } from "./im-init";
import type { ImSessionCtx, ImSessionFlags } from "./im-session-ctx";
import type { AdminUserInfo, ChatMessage, ImChatInstance, LiveDetailLike } from "./types";

/**
 * 腾讯云 IM 的连接生命周期门面。
 *
 * 具体职责已拆到同目录：
 * - im-auth.ts：凭证解析、登录、等待 SDK_READY
 * - im-events.ts：事件绑定与 SDK 回调
 * - im-history.ts：入群、首屏历史
 * - im-init.ts：初始化编排与清理
 *
 * 与消息列表、滚动解耦：只通过参数拿到 addMessageToList / scrollToBottom 等。
 */
export interface ImConnectionOptions {
  liveId: MaybeRef<string | number | undefined>;
  userInfo: AdminUserInfo | null | undefined;
  liveDetail: MaybeRef<LiveDetailLike | undefined>;
  addMessageToList: (message: ChatMessage) => void;
  /** 重新初始化 / 清理时清空消息列表（F2：避免上一场直播的消息残留） */
  resetMessageList: () => void;
  scrollToBottom: (force?: boolean) => void;
  /** 收到消息时的处理（由门面提供，避免 connection 反向依赖滚动与列表状态） */
  onMessageReceived: (event: unknown) => void;
}

export function useImConnection({
  liveId,
  userInfo,
  liveDetail,
  addMessageToList,
  resetMessageList,
  scrollToBottom,
  onMessageReceived,
}: ImConnectionOptions) {
  const chat = ref<ImChatInstance | null>(null);
  const groupID = ref("");
  const isLoadingHistory = ref(false);
  const imReady = ref(false);
  const initError = ref("");
  const flags: ImSessionFlags = { loginPromise: null, historyLoaded: false };

  const ctx: ImSessionCtx = {
    chat,
    groupID,
    isLoadingHistory,
    imReady,
    initError,
    flags,
    liveId,
    userInfo,
    liveDetail,
    addMessageToList,
    resetMessageList,
    scrollToBottom,
    onMessageReceived,
  };

  const events = createImEvents(ctx);
  const auth = createImAuth(ctx);
  const history = createImHistory(ctx);
  const { initTencentIm, cleanup } = createImInit(ctx, events, auth, history);

  function setGroupID(id: string) {
    groupID.value = id;
  }

  return {
    chat,
    groupID,
    imReady,
    initError,
    isLoadingHistory,
    initTencentIm,
    setGroupID,
    cleanup,
  };
}
