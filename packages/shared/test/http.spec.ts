import { beforeEach, describe, expect, it, vi } from "vitest";
import type { HttpClientOptions } from "../src/http";

/**
 * shared 的 axios 客户端工厂（createHttpClient）单元测试。
 *
 * 各端（manager / seller / buyer / im）的请求层最终要收敛到这一份实现，
 * 所以这里把「拦截器行为 + 12 个请求方法」逐条钉住：任何一端切换过来都不会有行为变化。
 */

type Ctx = {
  requestHandlers: Array<{ ok: (c: any) => any; err: (e: any) => any }>;
  responseHandlers: Array<{ ok: (r: any) => any; err: (e: any) => any }>;
  calls: any[];
  defaultBody: any;
  refreshImpl: (() => Promise<boolean>) | null;
};

const ctx: Ctx = {
  requestHandlers: [],
  responseHandlers: [],
  calls: [],
  defaultBody: { success: true, result: 1 },
  refreshImpl: null,
};

vi.mock("axios", () => {
  const create = vi.fn(() => {
    const service: any = vi.fn(async (config: any) => {
      ctx.calls.push(config);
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

async function build(overrides: Partial<HttpClientOptions> = {}) {
  const { createHttpClient } = await import("../src/http");
  ctx.requestHandlers = [];
  ctx.responseHandlers = [];
  ctx.calls = [];
  ctx.defaultBody = { success: true, result: 1 };
  ctx.refreshImpl = null;

  const onMessage = vi.fn();
  const onUnauthorized = vi.fn();
  const client = createHttpClient({
    baseUrl: "http://api.test/manager",
    getToken: () => "token-1",
    onMessage,
    onUnauthorized,
    ...overrides,
  });
  return { client, onMessage, onUnauthorized };
}

describe("请求拦截器", () => {
  it("GET 补 _t，POST 不补", async () => {
    await build();
    const { ok } = ctx.requestHandlers[0];

    const getCfg = ok({ method: "get", params: { page: 1 }, headers: {} });
    expect(getCfg.params._t).toBeTypeOf("number");
    expect(getCfg.params.page).toBe(1);

    const postCfg = ok({ method: "post", headers: {} });
    expect(postCfg.params).toBeUndefined();
  });

  it("有 withUuidHeader 时写 uuid 头，没有则跳过", async () => {
    await build({ withUuidHeader: () => "uuid-1" });
    let { ok } = ctx.requestHandlers[0];
    expect(ok({ method: "post", headers: {} }).headers.uuid).toBe("uuid-1");

    await build({ withUuidHeader: () => undefined });
    ok = ctx.requestHandlers[0].ok;
    expect(ok({ method: "post", headers: {} }).headers.uuid).toBeUndefined();
  });

  it("请求配置出错时提示「请求超时」", async () => {
    const { onMessage } = await build();
    const { err } = ctx.requestHandlers[0];

    await expect(err(new Error("bad"))).rejects.toBeTruthy();
    expect(onMessage).toHaveBeenCalledWith("请求超时");
  });
});

describe("响应拦截器（业务 code）", () => {
  it("401 / 20004 交给 onUnauthorized", async () => {
    const { onUnauthorized } = await build();
    const { ok } = ctx.responseHandlers[0];

    ok({ data: { code: 401, message: "未登录" } });
    expect(onUnauthorized).toHaveBeenCalledWith("未登录");

    ok({ data: { code: 20004, message: "令牌无效" } });
    expect(onUnauthorized).toHaveBeenCalledWith("令牌无效");
  });

  it("400 / 500 只提示，不跳登录", async () => {
    const { onMessage, onUnauthorized } = await build();
    const { ok } = ctx.responseHandlers[0];

    ok({ data: { code: 500, message: "服务异常" } });
    expect(onMessage).toHaveBeenCalledWith("服务异常");
    expect(onUnauthorized).not.toHaveBeenCalled();
  });

  it("success=false 且有 message 时提示", async () => {
    const { onMessage } = await build();
    const { ok } = ctx.responseHandlers[0];

    ok({ data: { success: false, code: 0, message: "库存不足" } });
    expect(onMessage).toHaveBeenCalledWith("库存不足");
  });
});

describe("403 刷新 token", () => {
  function forbidden(config: any = {}) {
    return { response: { status: 403, data: { code: 20004 } }, config: { headers: {}, ...config } };
  }

  it("没有提供 refreshAccessToken 时直接走 onUnauthorized", async () => {
    const { onUnauthorized } = await build();
    const { err } = ctx.responseHandlers[0];

    await expect(err(forbidden())).rejects.toBeTruthy();
    expect(onUnauthorized).toHaveBeenCalledWith(null);
  });

  it("刷新成功后带新 token 重放", async () => {
    const { onUnauthorized } = await build({
      getToken: () => "new-token",
      refreshAccessToken: async () => true,
    });
    const { err } = ctx.responseHandlers[0];

    const config: any = { headers: {} };
    const result = await err(forbidden(config));

    expect(config.headers.accessToken).toBe("new-token");
    expect(result).toEqual(ctx.defaultBody);
    expect(onUnauthorized).not.toHaveBeenCalled();
  });

  it("并发 403 只刷新一次（单飞）", async () => {
    let release: (v: boolean) => void = () => {};
    const refreshAccessToken = vi.fn(
      () =>
        new Promise<boolean>((resolve) => {
          release = resolve;
        }),
    );
    await build({ refreshAccessToken });
    const { err } = ctx.responseHandlers[0];

    const first = err(forbidden({ url: "/a" }));
    const second = err(forbidden({ url: "/b" }));
    await Promise.resolve();
    release(true);
    await Promise.all([first, second]);

    expect(refreshAccessToken).toHaveBeenCalledTimes(1);
  });

  it("刷新失败时走 onUnauthorized", async () => {
    const { onUnauthorized } = await build({ refreshAccessToken: async () => false });
    const { err } = ctx.responseHandlers[0];

    await expect(err(forbidden())).rejects.toBeTruthy();
    expect(onUnauthorized).toHaveBeenCalledWith(null);
  });

  it("刷新请求自身 403 不递归", async () => {
    const refreshAccessToken = vi.fn(async () => true);
    await build({ refreshAccessToken });
    const { err } = ctx.responseHandlers[0];

    await expect(err(forbidden({ _isRefreshRequest: true }))).rejects.toBeTruthy();
    expect(refreshAccessToken).not.toHaveBeenCalled();
  });
});

describe("HTTP 状态与网络错误", () => {
  it("401 状态码提示登录过期", async () => {
    const { onUnauthorized } = await build();
    const { err } = ctx.responseHandlers[0];

    await expect(err({ response: { status: 401, data: {} }, config: {} })).rejects.toBeTruthy();
    expect(onUnauthorized).toHaveBeenCalledWith("登录状态已过期，请重新登录");
  });

  it("404 / 500 / 超时 / 断网各自的文案", async () => {
    const { onMessage } = await build();
    const { err } = ctx.responseHandlers[0];

    await expect(err({ response: { status: 404, data: {} }, config: {} })).rejects.toBeTruthy();
    expect(onMessage).toHaveBeenCalledWith("请求的资源不存在");

    onMessage.mockReset();
    await expect(err({ response: { status: 500, data: { message: "内部错误" } }, config: {} })).rejects.toBeTruthy();
    expect(onMessage).toHaveBeenCalledWith("内部错误");

    onMessage.mockReset();
    await expect(err({ code: "ECONNABORTED" })).rejects.toBeTruthy();
    expect(onMessage).toHaveBeenCalledWith("请求超时，请稍后重试");

    onMessage.mockReset();
    await expect(err({ code: "ERR_NETWORK" })).rejects.toBeTruthy();
    expect(onMessage).toHaveBeenCalledWith("网络异常，请检查网络连接");
  });
});

describe("请求方法", () => {
  it("getRequest 默认不带 responseType，resBlob=blob 时带", async () => {
    const { client } = await build();

    await client.getRequest("/a", { page: 1 });
    await client.getRequest("/b", undefined, "blob");

    expect(ctx.calls[0].headers.accessToken).toBe("token-1");
    expect(ctx.calls[0].responseType).toBeUndefined();
    expect(ctx.calls[1].responseType).toBe("blob");
  });

  it("postRequest 默认表单序列化；传自定义 headers 时不序列化", async () => {
    const { client } = await build();

    await client.postRequest("/a", { a: 1 });
    expect(ctx.calls[0].headers["Content-Type"]).toBe("application/x-www-form-urlencoded");
    expect(Array.isArray(ctx.calls[0].transformRequest)).toBe(true);

    await client.postRequest("/b", { a: 1 }, { "Content-Type": "application/json" });
    expect(ctx.calls[1].transformRequest).toBeUndefined();
    expect(ctx.calls[1].headers["Content-Type"]).toBe("application/json");
  });

  it("putRequest 同样按是否有自定义 headers 决定序列化", async () => {
    const { client } = await build();

    await client.putRequest("/a", { a: 1 });
    expect(Array.isArray(ctx.calls[0].transformRequest)).toBe(true);

    await client.putRequest("/b", { a: 1 }, { "Content-Type": "application/json" });
    expect(ctx.calls[1].transformRequest).toBeUndefined();
  });

  it("uploadFileRequest 使用 multipart 并带 token", async () => {
    const { client } = await build();

    await client.uploadFileRequest("/upload", new FormData());
    expect(ctx.calls[0].headers["Content-Type"]).toBe("multipart/form-data");
    expect(ctx.calls[0].headers.accessToken).toBe("token-1");
  });

  it("NoToken 系列不带 accessToken", async () => {
    const { client } = await build();

    await client.getRequestWithNoToken("/a");
    await client.postRequestWithNoToken("/b");
    await client.postRequestWithNoTokenData("/c", { a: 1 });

    for (const call of ctx.calls) {
      expect(call.headers?.accessToken).toBeUndefined();
    }
  });

  it("deleteRequest / importRequest 带 token", async () => {
    const { client } = await build();

    await client.deleteRequest("/a", { id: 1 });
    await client.importRequest("/import", {});

    expect(ctx.calls[0].method).toBe("delete");
    expect(ctx.calls[0].headers.accessToken).toBe("token-1");
    expect(ctx.calls[1].method).toBe("post");
    expect(ctx.calls[1].headers.accessToken).toBe("token-1");
  });

  it("postBlobRequest 以 blob 接收且带 JSON 头", async () => {
    const { client } = await build();

    await client.postBlobRequest("/export", { id: 1 });
    expect(ctx.calls[0].responseType).toBe("blob");
    expect(ctx.calls[0].headers["Content-Type"]).toBe("application/json");
  });
});
