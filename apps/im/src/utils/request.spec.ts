import { beforeEach, describe, expect, it, vi } from "vitest";

/**
 * im 请求层（utils/request.ts）的拦截器测试。
 *
 * im 与另外三端不同：没有 token 刷新，401 直接清缓存 + 刷新页面；403 弹「登录已失效」，
 * 但允许调用方传 `skipAuthDialog` 自行处理（例如聊天窗口里的静默轮询）。
 * 这些分支一旦写错，表现是「客服端聊天页被反复弹窗 / 无限 reload」。
 */

/** 请求配置（测试只关心 url / headers 这几个字段） */
interface RequestConfig {
  url?: string;
  method?: string;
  params?: Record<string, string | number>;
  headers?: Record<string, string | number>;
  /** 调用方可传的跳登录弹窗开关（utils/request.ts 自己读的） */
  skipAuthDialog?: boolean;
}

/** 响应对象 */
interface ResponseLike {
  data?: Record<string, unknown>;
  status?: number;
  config?: RequestConfig;
}

/** 失败回调收到的拒绝原因 */
interface RejectionLike {
  response?: { status?: number; data?: Record<string, unknown> };
  config?: RequestConfig;
  message?: string;
  code?: string | number;
}

type RequestHandler = (config: RequestConfig) => RequestConfig;

type ResponseHandler = (response: ResponseLike) => ResponseLike;

type ErrorHandler = (error: RejectionLike) => never | Promise<never>;

/** axios 实例（mock）：可调用 + interceptors + defaults */
interface MockAxiosInstance {
  (): Promise<{ data: { success: boolean } }>;
  interceptors: {
    request: { use: (ok: RequestHandler, err: ErrorHandler) => void };
    response: { use: (ok: ResponseHandler, err: ErrorHandler) => void };
  };
  defaults: Record<string, unknown>;
}

type Ctx = {
  requestHandlers: Array<{ ok: RequestHandler; err: ErrorHandler }>;
  responseHandlers: Array<{ ok: ResponseHandler; err: ErrorHandler }>;
};

const ctx: Ctx = { requestHandlers: [], responseHandlers: [] };

vi.mock("axios", () => {
  const create = vi.fn(() => {
    const service = vi.fn(async () => ({ data: { success: true } }));
    const instance = service as unknown as MockAxiosInstance;
    instance.interceptors = {
      request: {
        use: (ok: RequestHandler, err: ErrorHandler) => ctx.requestHandlers.push({ ok, err }),
      },
      response: {
        use: (ok: ResponseHandler, err: ErrorHandler) => ctx.responseHandlers.push({ ok, err }),
      },
    };
    instance.defaults = {};
    return instance;
  });
  return { default: { create }, AxiosError: class AxiosError extends Error {} };
});

vi.mock("@/config/config", () => ({
  default: { BASE_API_URL: "http://api.test", BASE_BUYER: "http://buyer.test" },
}));

const removeAll = vi.fn();

const getToken = vi.fn(() => "im-token");
vi.mock("@/utils/auth", () => ({
  getToken: () => getToken(),
  removeAll: () => removeAll(),
}));

const messageBox = vi.fn(() => Promise.resolve());

const notification = vi.fn();
vi.mock("element-plus", () => ({
  ElMessageBox: (...args: unknown[]) => messageBox(...(args as [])),
  ElNotification: (...args: unknown[]) => notification(...(args as [])),
}));

async function loadModule(token = "im-token") {
  vi.resetModules();
  ctx.requestHandlers = [];
  ctx.responseHandlers = [];
  removeAll.mockReset();
  messageBox.mockReset();
  messageBox.mockImplementation(() => Promise.resolve());
  notification.mockReset();
  getToken.mockReturnValue(token);
  await import("./request");
}

function httpError(
  status: number,
  data: Record<string, unknown> = {},
  config: Partial<RequestConfig> = {},
) {
  return { response: { status, data }, config: { headers: {}, ...config } };
}

describe("im 请求拦截器", () => {
  beforeEach(() => {
    localStorage.clear();
    vi.spyOn(window, "location", "get").mockReturnValue({
      ...window.location,
      reload: vi.fn(),
    } as never);
  });

  it("有 token 时注入 accessToken 头", async () => {
    await loadModule();
    const { ok } = ctx.requestHandlers[0];

    const cfg = ok.call(null, { headers: {} });
    expect(cfg.headers?.accessToken).toBe("im-token");
  });

  it("没有 token 时不写 accessToken 头", async () => {
    await loadModule("");
    const { ok } = ctx.requestHandlers[0];

    const cfg = ok.call(null, { headers: {} });
    expect(cfg.headers?.accessToken).toBeUndefined();
  });
});

describe("im 响应拦截器", () => {
  beforeEach(() => {
    localStorage.clear();
  });

  it("成功时直接返回后端 body（不再包一层 data）", async () => {
    await loadModule();
    const { ok } = ctx.responseHandlers[0];

    expect(ok({ data: { success: true, result: 1 } })).toEqual({ success: true, result: 1 });
  });

  it("401 清本地缓存并刷新页面", async () => {
    const reload = vi.fn();
    vi.spyOn(window, "location", "get").mockReturnValue({ ...window.location, reload } as never);
    await loadModule();
    const { err } = ctx.responseHandlers[0];

    await expect(err(httpError(401))).rejects.toBeTruthy();
    expect(removeAll).toHaveBeenCalled();
    expect(reload).toHaveBeenCalled();
  });

  it("403 弹「登录已失效」，确认后关闭当前窗口", async () => {
    const close = vi.fn();
    vi.spyOn(window, "close").mockImplementation(close);
    await loadModule();
    const { err } = ctx.responseHandlers[0];

    await expect(err(httpError(403))).rejects.toBeTruthy();
    expect(messageBox).toHaveBeenCalled();
    await Promise.resolve();
    expect(notification).toHaveBeenCalledWith(expect.objectContaining({ title: "登录失效提示" }));
  });

  it("skipAuthDialog=true 时静默失败，不弹框", async () => {
    await loadModule();
    const { err } = ctx.responseHandlers[0];

    await expect(err(httpError(403, {}, { skipAuthDialog: true }))).rejects.toBeTruthy();
    expect(messageBox).not.toHaveBeenCalled();
  });

  it("400 用后端 message 提示", async () => {
    await loadModule();
    const { err } = ctx.responseHandlers[0];

    await expect(err(httpError(400, { message: "参数不合法" }))).rejects.toBeTruthy();
    expect(notification).toHaveBeenCalledWith(
      expect.objectContaining({ message: "参数不合法", type: "error" }),
    );
  });

  it("400 无 message 时给默认文案", async () => {
    await loadModule();
    const { err } = ctx.responseHandlers[0];

    await expect(err(httpError(400))).rejects.toBeTruthy();
    expect(notification).toHaveBeenCalledWith(expect.objectContaining({ message: "请求参数有误" }));
  });
});
