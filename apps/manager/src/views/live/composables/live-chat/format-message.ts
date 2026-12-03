import TencentCloudChat from "@tencentcloud/chat";
import type { ChatMessage, ImRawMessage } from "./types";

/**
 * 把腾讯云 IM 的原始消息转成组件渲染用的 ChatMessage。
 *
 * 这是整个聊天模块里**唯一需要单独验证的纯函数**，几种分支都对应真实场景：
 * - 系统来源（`@TIM#SYSTEM`）：群公告、直播开始/结束通知；
 * - 文本消息：普通聊天；
 * - 自定义消息：后端通过 TIMCustomElem 下发的结构化内容（JSON 里取 content）；
 * - 其它类型：一律当欢迎语，避免未知类型渲染成空白。
 */
export function formatReceivedMessage(message: ImRawMessage): ChatMessage {
  // messageText / username 在下面所有分支都会被赋值，不需要初始值
  let messageText: string;
  let username: string;
  let isSystem = false;

  if (message.from === "@TIM#SYSTEM") {
    username = "系统消息";
    isSystem = true;
  } else {
    username = message.nick || message.from || "用户";
  }

  const avatar = message.avatar || null;
  const textType = TencentCloudChat.TYPES.MSG_TEXT;
  const customType = TencentCloudChat.TYPES.MSG_CUSTOM;

  if (message.type === textType || message.type === "TIMTextElem") {
    messageText = message.payload?.text || "";
  } else if (message.type === customType || message.type === "TIMCustomElem") {
    try {
      const customData = JSON.parse(message.payload?.data ?? "{}") as { content?: string };
      messageText = customData.content || "系统消息";
      username = "系统消息";
      isSystem = true;
    } catch {
      messageText = "系统消息";
      username = "系统消息";
      isSystem = true;
    }
  } else {
    messageText = "欢迎加入直播间";
  }

  return {
    username,
    message: messageText,
    avatar: isSystem ? null : avatar,
    messageId: message.ID,
    time: message.time,
    type: message.type,
    isSystem,
  };
}

/** 统一提取异常信息，兼容 throw 非 Error 的场景 */
export function errorMessage(error: unknown, fallback: string) {
  return error instanceof Error && error.message ? error.message : fallback;
}

/**
 * 是否应进入聊天列表。
 * 空文本且非系统的消息（含纯空白）丢弃；系统消息即使无文案也保留（公告占位）。
 * 实时收消息与拉历史必须共用，避免两条路径行为漂移。
 */
export function isDisplayableMessage(message: ChatMessage): boolean {
  return Boolean(message.message?.trim()) || message.isSystem;
}
