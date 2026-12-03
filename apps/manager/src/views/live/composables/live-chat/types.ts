/**
 * 直播间聊天（IM）相关的公共类型与常量。
 *
 * 这些类型原先散落在 `use-chat.ts` 顶部，拆模块后集中到这里，
 * 让 format-message / message-list / scroll / connection 各自只依赖类型，不反向依赖组合式函数。
 */

/** 消息列表最多保留的条数（超出后按方向裁剪） */
export const MAX_MESSAGE_COUNT = 100;

/** 管理端在 IM 里的固定登录账号 */
export const ADMIN_IM_USER_ID = "admin";

/** 直播间详情：本模块只透传给 resolveImConfigFromDetail */
export type LiveDetailLike = Record<string, unknown>;

/** 当前管理员信息（登录后由后端返回） */
export type AdminUserInfo = {
  nickName?: string;
  username?: string;
  face?: string;
};

/** IM 原始消息：按本模块用到的字段取子集 */
export type ImRawMessage = {
  ID?: string;
  type?: string;
  from?: string;
  nick?: string;
  avatar?: string;
  time?: number;
  payload?: { text?: string; data?: string };
};

/** 组件内部渲染用的聊天消息 */
export type ChatMessage = {
  username: string;
  message: string;
  avatar: string | null;
  messageId?: string;
  time?: number;
  type?: string;
  isSystem: boolean;
};

/** 新增消息的位置 */
export type AddMode = "append" | "prepend";

/** 列表滚动信息 */
export type ScrollDetail = {
  scrollTop: number;
  scrollHeight: number;
  clientHeight: number;
};

/**
 * IM 实例：只声明本模块用到的能力。
 * 腾讯云 SDK 自带类型体积大且版本耦合强，这里按需收窄，避免引入整个 SDK 类型。
 */
export type ImChatInstance = {
  on: (event: string, handler: (payload: unknown) => void) => void;
  off: (event: string, handler: (payload: unknown) => void) => void;
  setLogLevel: (level: number) => void;
  login: (options: {
    userID: string;
    userSig: string;
  }) => Promise<{ data: { repeatLogin?: boolean } }>;
  logout?: () => Promise<unknown>;
  updateMyProfile: (profile: Record<string, unknown>) => Promise<unknown>;
  joinGroup: (options: { groupID: string; type: string }) => Promise<unknown>;
  getMessageList: (params: {
    conversationID: string;
    direction: number;
    nextReqMessageID?: string;
  }) => Promise<{
    data: {
      messageList: ImRawMessage[];
      nextReqMessageID: string;
      isCompleted: boolean;
    };
  }>;
};
