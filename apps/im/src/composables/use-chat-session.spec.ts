import { beforeEach, describe, expect, it, vi } from "vitest";

/**
 * 会话列表加载状态的回归测试。
 *
 * 背景（真实 bug）：`loadStatus` 只在组件内的 `loadChatList` 里被置 1，
 * 而商家端走的是 `loadStoreChatList`，它从不写这个状态。
 * 于是店铺没有任何会话时，接口返回 `result: []`，界面却永远停在「数据加载中...」。
 * 这里锁住三条加载路径（买家 / 商家 / 失败）都必须把状态收敛到 1。
 */

const setTalkItems = vi.fn();
const setUnreadNum = vi.fn();
const getTalkList = vi.fn();
const getStoreTalkList = vi.fn();
const getStoreSetting = vi.fn();
const getUserSetting = vi.fn();
const clickTab = vi.fn();

const routeQuery: Record<string, string> = {};

vi.mock("@/router", () => ({
  default: { currentRoute: { value: { query: routeQuery } } },
}));

vi.mock("@/api/chat", () => ({
  ServeGetTalkList: (...args: unknown[]) => getTalkList(...args),
  ServeGetStoreTalkList: (...args: unknown[]) => getStoreTalkList(...args),
}));

vi.mock("@/api/user", () => ({
  ServeGetStoreSetting: (...args: unknown[]) => getStoreSetting(...args),
  ServeGetUserSetting: (...args: unknown[]) => getUserSetting(...args),
}));

vi.mock("@/stores/talk", () => ({
  useTalkStore: () => ({ SET_TALK_ITEMS: setTalkItems }),
}));

vi.mock("@/stores/notify", () => ({
  useNotifyStore: () => ({ SET_UNREAD_NUM: setUnreadNum }),
}));

vi.mock("@/stores/user", () => ({
  useUserStore: () => ({ UPDATE_USER_INFO: vi.fn() }),
}));

vi.mock("@/stores/dialogue", () => ({
  useDialogueStore: () => ({ indexName: "" }),
}));

vi.mock("@/im-server/socket-instance", () => ({
  default: { connect: vi.fn() },
}));

vi.mock("@/utils/talk", () => ({
  formatTalkItem: (item: unknown) => item,
}));

async function load() {
  return import("./use-chat-session");
}

describe("useChatSession 的加载状态", () => {
  beforeEach(() => {
    setTalkItems.mockReset();
    setUnreadNum.mockReset();
    getTalkList.mockReset();
    getStoreTalkList.mockReset();
    getStoreSetting.mockReset();
    getUserSetting.mockReset();
    clickTab.mockReset();
    for (const key of Object.keys(routeQuery)) delete routeQuery[key];
  });

  it("商家端列表为空时，加载状态要收敛为 1（曾经的「永远加载中」）", async () => {
    getStoreTalkList.mockResolvedValue({ code: 200, result: [] });
    const mod = await load();
    const { loadStatus, loadStoreChatList } = mod.useChatSession();

    const pending = loadStoreChatList();
    expect(loadStatus.value).toBe(0); // 请求进行中
    await pending;

    expect(loadStatus.value).toBe(1);
    expect(setTalkItems).toHaveBeenCalledWith({ items: [] });
  });

  it("买家端列表为空时同样收敛为 1", async () => {
    getTalkList.mockResolvedValue({ code: 200, result: [] });
    const mod = await load();
    const { loadStatus } = mod.useChatSession();

    await mod.loadChatListInJs();

    expect(loadStatus.value).toBe(1);
  });

  it("接口失败也要结束加载态，不能一直转圈", async () => {
    getStoreTalkList.mockRejectedValue(new Error("network"));
    const mod = await load();
    const { loadStatus } = mod.useChatSession();

    await mod.loadStoreChatList();

    expect(loadStatus.value).toBe(1);
  });

  it("店铺设置拿不到（非重试分支）时也要结束加载态", async () => {
    getStoreSetting.mockResolvedValue({ code: 500, result: null });
    const mod = await load();
    const { loadStatus, loadUserSetting } = mod.useChatSession();

    await loadUserSetting();

    expect(loadStatus.value).toBe(1);
  });

  it("店铺正常返回时：先拉列表，列表结束后状态为 1", async () => {
    getStoreSetting.mockResolvedValue({
      code: 200,
      result: { id: 1, storeName: "家家乐", storeLogo: "" },
    });
    getStoreTalkList.mockResolvedValue({ code: 200, result: [] });
    const mod = await load();
    const { loadStatus, loadUserSetting } = mod.useChatSession();

    await loadUserSetting();

    expect(getStoreTalkList).toHaveBeenCalled();
    expect(loadStatus.value).toBe(1);
  });

  it("买家带 ?id= 进入时，设置接口返回后会创建会话而不是拉店铺列表", async () => {
    routeQuery.id = "42";
    getUserSetting.mockResolvedValue({
      code: 200,
      result: { id: 42, nickName: "小明", face: "" },
    });
    const mod = await load();
    const createTalk = vi.fn(async () => undefined);
    const { loadUserSetting } = mod.useChatSession({ createTalk });

    await loadUserSetting();

    expect(createTalk).toHaveBeenCalledWith("42");
    expect(getStoreTalkList).not.toHaveBeenCalled();
  });
});
