import { beforeEach, describe, expect, it, vi } from "vitest";

import { STORAGE_KEYS } from "@/constants/storage-keys";
/**
 * seller 请求层（libs/axios.ts）的拦截器测试。
 *
 * 它与 manager 是**两份独立实现**（刷新接口路径、跳登录带 redirect、超时 60s 都不同），
 * 所以不能只测 manager —— 这里针对 seller 自己的行为下断言，防止两份逻辑各自漂移。
 *
 * 做法同 manager：mock 掉 axios.create，拿到拦截器手动调用。
 */

type Ctx = {
  requestHandlers: Array<{ ok: (c: any) => any; err: (e: any) => any }>;
  responseHandlers: Array<{ ok: (r: any) => any; err: (e: any) => any }>;
  serviceCalls: any[];
  refreshImpl: ((config: any) => Promise<any>) | null;
  defaultBody: any;
};

const ctx: Ctx = {
  requestHandlers: [],
  responseHandlers: [],
  serviceCalls: [],
  refreshImpl: null,
  defaultBody: { success: true, result: { accessToken: "new-token", refreshToken: "new-refresh" } },
};

vi.mock("axios", () => {
  const create = vi.fn(() => {
    const service: any = vi.fn(async (config: any) => {
      ctx.serviceCalls.push(config);
      if (ctx.refreshImpl && String(config.url).includes("/passport/login/refresh/")) {
        return ctx.refreshImpl(config);
      }
      return ctx.defaultBody;
    });
    service.interceptors = {
      request: { use: (ok: any, err: any) => ctx.requestHandlers.push({ ok, err }) },
      response: { use: (ok: any, err: any) => ctx.responseHandlers.push({ ok, err }) },
    };
    service.defaults = {};
    return service;
  });
  return { default: { create }, AxiosError: class AxiosError extends Error {} };
});

// seller 的提示走自己的 Message 封装，不是 element-plus
const messageError = vi.fn();
vi.mock("@/utils/message", () => ({ Message: { error: messageError, success: vi.fn() } }));

const routerPush = vi.fn();
vi.mock("../router/index", () => ({
  router: {
    currentRoute: { value: { name: "goods", fullPath: "/goods/list" } },
    push: routerPush,
  },
}));

vi.mock("js-cookie", () => ({ default: { set: vi.fn(), get: vi.fn(), remove: vi.fn() } }));

async function loadModule() {
  vi.resetModules();
  ctx.requestHandlers = [];
  ctx.responseHandlers = [];
  ctx.serviceCalls = [];
  ctx.refreshImpl = null;
  ctx.defaultBody = { success: true, result: { accessToken: "new-token", refreshToken: "new-refresh" } };
  messageError.mockReset();
  routerPush.mockReset();
  await import("./axios");
  const { getStore, setStore } = await import("@spring-breeze/shared");
  return { getStore, setStore };
}

function forbiddenError(config: any = {}) {
  return {
    response: { status: 403, data: { code: 20004, message: "令牌无效" } },
    config: { method: "get", url: "/a", headers: {}, ...config },
  };
}

describe("seller 请求拦截器", () => {
  beforeEach(() => localStorage.clear());

  it("GET 补时间戳、所有请求带 uuid", async () => {
    await loadModule();
    const { ok } = ctx.requestHandlers[0];

    const getConfig = ok.call(null, { method: "get", params: { page: 2 }, headers: {} });
    expect(getConfig.params._t).toBeTypeOf("number");
    expect(getConfig.params.page).toBe(2);

    const postConfig = ok.call(null, { method: "post", headers: {} });
    expect(postConfig.params).toBeUndefined();
    expect(postConfig.headers.uuid).toMatch(/^[0-9a-f-]{36}$/);
  });

  it("请求配置错误时提示「请求超时」", async () => {
    await loadModule();
    const { err } = ctx.requestHandlers[0];

    await expect(err(new Error("bad config"))).rejects.toBeTruthy();
    expect(messageError).toHaveBeenCalledWith("请求超时");
  });
});

describe("seller 响应拦截器（业务 code）", () => {
  beforeEach(() => localStorage.clear());

  it("code=401 清 token 并带 redirect 跳登录", async () => {
    const { setStore, getStore } = await loadModule();
    setStore(STORAGE_KEYS.accessToken, "old");
    const { ok } = ctx.responseHandlers[0];

    ok({ data: { code: 401, message: "未登录" } });

    expect(getStore(STORAGE_KEYS.accessToken)).toBe("");
    expect(routerPush).toHaveBeenCalledWith({ path: "/login", query: { redirect: "/goods/list" } });
    expect(messageError).toHaveBeenCalledWith("未登录");
  });

  it("code=500 只提示不跳登录", async () => {
    await loadModule();
    const { ok } = ctx.responseHandlers[0];

    ok({ data: { code: 500, message: "服务异常" } });

    expect(messageError).toHaveBeenCalledWith("服务异常");
    expect(routerPush).not.toHaveBeenCalled();
  });

  it("success=false 且有 message 时提示", async () => {
    await loadModule();
    const { ok } = ctx.responseHandlers[0];

    ok({ data: { success: false, code: 0, message: "库存不足" } });

    expect(messageError).toHaveBeenCalledWith("库存不足");
  });
});

describe("seller 403 刷新 token", () => {
  beforeEach(() => localStorage.clear());

  it("刷新成功后带新 token 重放，且走 seller 自己的刷新路径", async () => {
    const { getStore } = await loadModule();
    const { err } = ctx.responseHandlers[0];

    const config: any = { method: "get", url: "/a", headers: {} };
    const result = await err({ response: { status: 403, data: { code: 20004 } }, config });

    expect(ctx.serviceCalls.some((c) => String(c.url).includes("/passport/login/refresh/"))).toBe(true);
    expect(getStore(STORAGE_KEYS.accessToken)).toBe("new-token");
    expect(config.headers.accessToken).toBe("new-token");
    expect(result).toEqual(ctx.defaultBody);
    expect(routerPush).not.toHaveBeenCalled();
  });

  it("并发多个 403 只刷新一次", async () => {
    await loadModule();
    const { err } = ctx.responseHandlers[0];

    let release: (v: any) => void = () => {};
    ctx.refreshImpl = () =>
      new Promise((resolve) => {
        release = resolve;
      });

    const first = err(forbiddenError({ url: "/a" }));
    const second = err(forbiddenError({ url: "/b" }));
    await Promise.resolve();
    release({ success: true, result: { accessToken: "t", refreshToken: "r" } });
    await Promise.all([first, second]);

    expect(
      ctx.serviceCalls.filter((c) => String(c.url).includes("/passport/login/refresh/")),
    ).toHaveLength(1);
  });

  it("刷新失败时清登录态并跳登录", async () => {
    await loadModule();
    ctx.refreshImpl = async () => ({ success: false, code: 500 });
    const { err } = ctx.responseHandlers[0];

    await expect(err(forbiddenError())).rejects.toBeTruthy();
    expect(routerPush).toHaveBeenCalledWith({ path: "/login", query: { redirect: "/goods/list" } });
  });

  it("刷新接口自身 403 不再递归刷新", async () => {
    await loadModule();
    const { err } = ctx.responseHandlers[0];

    await expect(err(forbiddenError({ _isRefreshRequest: true }))).rejects.toBeTruthy();
    expect(ctx.serviceCalls.filter((c) => String(c.url).includes("/refresh/"))).toHaveLength(0);
  });
});

describe("seller 网络层错误", () => {
  beforeEach(() => localStorage.clear());

  it("400/404/500 状态码分别给出对应文案", async () => {
    await loadModule();
    const { err } = ctx.responseHandlers[0];

    await expect(err({ response: { status: 404, data: {} }, config: { headers: {} } })).rejects.toBeTruthy();
    expect(messageError).toHaveBeenCalledWith("请求的资源不存在");

    messageError.mockReset();
    await expect(
      err({ response: { status: 500, data: { message: "内部错误" } }, config: { headers: {} } }),
    ).rejects.toBeTruthy();
    expect(messageError).toHaveBeenCalledWith("内部错误");
  });

  it("超时 / 断网分别给出可读提示", async () => {
    await loadModule();
    const { err } = ctx.responseHandlers[0];

    await expect(err({ code: "ECONNABORTED" })).rejects.toBeTruthy();
    expect(messageError).toHaveBeenCalledWith("请求超时，请稍后重试");

    messageError.mockReset();
    await expect(err({ code: "ERR_NETWORK" })).rejects.toBeTruthy();
    expect(messageError).toHaveBeenCalledWith("网络异常，请检查网络连接");
  });
});
