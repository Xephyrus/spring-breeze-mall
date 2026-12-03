import TencentCloudChat from "@tencentcloud/chat";
import type { ImSessionCtx } from "./im-session-ctx";
import type { ImChatInstance } from "./types";

export function createImEvents(ctx: ImSessionCtx) {
  function updateUserInfo() {
    if (!ctx.chat.value || !ctx.userInfo) {
      return;
    }

    ctx.chat.value.updateMyProfile({
      nick: ctx.userInfo.nickName || ctx.userInfo.username || "管理员",
      avatar: ctx.userInfo.face || "",
      gender: TencentCloudChat.TYPES.GENDER_UNKNOWN,
      allowType: TencentCloudChat.TYPES.ALLOW_TYPE_ALLOW_ANY,
    });
  }

  function onSdkNotReady() {
    ctx.imReady.value = false;
  }

  function onSdkReady() {
    ctx.imReady.value = true;
    updateUserInfo();
  }

  function onKickedOut() {
    ctx.imReady.value = false;
    ctx.initError.value = "IM 已下线，请刷新页面";
  }

  function detachChatEvents(instance: ImChatInstance) {
    instance.off(TencentCloudChat.EVENT.MESSAGE_RECEIVED, ctx.onMessageReceived);
    instance.off(TencentCloudChat.EVENT.SDK_READY, onSdkReady);
    instance.off(TencentCloudChat.EVENT.SDK_NOT_READY, onSdkNotReady);
    instance.off(TencentCloudChat.EVENT.KICKED_OUT, onKickedOut);
  }

  function attachChatEvents(instance: ImChatInstance) {
    instance.on(TencentCloudChat.EVENT.MESSAGE_RECEIVED, ctx.onMessageReceived);
    instance.on(TencentCloudChat.EVENT.SDK_READY, onSdkReady);
    instance.on(TencentCloudChat.EVENT.SDK_NOT_READY, onSdkNotReady);
    instance.on(TencentCloudChat.EVENT.KICKED_OUT, onKickedOut);
  }

  return {
    updateUserInfo,
    onSdkReady,
    onSdkNotReady,
    onKickedOut,
    attachChatEvents,
    detachChatEvents,
  };
}

export type ImEvents = ReturnType<typeof createImEvents>;
