import { describe, expect, it, vi } from "vitest";
import {
  catchHandledRequestError,
  isHandledRequestError,
  markHandledRequestError,
  setupRequestErrorHandling,
} from "./request-error";

/**
 * buyer 请求异常兜底的单元测试。
 *
 * 这套机制的目的：请求层已经弹过错误提示的错误，页面再 catch 时不要再抛（否则
 * 控制台/开发遮罩里会出现重复报错）；但**程序异常必须继续抛**，不能被静默吞掉。
 */
describe("markHandledRequestError / isHandledRequestError", () => {
  it("登记过的错误对象会被识别", () => {
    const error = new Error("接口失败");
    expect(isHandledRequestError(error)).toBe(false);

    expect(markHandledRequestError(error)).toBe(error);
    expect(isHandledRequestError(error)).toBe(true);
  });

  it("非对象与未登记对象不会被误判", () => {
    expect(isHandledRequestError(null)).toBe(false);
    expect(isHandledRequestError(undefined)).toBe(false);
    expect(isHandledRequestError("boom")).toBe(false);
    expect(isHandledRequestError(new Error("另一个错误"))).toBe(false);
  });

  it("登记时打上供开发服务器识别的 Symbol 标记", () => {
    const error = markHandledRequestError(new Error("x"));
    expect(
      (error as unknown as Record<symbol, unknown>)[
        Symbol.for("lilishop.buyer.handledRequestError")
      ],
    ).toBe(true);
  });
});

describe("catchHandledRequestError", () => {
  it("已提示的错误被吞掉（不抛）", () => {
    const error = markHandledRequestError(new Error("接口失败"));
    expect(() => catchHandledRequestError(error)).not.toThrow();
  });

  it("程序异常继续向上抛", () => {
    const bug = new TypeError("undefined is not a function");
    expect(() => catchHandledRequestError(bug)).toThrow(bug);
  });
});

describe("setupRequestErrorHandling", () => {
  function makeApp(previous?: (error: unknown) => void) {
    return { config: { errorHandler: previous } } as never;
  }

  it("已提示的请求异常不会重复冒泡", () => {
    const preventDefault = vi.fn();
    let listener: ((event: { reason: unknown; preventDefault: () => void }) => void) | undefined;
    const target = {
      addEventListener: (_type: string, fn: typeof listener) => {
        listener = fn;
      },
    };

    const app = makeApp();
    setupRequestErrorHandling(app as never, target as never);

    listener?.({ reason: markHandledRequestError(new Error("接口失败")), preventDefault });
    expect(preventDefault).toHaveBeenCalled();

    preventDefault.mockReset();
    listener?.({ reason: new Error("程序异常"), preventDefault });
    expect(preventDefault).not.toHaveBeenCalled();
  });

  it("Vue errorHandler：已登记错误直接 return，未登记交给原处理器", () => {
    const previous = vi.fn();
    const app = { config: { errorHandler: previous } } as never;
    setupRequestErrorHandling(app as never, { addEventListener: vi.fn() } as never);

    const handler = (app as unknown as { config: { errorHandler: (e: unknown) => void } }).config
      .errorHandler;

    handler(markHandledRequestError(new Error("接口失败")));
    expect(previous).not.toHaveBeenCalled();

    const bug = new Error("程序异常");
    handler(bug);
    expect(previous).toHaveBeenCalledWith(bug, undefined, undefined);
  });

  it("Vue errorHandler：没有原处理器时重新抛出，便于开发环境定位", () => {
    const app = { config: {} } as never;
    setupRequestErrorHandling(app as never, { addEventListener: vi.fn() } as never);
    const handler = (app as unknown as { config: { errorHandler: (e: unknown) => void } }).config
      .errorHandler;

    expect(() => handler(new Error("boom"))).toThrow("boom");
  });
});
