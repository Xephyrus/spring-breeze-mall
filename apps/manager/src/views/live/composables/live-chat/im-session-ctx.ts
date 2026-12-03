import type { MaybeRef, Ref } from "vue";
import type { AdminUserInfo, ChatMessage, ImChatInstance, LiveDetailLike } from "./types";

/** 不进 Vue 响应式的会话可变字段（登录去重、历史是否已拉） */
export type ImSessionFlags = {
  loginPromise: Promise<{ data: { repeatLogin?: boolean } }> | null;
  historyLoaded: boolean;
};

/**
 * IM 连接各子模块共享的显式依赖包。
 * 用参数传递代替巨型闭包，避免闸门把外层 useImConnection 算成几百行。
 */
export type ImSessionCtx = {
  chat: Ref<ImChatInstance | null>;
  groupID: Ref<string>;
  isLoadingHistory: Ref<boolean>;
  imReady: Ref<boolean>;
  initError: Ref<string>;
  flags: ImSessionFlags;
  liveId: MaybeRef<string | number | undefined>;
  userInfo: AdminUserInfo | null | undefined;
  liveDetail: MaybeRef<LiveDetailLike | undefined>;
  addMessageToList: (message: ChatMessage) => void;
  resetMessageList: () => void;
  scrollToBottom: (force?: boolean) => void;
  onMessageReceived: (event: unknown) => void;
};
