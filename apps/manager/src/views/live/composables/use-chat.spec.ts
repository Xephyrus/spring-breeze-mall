import { beforeEach, describe, expect, it, vi } from "vitest";
import { ref } from "vue";

/**
 * `useChat()` 的行为特征测试（characterization test）。
 *
 * 目的：在拆分这个 441 行组合式函数之前，把**当前行为**用测试固定下来，
 * 之后每搬一个模块都跑这组用例，证明"行为等价"。
 *
 * 做法：mock 掉腾讯云 IM SDK、直播间配置解析、userSig 生成，
 * 然后用假实例手动触发 SDK 事件（SDK_READY / MESSAGE_RECEIVED / KICKED_OUT），
 * 断言对外暴露的 ref 与调用序列。全程不碰真实网络与真实 SDK。
 *
 * 注意：部分用例标注了「描述现状」，指的是当前实现的行为，
 * 其中个别是有意留待阶段 2 算法回归时再判断是否正确（例如无 id 消息的去重、未读数从不自增）。
 */

/** 假 IM 实例：记录注册的事件处理器，供测试手动触发 */
function createFakeChatInstance() {
  const handlers = new Map<string, Array<(payload: unknown) => void>>();
  return {
    handlers,
    on: vi.fn((event: string, handler: (payload: unknown) => void) => {
      const list = handlers.get(event) ?? [];
      list.push(handler);
      handlers.set(event, list);
    }),
    off: vi.fn((event: string, handler: (payload: unknown) => void) => {
      const list = handlers.get(event) ?? [];
      handlers.set(
        event,
        list.filter((item) => item !== handler),
      );
    }),
    setLogLevel: vi.fn(),
    login: vi.fn(async () => ({ data: { repeatLogin: true } })),
    logout: vi.fn(async () => undefined),
    updateMyProfile: vi.fn(async () => undefined),
    joinGroup: vi.fn(async () => undefined),
    getMessageList: vi.fn(
      async (): Promise<{
        data: {
          messageList: Array<Record<string, unknown>>;
          nextReqMessageID: string;
          isCompleted: boolean;
        };
      }> => ({
        data: { messageList: [], nextReqMessageID: "next-1", isCompleted: true },
      }),
    ),
    /** 触发某个事件（模拟 SDK 回调） */
    emit(event: string, payload?: unknown) {
      for (const handler of handlers.get(event) ?? []) handler(payload);
    },
  };
}

const EVENT = {
  MESSAGE_RECEIVED: "onMessageReceived",
  SDK_READY: "onSdkReady",
  SDK_NOT_READY: "onSdkNotReady",
  KICKED_OUT: "onKickedOut",
};

const TYPES = {
  GENDER_UNKNOWN: 0,
  ALLOW_TYPE_ALLOW_ANY: 0,
  GRP_AVCHATROOM: "AVChatRoom",
  MSG_TEXT: "TIMTextElem",
  MSG_CUSTOM: "TIMCustomElem",
};

const createMock = vi.fn();
const resolveImConfigFromDetailMock = vi.fn();
const genTestUserSigMock = vi.fn();

vi.mock("@tencentcloud/chat", () => ({
  default: { EVENT, TYPES, create: (...args: unknown[]) => createMock(...args) },
}));

vi.mock("./use-live-setting", () => ({
  resolveImConfigFromDetail: (...args: unknown[]) => resolveImConfigFromDetailMock(...args),
}));

vi.mock("../utils/generate-test-user-sig", () => ({
  genTestUserSig: (...args: unknown[]) => genTestUserSigMock(...args),
}));

/** 延迟导入，确保上面的 mock 先生效 */
async function loadUseChat() {
  const mod = await import("./use-chat");
  return mod.useChat;
}

/** 等一轮微任务，让 initTencentIm 里的 await 链跑完 */
const flush = () => new Promise<void>((resolve) => setTimeout(resolve, 0));

describe("useChat", () => {
  let fake: ReturnType<typeof createFakeChatInstance>;

  beforeEach(() => {
    fake = createFakeChatInstance();
    createMock.mockReset().mockReturnValue(fake);
    resolveImConfigFromDetailMock.mockReset().mockReturnValue({
      sdkAppId: 1400000000,
      secretKey: "secret",
      userSig: "",
    });
    genTestUserSigMock.mockReset().mockReturnValue({ userSig: "generated-sig" });
    // scrollToBottom 依赖 requestAnimationFrame
    vi.stubGlobal("requestAnimationFrame", (cb: FrameRequestCallback) => {
      cb(0);
      return 1;
    });
  });

  describe("初始化失败的三种情况", () => {
    it("没有 groupID 时报「直播间群组 ID 不存在」", async () => {
      const useChat = await loadUseChat();
      const chat = useChat(ref(undefined), null, ref({}));

      await chat.initTencentIm();

      expect(chat.initError.value).toBe("直播间群组 ID 不存在");
      expect(createMock).not.toHaveBeenCalled();
    });

    it("直播间详情缺 sdkAppId 时报「缺少 IM SDK APPID」", async () => {
      resolveImConfigFromDetailMock.mockReturnValue({ sdkAppId: 0 });
      const useChat = await loadUseChat();
      const chat = useChat(ref("group-1"), null, ref({}));

      await chat.initTencentIm();

      expect(chat.initError.value).toBe("直播间详情缺少 IM SDK APPID");
    });

    it("既无 userSig 又无 secretKey 时报「缺少 IM 登录凭证」", async () => {
      resolveImConfigFromDetailMock.mockReturnValue({ sdkAppId: 1400000000 });
      const useChat = await loadUseChat();
      const chat = useChat(ref("group-1"), null, ref({}));

      await chat.initTencentIm();

      expect(chat.initError.value).toBe("直播间详情缺少 IM 登录凭证");
    });
  });

  describe("正常初始化", () => {
    it("创建实例、注册 4 个事件、登录后加入群组并拉历史", async () => {
      const useChat = await loadUseChat();
      const chat = useChat(ref("group-1"), null, ref({}));

      await chat.initTencentIm();
      await flush();

      expect(createMock).toHaveBeenCalledTimes(1);
      expect(fake.setLogLevel).toHaveBeenCalledWith(1);
      // 4 个事件处理器都注册了
      expect(fake.handlers.size).toBe(4);
      expect(fake.login).toHaveBeenCalledWith({ userID: "admin", userSig: "generated-sig" });
      expect(fake.joinGroup).toHaveBeenCalledWith({ groupID: "group-1", type: "AVChatRoom" });
      expect(fake.getMessageList).toHaveBeenCalledTimes(1);
      expect(chat.initError.value).toBe("");
    });

    it("拉到的历史消息会按时间排序后进入 messageList", async () => {
      fake.getMessageList.mockResolvedValue({
        data: {
          messageList: [
            {
              ID: "2",
              type: TYPES.MSG_TEXT,
              from: "u1",
              nick: "乙",
              time: 200,
              payload: { text: "后" },
            },
            {
              ID: "1",
              type: TYPES.MSG_TEXT,
              from: "u1",
              nick: "甲",
              time: 100,
              payload: { text: "先" },
            },
          ],
          nextReqMessageID: "next-1",
          isCompleted: false,
        },
      });

      const useChat = await loadUseChat();
      const chat = useChat(ref("group-1"), null, ref({}));

      await chat.initTencentIm();
      await flush();

      expect(chat.messageList.value.map((m) => m.message)).toEqual(["先", "后"]);
    });
  });

  describe("收到消息", () => {
    async function setup() {
      const useChat = await loadUseChat();
      const chat = useChat(ref("group-1"), null, ref({}));
      await chat.initTencentIm();
      await flush();
      return chat;
    }

    it("文本消息进入列表，并带上昵称与会话信息", async () => {
      const chat = await setup();

      fake.emit(EVENT.MESSAGE_RECEIVED, {
        data: [
          {
            ID: "m1",
            type: TYPES.MSG_TEXT,
            from: "u1",
            nick: "甲",
            time: 1,
            payload: { text: "你好" },
          },
        ],
      });

      expect(chat.messageList.value).toHaveLength(1);
      expect(chat.messageList.value[0]).toMatchObject({
        username: "甲",
        message: "你好",
        messageId: "m1",
        isSystem: false,
      });
    });

    it("同 messageId 的消息只保留一条", async () => {
      const chat = await setup();
      const raw = {
        ID: "m1",
        type: TYPES.MSG_TEXT,
        from: "u1",
        nick: "甲",
        time: 1,
        payload: { text: "你好" },
      };

      fake.emit(EVENT.MESSAGE_RECEIVED, { data: [raw] });
      fake.emit(EVENT.MESSAGE_RECEIVED, { data: [raw] });

      expect(chat.messageList.value).toHaveLength(1);
    });

    it("两条都没有 messageId 的消息都会保留（F1 修复后）", async () => {
      const chat = await setup();

      fake.emit(EVENT.MESSAGE_RECEIVED, {
        data: [
          { type: TYPES.MSG_TEXT, from: "u1", nick: "甲", time: 1, payload: { text: "第一条" } },
        ],
      });
      fake.emit(EVENT.MESSAGE_RECEIVED, {
        data: [
          { type: TYPES.MSG_TEXT, from: "u2", nick: "乙", time: 2, payload: { text: "第二条" } },
        ],
      });

      expect(chat.messageList.value).toHaveLength(2);
      expect(chat.messageList.value.map((m) => m.message)).toEqual(["第一条", "第二条"]);
    });

    it("系统来源的消息标记为 isSystem 且头像为空", async () => {
      const chat = await setup();

      fake.emit(EVENT.MESSAGE_RECEIVED, {
        data: [
          {
            ID: "m9",
            type: TYPES.MSG_TEXT,
            from: "@TIM#SYSTEM",
            avatar: "https://x/a.png",
            time: 3,
            payload: { text: "直播已开始" },
          },
        ],
      });

      expect(chat.messageList.value[0]).toMatchObject({
        username: "系统消息",
        message: "直播已开始",
        avatar: null,
        isSystem: true,
      });
    });

    it("空文本且非系统的消息被丢弃", async () => {
      const chat = await setup();

      fake.emit(EVENT.MESSAGE_RECEIVED, {
        data: [
          {
            ID: "m2",
            type: TYPES.MSG_TEXT,
            from: "u1",
            nick: "甲",
            time: 1,
            payload: { text: "   " },
          },
        ],
      });

      expect(chat.messageList.value).toHaveLength(0);
    });

    it("消息数超过上限 100 时从头部裁剪", async () => {
      const chat = await setup();
      const batch = Array.from({ length: 120 }, (_, i) => ({
        ID: `m${i}`,
        type: TYPES.MSG_TEXT,
        from: "u1",
        nick: "甲",
        time: i,
        payload: { text: `第 ${i} 条` },
      }));

      fake.emit(EVENT.MESSAGE_RECEIVED, { data: batch });

      expect(chat.messageList.value).toHaveLength(100);
      // 留下的是最新的 100 条
      expect(chat.messageList.value[0].message).toBe("第 20 条");
      expect(chat.messageList.value[99].message).toBe("第 119 条");
    });
  });

  describe("未读计数（F4）", () => {
    async function setup() {
      const useChat = await loadUseChat();
      const chat = useChat(ref("group-1"), null, ref({}));
      await chat.initTencentIm();
      await flush();
      return chat;
    }

    it("贴着底部时来消息：不累加未读，直接滚动跟随", async () => {
      const chat = await setup();

      fake.emit(EVENT.MESSAGE_RECEIVED, {
        data: [
          {
            ID: "m1",
            type: TYPES.MSG_TEXT,
            from: "u1",
            nick: "甲",
            time: 1,
            payload: { text: "hi" },
          },
        ],
      });

      expect(chat.unreadCount.value).toBe(0);
      expect(chat.isAtBottom.value).toBe(true);
    });

    it("用户上滑后连续来两条：未读累加到 2，且不被强制拉回底部", async () => {
      const chat = await setup();

      const el = document.createElement("div");
      Object.defineProperty(el, "scrollTop", { value: 0, writable: true });
      Object.defineProperty(el, "scrollHeight", { value: 500, writable: true });
      Object.defineProperty(el, "clientHeight", { value: 400, writable: true });
      chat.chatListRef.value = el;
      chat.onScroll();
      expect(chat.isAtBottom.value).toBe(false);

      fake.emit(EVENT.MESSAGE_RECEIVED, {
        data: [
          {
            ID: "m1",
            type: TYPES.MSG_TEXT,
            from: "u1",
            nick: "甲",
            time: 1,
            payload: { text: "一" },
          },
          {
            ID: "m2",
            type: TYPES.MSG_TEXT,
            from: "u2",
            nick: "乙",
            time: 2,
            payload: { text: "二" },
          },
        ],
      });

      expect(chat.unreadCount.value).toBe(2);
      expect(chat.isAtBottom.value).toBe(false);
      // 点"N 条新消息"后归零
      chat.scrollToBottomAndClearUnread();
      expect(chat.unreadCount.value).toBe(0);
    });
  });
  describe("SDK 状态事件", () => {
    async function setup() {
      const useChat = await loadUseChat();
      const chat = useChat(ref("group-1"), null, ref({}));
      await chat.initTencentIm();
      await flush();
      return chat;
    }

    it("KICKED_OUT 时给出「已下线」提示", async () => {
      const chat = await setup();

      fake.emit(EVENT.KICKED_OUT);

      expect(chat.initError.value).toBe("IM 已下线，请刷新页面");
    });

    it("SDK_NOT_READY 时把 imReady 置回 false", async () => {
      const chat = await setup();
      fake.emit(EVENT.SDK_NOT_READY);

      expect(chat.imReady.value).toBe(false);
    });
  });

  describe("滚动与未读", () => {
    async function setup() {
      const useChat = await loadUseChat();
      const chat = useChat(ref("group-1"), null, ref({}));
      await chat.initTencentIm();
      await flush();
      return chat;
    }

    /** 给容器一份可测量的滚动尺寸 */
    function mountList(
      el: HTMLElement,
      metrics: { scrollTop: number; scrollHeight: number; clientHeight: number },
    ) {
      Object.defineProperty(el, "scrollTop", { value: metrics.scrollTop, writable: true });
      Object.defineProperty(el, "scrollHeight", { value: metrics.scrollHeight, writable: true });
      Object.defineProperty(el, "clientHeight", { value: metrics.clientHeight, writable: true });
    }

    it("距底 10px 以内视为在底部", async () => {
      const chat = await setup();
      const el = document.createElement("div");
      mountList(el, { scrollTop: 100, scrollHeight: 500, clientHeight: 400 }); // 500-500 = 0
      chat.chatListRef.value = el;

      chat.onScroll();

      expect(chat.isAtBottom.value).toBe(true);
    });

    it("距底超过 10px 视为离开底部", async () => {
      const chat = await setup();
      const el = document.createElement("div");
      mountList(el, { scrollTop: 40, scrollHeight: 500, clientHeight: 400 }); // 差 60px
      chat.chatListRef.value = el;

      chat.onScroll();

      expect(chat.isAtBottom.value).toBe(false);
    });

    it("scrollToBottomAndClearUnread 会把未读数清零并回到顶部状态", async () => {
      const chat = await setup();
      chat.unreadCount.value = 3;

      chat.scrollToBottomAndClearUnread();

      expect(chat.unreadCount.value).toBe(0);
      expect(chat.isAtBottom.value).toBe(true);
    });
  });

  describe("重新初始化", () => {
    it("再次 initTencentIm 会清空上一轮的消息（F2）", async () => {
      const useChat = await loadUseChat();
      const chat = useChat(ref("group-1"), null, ref({}));
      await chat.initTencentIm();
      await flush();

      fake.emit(EVENT.MESSAGE_RECEIVED, {
        data: [
          {
            ID: "m1",
            type: TYPES.MSG_TEXT,
            from: "u1",
            nick: "甲",
            time: 1,
            payload: { text: "上一场" },
          },
        ],
      });
      expect(chat.messageList.value).toHaveLength(1);

      await chat.initTencentIm();
      await flush();

      expect(chat.messageList.value).toHaveLength(0);
    });

    it("校验失败时不得清空已有消息（算法回归：先 reset 是错的）", async () => {
      const useChat = await loadUseChat();
      const chat = useChat(ref("group-1"), null, ref({}));
      await chat.initTencentIm();
      await flush();

      fake.emit(EVENT.MESSAGE_RECEIVED, {
        data: [
          {
            ID: "m1",
            type: TYPES.MSG_TEXT,
            from: "u1",
            nick: "甲",
            time: 1,
            payload: { text: "还在看" },
          },
        ],
      });
      expect(chat.messageList.value).toHaveLength(1);

      resolveImConfigFromDetailMock.mockReturnValue({ sdkAppId: 0 });
      await chat.initTencentIm();

      expect(chat.initError.value).toBe("直播间详情缺少 IM SDK APPID");
      expect(chat.messageList.value).toHaveLength(1);
      expect(chat.messageList.value[0].message).toBe("还在看");
    });

    it("成功重新 init 时复位未读与贴底状态（F2 补全）", async () => {
      const useChat = await loadUseChat();
      const chat = useChat(ref("group-1"), null, ref({}));
      await chat.initTencentIm();
      await flush();

      const el = document.createElement("div");
      Object.defineProperty(el, "scrollTop", { value: 0, writable: true });
      Object.defineProperty(el, "scrollHeight", { value: 500, writable: true });
      Object.defineProperty(el, "clientHeight", { value: 400, writable: true });
      chat.chatListRef.value = el;
      chat.onScroll();
      chat.unreadCount.value = 7;
      expect(chat.isAtBottom.value).toBe(false);

      await chat.initTencentIm();
      await flush();

      expect(chat.messageList.value).toHaveLength(0);
      expect(chat.unreadCount.value).toBe(0);
      expect(chat.isAtBottom.value).toBe(true);
    });
  });

  describe("重复投递与未读", () => {
    it("同 messageId 重投时不上滑场景不得再加未读", async () => {
      const useChat = await loadUseChat();
      const chat = useChat(ref("group-1"), null, ref({}));
      await chat.initTencentIm();
      await flush();

      const el = document.createElement("div");
      Object.defineProperty(el, "scrollTop", { value: 0, writable: true });
      Object.defineProperty(el, "scrollHeight", { value: 500, writable: true });
      Object.defineProperty(el, "clientHeight", { value: 400, writable: true });
      chat.chatListRef.value = el;
      chat.onScroll();

      const raw = {
        ID: "dup",
        type: TYPES.MSG_TEXT,
        from: "u1",
        nick: "甲",
        time: 1,
        payload: { text: "只算一次" },
      };
      fake.emit(EVENT.MESSAGE_RECEIVED, { data: [raw] });
      fake.emit(EVENT.MESSAGE_RECEIVED, { data: [raw] });

      expect(chat.messageList.value).toHaveLength(1);
      expect(chat.unreadCount.value).toBe(1);
    });
  });

  describe("初始化失败后的实例状态", () => {
    it("登录失败应拆掉半成品实例，避免继续挂事件", async () => {
      fake.login.mockRejectedValueOnce("login-boom");
      const useChat = await loadUseChat();
      const chat = useChat(ref("group-1"), null, ref({}));

      await chat.initTencentIm();
      await flush();

      expect(chat.initError.value).toBe("IM 登录失败");
      expect(chat.chat.value).toBeNull();
      expect(fake.off).toHaveBeenCalled();
    });

    it("拉历史时空文本非系统消息应丢弃（与实时收消息一致）", async () => {
      fake.getMessageList.mockResolvedValue({
        data: {
          messageList: [
            {
              ID: "empty",
              type: TYPES.MSG_TEXT,
              from: "u1",
              nick: "甲",
              time: 1,
              payload: { text: "   " },
            },
            {
              ID: "ok",
              type: TYPES.MSG_TEXT,
              from: "u1",
              nick: "甲",
              time: 2,
              payload: { text: "有效" },
            },
          ],
          nextReqMessageID: "",
          isCompleted: true,
        },
      });

      const useChat = await loadUseChat();
      const chat = useChat(ref("group-1"), null, ref({}));
      await chat.initTencentIm();
      await flush();

      expect(chat.messageList.value.map((m) => m.message)).toEqual(["有效"]);
    });
  });

  describe("清理", () => {
    it("cleanup 注销 4 个事件并登出", async () => {
      const useChat = await loadUseChat();
      const chat = useChat(ref("group-1"), null, ref({}));
      await chat.initTencentIm();
      await flush();

      chat.cleanup();

      expect(fake.off).toHaveBeenCalledTimes(4);
      expect(fake.logout).toHaveBeenCalledTimes(1);
      expect(chat.chat.value).toBeNull();
    });
  });
});
