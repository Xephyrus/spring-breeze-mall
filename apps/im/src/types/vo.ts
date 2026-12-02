/**
 * im 端的领域类型（会话 / 消息 / 联系人等）。
 *
 * 之前 `types/loose.ts` 用一个等于 `any` 的别名兜底，等于关闭检查；
 * 这里给出真实形状，字段只能来自后端契约与页面实际用法。
 * API 边界的 `unknown` 用本文件的 `asVo` / `asArray` 等收窄。
 */

/** id 既可能是字符串也可能是数字 */
export type Id = string | number;

/** 把 unknown 收成普通对象（非对象返回空对象） */
export function asObject(value: unknown): Record<string, unknown> {
  return value !== null && typeof value === "object" && !Array.isArray(value)
    ? (value as Record<string, unknown>)
    : {};
}

/** 把 unknown 断言为具体 VO（API 边界） */
export function asVo<T extends object>(value: unknown): T {
  return asObject(value) as T;
}

/** 把 unknown 收成数组 */
export function asArray<T = unknown>(value: unknown): T[] {
  return Array.isArray(value) ? (value as T[]) : [];
}

/** 把 unknown 收成字符串 */
/** 把 unknown 收成 id（字符串或数字） */
export function asId(value: unknown): string | number | undefined {
  if (typeof value === "string" || typeof value === "number") return value;
  if (value == null) return undefined;
  const inner = asObject(value).id;
  return typeof inner === "string" || typeof inner === "number" ? inner : undefined;
}

export function asString(value: unknown, fallback = ""): string {
  if (value == null) return fallback;
  return String(value);
}

/** 把 unknown 收成数字 */
export function asNumber(value: unknown, fallback = 0): number {
  const n = Number(value);
  return Number.isFinite(n) ? n : fallback;
}


/** 店铺资料（客服端聊天右侧「店铺信息」） */
export interface StoreSummary {
  id?: Id;
  storeName?: string;
  storeLogo?: string;
  storeDesc?: string;
  selfOperated?: boolean | number | string;
  storeAddressPath?: string;
  storeAddressDetail?: string;
  /** 店铺评分（描述 / 服务 / 时效） */
  descriptionScore?: number | string;
  serviceScore?: number | string;
  deliveryScore?: number | string;
}

/** 分享给客服的商品信息 */
export interface ShareGoodsInfo {
  id?: Id;
  goodsId?: Id;
  storeId?: Id;
  goodsName?: string;
  thumbnail?: string;
  price?: number | string;
  /** 本地标记：是否已发送过 */
  btnHide?: number;
}

/** 订单里的一行商品 */
export interface ChatOrderItem {
  image?: string;
  name?: string;
  goodsPrice?: number | string;
}

/** 分享给客服的订单信息 */
export interface ChatOrderRow {
  sn?: string;
  orderStatus?: string;
  orderItems?: ChatOrderItem[];
  /** 分享订单时带的聚合信息 */
  groupImages?: string[];
  groupName?: string;
  paymentTime?: string;
  flowPrice?: number | string;
  /** 本地标记：是否已发送过 */
  btnHide?: number;
}

/** 最近浏览（足迹）行 */
export interface FootPrintRow {
  id?: Id;
  goodsId?: Id;
  goodsName?: string;
  thumbnail?: string;
  price?: number | string;
  /** 本地标记：是否已发送过 */
  btnHide?: number;
}


/** 表情包分组（聊天表情面板左侧导航） */
export interface EmoticonTab {
  emoticon_id?: string;
  name?: string;
}

/** 图片表情（有 media_id，发送时用 id 而不是文本） */
export interface EmoticonMediaItem {
  media_id?: string;
  url?: string;
}

/** 选中表情后抛给编辑器的事件载荷 */
export interface EmoticonSelectedPayload {
  /** 1 = 文本表情，2 = 图片表情 */
  type: 1 | 2;
  value: string;
}


/** 分片上传列表里的一项（聊天里发文件时左侧进度面板） */
export interface UploadFileItem {
  /** 后端返回的文件哈希，用来定位同一条记录 */
  hashName?: string;
  originalFile?: File;
  filename?: string;
  /** 0 等待上传 / 1 上传中 / 2 上传完成 / 3 网络异常 */
  status?: number;
  progress?: number;
  filesize?: string;
  filetype?: string;
  datetime?: string;
  ext?: string;
  forms?: FormData[];
  successNum?: number;
  isDelete?: boolean;
  /** 历史遗留字段（代码里判断的是 isDelte 这个拼写） */
  isDelte?: boolean;
}

/** 分片信息接口返回 */
export interface FileSplitInfo {
  hash_name?: string;
  split_size?: number;
}

/** 分片上传接口返回 */
export interface FileMergeInfo {
  is_file_merge?: boolean;
  hash?: string;
}


/** 合并转发里的文件信息 */
export interface ForwardRecordFile {
  /** 1 图片 / 2 音频 / 3 视频 / 4 其它文件 */
  file_type?: number;
  file_url?: string;
  file_name?: string;
  file_size?: number;
}

/** 合并转发里的代码块 */
export interface ForwardRecordCode {
  code?: string;
  code_lang?: string;
}

/** 合并转发里的一条消息 */
export interface ForwardRecord {
  id?: Id;
  avatar?: string;
  nickname?: string;
  nickname_remarks?: string;
  created_at?: string;
  /** 1 文本 / 2 文件 / 4 代码块 */
  msg_type?: number;
  content?: string;
  file?: ForwardRecordFile;
  code_block?: ForwardRecordCode;
}


/** 搜索面板左侧的联系人（好友 / 群组统一结构） */
export interface SearchContact {
  id?: Id;
  /** 1 好友 / 2 群组 */
  type: number;
  avatar?: string;
  name?: string;
}

/** 搜索到的一条聊天记录（比合并转发多 forward / vote 两类） */
export interface SearchRecord {
  id?: Id;
  avatar?: string;
  nickname?: string;
  nickname_remarks?: string;
  created_at?: string;
  /** 1 文本 / 2 文件 / 3 合并转发 / 4 代码块 / 5 群投票 */
  msg_type?: number;
  content?: string;
  file?: ForwardRecordFile;
  code_block?: ForwardRecordCode;
  /** 合并转发：里面是一组消息 */
  forward?: SearchRecord[];
  /** 群投票载荷 */
  vote?: VotePayload;
}

/** 投票选项定义（后端是 { key, value } 形式） */
export interface VoteAnswerOption {
  key?: string | number;
  value?: string;
}

/** 群投票的题目信息 */
export interface VoteDetail {
  /** 0 单选 / 1 多选 */
  answer_mode?: number;
  /** 可选项数 */
  answer_num?: number;
  /** 已参与人数 */
  answered_num?: number;
  answer_option?: VoteAnswerOption[];
}

/** 投票统计：count 为总票数，options 是「选项 key → 票数」 */
export interface VoteStatistics {
  count?: number;
  options?: Record<string, number>;
}

/** 群投票载荷 */
export interface VotePayload {
  title?: string;
  detail?: VoteDetail;
  statistics?: VoteStatistics;
  /** 已投票用户 id 列表 */
  vote_users?: Array<string | number>;
}


/** 群邀请消息里的用户 */
export interface InviteUser {
  id?: Id;
  nickname?: string;
}

/** 群邀请消息（入群 / 退群 / 踢人）载荷 */
export interface InvitePayload {
  /** 1 邀请入群 / 2 主动退群 / 3 踢出群聊 */
  type?: number;
  operate_user?: InviteUser;
  users?: InviteUser[];
}

/** 合并转发消息载荷 */
export interface ForwardPayload {
  num?: number;
  list?: Array<{ nickname?: string; text?: string }>;
}


/** 系统表情包分组（编辑器「添加表情包」列表） */
export interface SysEmoticonGroup {
  id?: Id;
  name?: string;
  /** 封面 / 首张图 */
  url?: string;
  /** 列表里展示的封面（后端字段名是 icon） */
  icon?: string;
  /** 0 未添加 / 1 已添加 */
  status?: number;
  count?: number;
  emoticon_list?: Array<{ url?: string; media_id?: string }>;
}

/**
 * API 返回值的宽松类型（**全仓唯一允许的宽松点**）。
 *
 * 后端返回的 JSON 形状由契约决定、且会随版本扩容，逐个接口写 VO 成本高、收益低。
 * 所以 **api 边界**统一用它：
 * - 允许按需读取任意字段（读出来是 `unknown`，不会静默变成 any）；
 * - 需要具体形状时，调用方用 `asVo<T>` / `asPage<T>` / `asArray<T>` 收窄。
 *
 * 注意：它只用于 api 边界。业务类型（领域 VO、组件 props、store 状态）仍然禁止万能类型 ——
 * 那是真正会被到处读写、也最该有约束的地方。
 */
export type ApiPayload = Record<string, unknown>;
