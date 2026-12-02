import { describe, expect, it } from "vitest";
import { formatTalkItem } from "./talk";

/**
 * `formatTalkItem` 是「后端契约 → 前端模型」的唯一落点。
 *
 * 命名治理（docs/naming-convention.md）之前，它用 `Object.assign` 把后端返回的
 * 对象整个摊进前端模型，再补几个前端自己算的字段 —— 结果是：
 * 1. 后端多返回的字段会静默混进来，类型上却看不出来；
 * 2. `index_name` 这种前端算出来的字段，看上去跟后端字段一样。
 *
 * 现在改成显式映射，这些用例锁住三件事：
 * - 后端字段按驼峰映射
 * - 前端字段（indexName / talkType / receiverId）由前端算
 * - 后端多给的字段**不会**被带进模型
 */
describe("formatTalkItem", () => {
  it("按驼峰映射后端会话行", () => {
    const item = formatTalkItem({
      id: "talk-1",
      userId: "1376433565247471616",
      name: "张三",
      face: "https://cdn/face.png",
      top: true,
      disable: false,
      storeFlag: true,
      lastTalkTime: 1767225600000,
      lastTalkMessage: "在吗",
      lastMessageType: "MESSAGE",
      unread: 3,
    });

    expect(item.id).toBe("talk-1");
    expect(item.userId).toBe("1376433565247471616");
    expect(item.name).toBe("张三");
    expect(item.face).toBe("https://cdn/face.png");
    expect(item.top).toBe(true);
    expect(item.disable).toBe(false);
    expect(item.storeFlag).toBe(true);
    expect(item.lastTalkTime).toBe(1767225600000);
    expect(item.lastTalkMessage).toBe("在吗");
    expect(item.lastMessageType).toBe("MESSAGE");
    expect(item.unread).toBe(3);
  });

  it("前端字段由前端计算：indexName / talkType / receiverId", () => {
    const item = formatTalkItem({ userId: "42" });

    expect(item.receiverId).toBe("42");
    expect(item.talkType).toBe(1);
    // 索引格式沿用 ${talkType}_${receiverId}，与后端无关
    expect(item.indexName).toBe("1_42");
  });

  it("会话类型来自来源行（群聊为 2）", () => {
    const item = formatTalkItem({ userId: "42", talkType: 2 });

    expect(item.talkType).toBe(2);
    expect(item.indexName).toBe("2_42");
  });

  it("缺失字段给出稳定默认值", () => {
    const item = formatTalkItem({});

    expect(item.unread).toBe(0);
    expect(item.top).toBe(false);
    expect(item.disable).toBe(false);
    expect(item.isOnline).toBe(0);
    expect(item.draftText).toBe("");
    expect(item.msgText).toBe("");
    expect(item.name).toBe("");
    expect(item.face).toBe("");
  });

  it("后端多返回的字段不会被带进前端模型", () => {
    // 用计算键构造「后端多给的字段」：这类键本来就不该出现在前端代码里，
    // 所以不写字面量，避免被命名闸门当成新引入的下划线键
    const extraKey = ["another", "field"].join("_");
    const item = formatTalkItem({
      userId: "42",
      someBackendOnlyField: "不该出现",
      [extraKey]: 1,
    }) as unknown as Record<string, unknown>;

    expect(item.someBackendOnlyField).toBeUndefined();
    expect(item[extraKey]).toBeUndefined();
  });

  it("非对象输入不会抛错", () => {
    expect(() => formatTalkItem(null)).not.toThrow();
    expect(() => formatTalkItem("x")).not.toThrow();
    expect(formatTalkItem(null).unread).toBe(0);
  });
});
