/**
 * im 端 store 共享类型。
 *
 * 命名约定见 `docs/naming-convention.md`：**代码层一律 camelCase**。
 *
 * 这里只声明「前端自己维护的字段」；来自后端的结构在 `types/vo.ts` 里描述，
 * 两者的衔接点是 `utils/talk.ts` 的 `formatTalkItem()`（显式映射，不用 Object.assign）。
 */
/** 聊天记录（对话气泡）—— text 可能是纯文本，也可能是商品/订单等结构化 JSON */
export interface TalkRecord {
  id?: string | number;
  /** 消息创建时间（后端字段 createTime） */
  createTime: string;
  fromUser?: string | number;
  toUser: string | number;
  isRead: boolean;
  /** 历史数据里既有数字枚举也有字符串枚举 */
  messageType: string | number;
  talkId?: string | number;
  /** MESSAGE/PICTURE 为 string；GOODS/ORDER 等为对象 */
  text: unknown;
  /** 气泡方向：left / right */
  float: string;
  /** 前端本地标记：该条消息是否因断网未发送成功 */
  webSocketStatus?: boolean;
  /** 群邀请消息载荷（群邀请 / 退群 / 踢人） */
  invite?: unknown;
  /** 群邀请里携带的对端信息（部分推送直接平铺在记录上） */
  userId?: string | number;
  name?: string;
  face?: string;
  /** 是否已撤回（1 表示已撤回，历史数据里也有布尔与字符串） */
  isRevoke?: number | string | boolean;
  /** 会话类型（1=私聊 2=群聊） */
  talkType?: number | string;
  /** 接收方 / 发送方 id */
  receiverId?: string | number;
  /** 图片/文件消息的元信息（fileType 等） */
  file?: unknown;
  content?: string;
}

/** 会话列表项（后端 `/im/talk/list` 返回 ImTalkVO，字段为驼峰） */
export interface TalkItem {
  /** 前端生成的会话索引：`${talkType}_${receiverId}` */
  indexName: string;
  userId: string | number;
  /** 兼容老字段：部分接口把会话对端 id 放在 id 上 */
  id?: string | number;
  nickname?: string;
  /** 会话对端昵称 / 头像（列表接口与推送都会带） */
  name?: string;
  face?: string;
  /** 好友在线状态（来自推送，不持久化） */
  isOnline?: number | boolean;
  /** 本地草稿 */
  draftText?: string;
  unread: number;
  /** 会话最后一条消息文本 */
  msgText?: string;
  lastTalkTime?: number | string;
  lastTalkMessage?: string;
  lastMessageType?: string;
  /** 是否置顶（后端 ImTalkVO.top） */
  top?: number | boolean;
}

/** 好友登录状态推送 */
export interface FriendStatus {
  status: number;
  friendId: number | string;
}

/** 用户会话档案（缓存到 localStorage） */
export interface UserProfile {
  id: string | number;
  name: string;
  face?: string;
}

/** 用户设置（本地缓存） */
export interface UserSettings {
  themeMode: boolean;
  themeBagImg: string;
  themeColor: string;
  notifyCueTone: boolean;
  keyboardEventNotify: boolean;
}

/** 表情包分组 */
export interface EmoticonGroup {
  emoticonId?: string;
  name?: string;
  list?: EmoticonItem[];
}

/** 单个表情 */
export interface EmoticonItem {
  emoticonId?: string;
  url?: string;
  /** 兼容老数据：部分表情用 src 而不是 url */
  src?: string;
}

/** 便签标签 */
export interface NoteTag {
  id?: string;
  name?: string;
}
