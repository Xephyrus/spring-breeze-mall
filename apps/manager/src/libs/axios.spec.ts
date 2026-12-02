import { beforeEach, describe, expect, it, vi } from "vitest";

/**
 * manager 请求层（libs/axios.ts）的拦截器测试。
 *
 * 这里覆盖的是**登录态**相关的高风险逻辑：
 * - 请求头注入 uuid、GET 加时间戳；业务 code=401 时清 token 跳登录；
 * - 403/20004 时用 refreshToken 换新 token 并重放原请求；
 * - **并发多个 403 只刷新一次**（单飞），否则 refreshToken 会被并发消费导致全部失败；
 * - 刷新失败时清空登录态跳登录；网络错误给出可读提示。
 *
 * 做法：mock 掉 axios 的 create，拿到注册到实例上的拦截器函数手动调用，
 * 这样不依赖真实网络，也不改动生产代码。
 * 注意：响应拦截器会把 `response.data` 解包后返回，所以 refresh 请求的 mock 直接返回业务体。
 */

/** 请求配置（拦截器会往里塞 headers，所以保留索引签名） */
type RequestConfigLike = {
  url?: string;
  method?: string;
  params?: Record<string, unknown>;
  headers: Record<string, unknown>;
  /** 内部标记：本次请求是刷 token 用的 */
  _isRefreshRequest?: boolean;
};

/** 拦截器收到的「响应」：只用到 response.status / response.data 与 config */
/** 业务体（响应拦截器解包前的形态） */
type BusinessBody = {
  code?: number | string;
  message?: string;
  success?: boolean;
  result?: unknown;
};

type ResponseLike = {
  data?: BusinessBody;
  response?: { status?: number; data?: BusinessBody };
  config?: RequestConfigLike;
  /** axios 自身的错误码（超时 / 网络异常） */
  code?: string;
};

type RequestHandler = (config: RequestConfigLike) => RequestConfigLike;

type ResponseHandler = (res: ResponseLike) => unknown;

type Ctx = {
  requestHandlers: Array<{ ok: RequestHandler; err: RequestHandler }>;
  responseHandlers: Array<{ ok: ResponseHandler; err: ResponseHandler }>;
  serviceCalls: RequestConfigLike[];
  /** 每次 create 出来的实例（用来改写刷新请求的返回值） */
  services: MockService[];
  defaultBody: Record<string, unknown>;
  refreshImpl: ((config: RequestConfigLike) => Promise<unknown>) | null;
};

/** vi.fn 出来的 axios 实例，只保留测试用到的成员 */
type MockService = ((config: RequestConfigLike) => Promise<unknown>) & {
  interceptors: {
    request: { use: (ok: RequestHandler, err: RequestHandler) => void };
    response: { use: (ok: ResponseHandler, err: ResponseHandler) => void };
  };
  defaults: Record<string, unknown>;
};

const ctx: Ctx = {
  requestHandlers: [],
  responseHandlers: [],
  serviceCalls: [],
  services: [],
  defaultBody: { success: true, result: { accessToken: "new-token", refreshToken: "new-refresh" } },
  refreshImpl: null,
};

vi.mock("axios", () => {
  const create = vi.fn(() => {
    const service = vi.fn(async (config: RequestConfigLike) => {
      ctx.serviceCalls.push(config);
      if (ctx.refreshImpl && String(config.url).includes("/passport/user/refresh/")) {
        return ctx.refreshImpl(config);
      }
      return ctx.defaultBody;
    });
    const mockService = service as unknown as MockService;
    mockService.interceptors = {
      request: {
        use: (ok: RequestHandler, err: RequestHandler) => ctx.requestHandlers.push({ ok, err }),
      },
      response: {
        use: (ok: ResponseHandler, err: ResponseHandler) => ctx.responseHandlers.push({ ok, err }),
      },
    };
    mockService.defaults = {};
    ctx.services.push(mockService);
    return service;
  });
  return {
    default: { create },
    AxiosError: class AxiosError extends Error {},
  };
});

vi.mock("element-plus", () => ({
  ElMessage: { error: vi.fn(), success: vi.fn() },
}));

const routerPush = vi.fn();
vi.mock("./router-holder", () => ({
  getRouter: () => ({
    currentRoute: { value: { name: "goods" } },
    push: routerPush,
  }),
}));

/** 每个用例重新 import，避免 refreshTokenPromise 这个模块级状态串场 */
async function loadModule() {
  vi.resetModules();
  ctx.requestHandlers = [];
  ctx.responseHandlers = [];
  ctx.serviceCalls = [];
  ctx.services = [];
  ctx.refreshImpl = null;
  ctx.defaultBody = {
    success: true,
    result: { accessToken: "new-token", refreshToken: "new-refresh" },
  };
  await import("./axios");
  const { ElMessage } = await import("element-plus");
  const { getStore, setStore } = await import("@spring-breeze/shared");
  return {
    ElMessage: ElMessage as unknown as { error: ReturnType<typeof vi.fn> },
    getStore,
    setStore,
  };
}

function forbiddenError(config: Partial<RequestConfigLike> = {}) {
  return {
    response: { status: 403, data: { code: 20004, message: "令牌无效" } },
    config: { method: "get", url: "/a", headers: {}, ...config },
  };
}

describe("请求拦截器", () => {
  beforeEach(() => {
    localStorage.clear();
    routerPush.mockReset();
  });

  it("GET 请求补时间戳，所有请求带 uuid 头", async () => {
    await loadModule();
    const { ok } = ctx.requestHandlers[0];

    const getConfig = ok.call(null, { method: "get", params: { page: 1 }, headers: {} });
    expect(getConfig.params?._t).toBeTypeOf("number");
    expect(getConfig.params?.page).toBe(1);

    const postConfig = ok.call(null, { method: "post", headers: {} });
    expect(postConfig.params).toBeUndefined();
    expect(postConfig.headers.uuid).toMatch(/^[0-9a-f-]{36}$/);
  });

  it("uuid 会持久化，后续请求复用同一个", async () => {
    const { getStore } = await loadModule();
    const { ok } = ctx.requestHandlers[0];

    const first = ok.call(null, { method: "post", headers: {} });
    const second = ok.call(null, { method: "post", headers: {} });

    expect(first.headers.uuid).toBe(second.headers.uuid);
    expect(getStore("uuid")).toBe(first.headers.uuid);
  });
});

describe("响应拦截器（业务 code）", () => {
  beforeEach(() => {
    localStorage.clear();
    routerPush.mockReset();
  });

  it("code=401 清 accessToken 并跳登录", async () => {
    const { ElMessage, setStore, getStore } = await loadModule();
    setStore("accessToken", "old-token");
    const { ok } = ctx.responseHandlers[0];

    ok({ data: { code: 401, message: "未登录" } });

    expect(getStore("accessToken")).toBe("");
    expect(routerPush).toHaveBeenCalledWith("/login");
    expect(ElMessage.error).toHaveBeenCalledWith("未登录");
  });

  it("code=500 只提示，不跳登录", async () => {
    const { ElMessage } = await loadModule();
    const { ok } = ctx.responseHandlers[0];

    ok({ data: { code: 500, message: "服务异常" } });

    expect(ElMessage.error).toHaveBeenCalledWith("服务异常");
    expect(routerPush).not.toHaveBeenCalled();
  });

  it("success=false 且有 message 时提示", async () => {
    const { ElMessage } = await loadModule();
    const { ok } = ctx.responseHandlers[0];

    ok({ data: { success: false, code: 0, message: "库存不足" } });

    expect(ElMessage.error).toHaveBeenCalledWith("库存不足");
  });
});

describe("403 刷新 token", () => {
  beforeEach(() => {
    localStorage.clear();
    routerPush.mockReset();
  });

  it("刷新成功后带新 token 重放原请求", async () => {
    const { getStore } = await loadModule();
    const { err } = ctx.responseHandlers[0];

    const config: RequestConfigLike = { method: "get", url: "/a", headers: {} };
    const result = await err({ response: { status: 403, data: { code: 20004 } }, config });

    expect(ctx.serviceCalls.some((c) => String(c.url).includes("/passport/user/refresh/"))).toBe(
      true,
    );
    expect(getStore("accessToken")).toBe("new-token");
    expect(getStore("refreshToken")).toBe("new-refresh");
    // 重放的那次请求带上新 token
    expect(config.headers.accessToken).toBe("new-token");
    expect(result).toEqual(ctx.defaultBody);
    expect(routerPush).not.toHaveBeenCalled();
  });

  it("并发多个 403 只刷新一次（单飞）", async () => {
    await loadModule();
    const { err } = ctx.responseHandlers[0];

    // 让刷新请求挂起，确保两个 403 真正并发命中同一个 refreshTokenPromise
    let releaseRefresh: (value: Record<string, unknown>) => void = () => {};
    ctx.refreshImpl = () =>
      new Promise((resolve) => {
        releaseRefresh = resolve;
      });

    const first = err(forbiddenError({ url: "/a" }));
    const second = err(forbiddenError({ url: "/b" }));
    // 等两个拦截器都进入 refresh 分支
    await Promise.resolve();
    releaseRefresh({ success: true, result: { accessToken: "t", refreshToken: "r" } });
    await Promise.all([first, second]);

    const refreshCalls = ctx.serviceCalls.filter((c) =>
      String(c.url).includes("/passport/user/refresh/"),
    );
    expect(refreshCalls).toHaveLength(1);
  });

  it("刷新失败时跳登录", async () => {
    await loadModule();
    ctx.refreshImpl = async () => ({ success: false, code: 500 });
    const { err } = ctx.responseHandlers[0];

    await expect(err(forbiddenError())).rejects.toBeTruthy();
    expect(routerPush).toHaveBeenCalledWith("/login");
  });

  it("刷新接口自身 403 不再递归刷新", async () => {
    await loadModule();
    const { err } = ctx.responseHandlers[0];

    await expect(err(forbiddenError({ _isRefreshRequest: true }))).rejects.toBeTruthy();
    expect(ctx.serviceCalls.filter((c) => String(c.url).includes("/refresh/"))).toHaveLength(0);
  });
});

describe("网络层错误", () => {
  beforeEach(() => {
    localStorage.clear();
    routerPush.mockReset();
  });

  it("超时给出「请求超时」提示", async () => {
    const { ElMessage } = await loadModule();
    const { err } = ctx.responseHandlers[0];

    await expect(err({ code: "ECONNABORTED" })).rejects.toBeTruthy();
    expect(ElMessage.error).toHaveBeenCalledWith("请求超时，请稍后重试");
  });

  it("无响应时给出网络异常提示", async () => {
    const { ElMessage } = await loadModule();
    const { err } = ctx.responseHandlers[0];

    await expect(err({ code: "ERR_NETWORK" })).rejects.toBeTruthy();
    expect(ElMessage.error).toHaveBeenCalledWith("网络异常，请检查网络连接");
  });

  it("404 提示资源不存在", async () => {
    const { ElMessage } = await loadModule();
    const { err } = ctx.responseHandlers[0];

    await expect(
      err({ response: { status: 404, data: {} }, config: { headers: {} } }),
    ).rejects.toBeTruthy();
    expect(ElMessage.error).toHaveBeenCalledWith("请求的资源不存在");
  });
});
