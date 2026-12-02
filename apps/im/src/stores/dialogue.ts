import { defineStore } from "pinia";
import type { TalkRecord } from "./types";

/** 推送/局部更新用的松散记录（历史调用常只传部分字段） */
/** 插入对话记录时的入参：TalkRecord 的宽松版本（字段可选） */
export type TalkRecordInput = Partial<TalkRecord>;

/** 切换会话时传入的参数 */
export interface DialogueSwitchPayload {
  talkType: number | string;
  receiverId: number | string;
  isRobot?: number | string;
}

export const useDialogueStore = defineStore("dialogue", {
  state: (): {
    /** 对话来源[1:私聊;2:群聊] */
    talkType: number;
    /** 接收者ID */
    receiverId: number;
    isRobot: number;
    /** 聊天记录 */
    records: TalkRecord[];
    /** ws 是否掉线（无输出状态） */
    webSocketWithOut: boolean;
    /** 对话索引（talkType + '_' + receiverId） */
    indexName: string | null;
  } => ({
    talkType: 0,
    receiverId: 0,
    isRobot: 0,
    records: [
      {
        id: "",
        createTime: "",
        toUser: "",
        isRead: false,
        messageType: "",
        talkId: "",
        text: "",
        float: "",
      },
    ],
    webSocketWithOut: false,
    indexName: null,
  }),
  actions: {
    // 设置 ws 状态
    SET_WS_STATUS(resource: boolean): void {
      this.webSocketWithOut = resource;
    },

    // 更新对话（切换会话时清空并重置索引）
    UPDATE_DIALOGUE_MESSAGE(resource: DialogueSwitchPayload): void {
      this.records = [];
      this.talkType = parseInt(String(resource.talkType));
      this.receiverId = parseInt(String(resource.receiverId));
      this.isRobot = parseInt(String(resource.isRobot ?? 0));

      /**
       * receiverId 就是好友 id
       * 比如 a 和 b 聊天，receiverId = b 的 id
       */
      this.indexName = (resource.talkType || 1) + "_" + resource.receiverId;
    },

    // 数组头部压入对话记录
    UNSHIFT_DIALOGUE(records: TalkRecord[]): void {
      if (this.records.length > 0) {
        this.records.unshift(...records);
      } else {
        this.records.push(...records);
      }
    },

    // 推送单条对话记录（带上当前 ws 状态）
    PUSH_DIALOGUE(record: TalkRecordInput): void {
      const next = { ...record, webSocketStatus: this.webSocketWithOut } as TalkRecord;
      this.records.push(next);
    },

    // 更新对话记录
    UPDATE_DIALOGUE(resource: TalkRecordInput): void {
      const target = this.records.find((item) => item.id === resource.id);
      if (target) Object.assign(target, resource);
    },

    // 删除对话记录
    DELETE_DIALOGUE(index: number): void {
      this.records.splice(index, 1);
    },

    BATCH_DELETE_DIALOGUE(ids: Array<string | number>): void {
      ids.forEach((recordId) => {
        // eslint-disable-next-line eqeqeq -- 前后端 id 类型不一致（string vs number），需宽松比较
        const index = this.records.findIndex((item) => item.id == recordId);
        if (index >= 0) this.records.splice(index, 1);
      });
    },

    // 整体替换对话记录
    SET_DIALOGUE(records: TalkRecord[]): void {
      this.records = records;
    },
  },
});
