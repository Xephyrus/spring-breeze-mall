import { useTalkStore } from "@/stores/talk";
import router from "@/router";
import { ServeCreateTalkList } from "@/api/chat";
import type { TalkItem } from "@/stores/types";
import { asNumber, asString, asVo } from "@/types/vo";

const KEY_INDEX_NAME = "sendMessageIndexName";
/** 旧键名：改名前的会话索引缓存，读取一次后迁移 */
const LEGACY_KEY_INDEX_NAME = "send_message_index_name";

/** 通过对话索引查找对话列表下标 */
export function findTalkIndex(indexName: string): number {
  return useTalkStore().items.findIndex((item) => item.indexName === indexName);
}

/** 通过对话索引查找对话列表 */
export function findTalk(indexName: string): TalkItem | undefined {
  return useTalkStore().items.find((item) => item.indexName === indexName);
}

/**
 * 后端会话列表返回的行（`/im/talk/list` → `ImTalkVO`）。
 *
 * 这里显式写出字段，是因为它就是「后端契约」与「前端模型」的衔接点：
 * 改后端字段只需要改这一个地方，不用在 store 和组件里到处找。
 */
export interface TalkSourceRow {
  id?: string;
  userId?: string;
  /** 是否置顶 */
  top?: boolean | number;
  /** 是否禁用（拉黑） */
  disable?: boolean;
  name?: string;
  face?: string;
  /** 店铺客服会话标记 */
  storeFlag?: boolean;
  lastTalkTime?: string | number;
  lastTalkMessage?: string;
  lastMessageType?: string;
  unread?: number;
  /** 会话类型：1 私聊 / 2 群聊（列表接口不带，推送记录里可能带） */
  talkType?: number | string;
}

/** 格式化后的会话项（在 TalkItem 基础上补齐可编辑字段） */
export interface FormattedTalkItem extends TalkItem {
  id: string;
  disable: boolean;
  face: string;
  lastTalkTime: number | string;
  name: string;
  top: boolean;
  draftText: string;
  isOnline: number;
  talkType: number;
  receiverId: string | number;
  /** 机器人会话标记 */
  isRobot?: number | string;
  /** 免打扰标记：0 正常 / 1 免打扰 */
  isDisturb?: number;
  /** 好友备注名 */
  remarkName?: string;
  /** 是否店铺客服会话（由后端会话参数带出） */
  storeFlag?: boolean;
}

/**
 * 格式化聊天对话列表数据。
 *
 * **不做 `Object.assign` 兜底**：那样后端多返回的字段会直接混进前端模型，
 * 而前端自己拼的字段（indexName / talkType / receiverId）也会变成「看起来像后端字段」。
 * 这里逐个映射，谁来自后端、谁是前端算的一目了然。
 */
export function formatTalkItem(source: unknown = {}): FormattedTalkItem {
  const row = asVo<TalkSourceRow>(source);
  const talkType = Number(row.talkType ?? 1);
  const receiverId = asString(row.userId);

  return {
    // 后端字段
    id: asString(row.id),
    userId: asString(row.userId),
    name: asString(row.name),
    face: asString(row.face),
    top: Boolean(row.top),
    disable: Boolean(row.disable),
    storeFlag: Boolean(row.storeFlag),
    lastTalkTime: row.lastTalkTime ?? "",
    lastTalkMessage: asString(row.lastTalkMessage),
    lastMessageType: asString(row.lastMessageType),
    unread: asNumber(row.unread),
    // 前端维护的字段
    indexName: `${talkType}_${receiverId}`,
    talkType,
    receiverId,
    isOnline: 0,
    draftText: "",
    msgText: "",
  };
}

/** 打开指定对话窗口 */
export function toTalk(talkType: number | string, receiverId: number | string): void {
  ServeCreateTalkList(receiverId).then((raw) => {
    const { code } = raw as { code?: number; data?: unknown };
    if (code === 200) {
      sessionStorage.setItem(KEY_INDEX_NAME, `${talkType}_${receiverId}`);
      router.push({
        path: "/message",
        query: {
          v: new Date().getTime(),
        },
      });
    }
  });
}

/** 获取需要打开的对话索引值（读取后即清除；兼容改名前的旧键） */
export function getCacheIndexName(): string | null {
  const indexName = sessionStorage.getItem(KEY_INDEX_NAME);
  if (indexName) {
    sessionStorage.removeItem(KEY_INDEX_NAME);
    return indexName;
  }

  // 旧键名兼容：读到就迁移到新键并清掉，避免老页面跳转后丢失目标会话
  const legacy = sessionStorage.getItem(LEGACY_KEY_INDEX_NAME);
  if (legacy) {
    sessionStorage.removeItem(LEGACY_KEY_INDEX_NAME);
    return legacy;
  }

  return null;
}
