/**
 * im 端 store 共享类型。
 *
 * 这些结构大多来自后端推送/查询的松散 JSON（字段命名有 camelCase 也有 snake_case，
 * 属上游历史风格），因此统一用「必填核心字段 + 索引签名」的方式声明，
 * 既给出可用的类型提示，又不因为后端多返回字段就报错。
 */
/** 聊天记录（对话气泡）—— text 可能是纯文本，也可能是商品/订单等结构化 JSON */
export interface TalkRecord {
  id?: string | number;
  createTime: string;
  fromUser?: string | number;
  toUser: string | number;
  isRead: boolean;
  /** 历史数据里既有数字枚举也有字符串枚举 */
  messageType: string | number;
  talkId?: string | number;
  /** MESSAGE/PICTURE 为 string；GOODS/ORDER 等为对象 */
  text: unknown;
  float: string;
  /** 前端本地标记：该条消息是否因断网未发送成功 */
  webSocketStatus?: boolean;
  invite?: unknown;
  /** 群邀请里携带的对端信息（部分推送直接平铺在记录上） */
  userId?: string | number;
  name?: string;
  face?: string;
  is_revoke?: number | string | boolean;
  /** 会话类型（1=私聊 2=群聊），后端推送常用 snake_case */
  talk_type?: number | string;
  /** 接收方 / 发送方 id（部分推送用 snake_case） */
  receiver_id?: string | number;
  user_id?: string | number;
  /** 图片/文件消息的元信息（file_type 等） */
  file?: unknown;
  content?: string;
}

/** 会话列表项 */
export interface TalkItem {
  index_name: string;
  userId: string | number;
  /** 兼容老字段：部分接口把会话对端 id 放在 id 上 */
  id?: string | number;
  nickname?: string;
  /** 会话对端昵称 / 头像（列表接口与推送都会带） */
  name?: string;
  face?: string;
  /** 好友在线状态（来自推送，不持久化） */
  is_online?: number | boolean;
  /** 本地草稿 */
  draft_text?: string;
  unread: number;
  msg_text?: string;
  lastTalkTime?: number | string;
  lastTalkMessage?: string;
  lastMessageType?: string;
  updated_at?: number | string;
  is_top?: number;
}

/** 好友登录状态推送 */
export interface FriendStatus {
  status: number;
  friend_id: number | string;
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
  emoticon_id?: string;
  name?: string;
  list?: EmoticonItem[];
}

/** 单个表情 */
export interface EmoticonItem {
  emoticon_id?: string;
  url?: string;
  /** 兼容老数据：部分表情用 src 而不是 url */
  src?: string;
}

/** 便签标签 */
export interface NoteTag {
  id?: string;
  name?: string;
}
