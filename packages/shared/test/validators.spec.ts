import { afterEach, describe, expect, it, vi } from "vitest";
import {
  isInteger,
  isMoney,
  validateIDCard,
  validateMobile,
  validatePassword,
  type ValidateCallback,
} from "../src/validators";

/**
 * shared 校验器的单元测试。
 *
 * 这些函数被各端的 Element Plus 表单规则直接引用：**校验漏了就是脏数据进库**，
 * 校验严了就是用户填不进去。当前实现是从历史代码搬过来的，行为（包括宽松处）先钉住，
 * 要收紧再单独改。
 */

/** 执行一个 RuleValidator，返回它抛给 callback 的错误信息（通过则返回 null） */
function check(validator: (rule: unknown, value: unknown, cb: ValidateCallback) => void, value: unknown): string | null {
  let message: string | null = null;
  validator({}, value, (error?: Error) => {
    message = error ? error.message : null;
  });
  return message;
}

describe("validatePassword", () => {
  it("少于 6 位拒绝", () => {
    expect(check(validatePassword, "12345")).toBe("密码长度不得小于6位");
    expect(check(validatePassword, "")).toBe("密码长度不得小于6位");
    expect(check(validatePassword, null)).toBe("密码长度不得小于6位");
  });

  it("6 位及以上通过", () => {
    expect(check(validatePassword, "123456")).toBeNull();
    expect(check(validatePassword, "a".repeat(20))).toBeNull();
  });
});

describe("validateMobile", () => {
  it("合法手机号通过（含 19x 号段）", () => {
    expect(check(validateMobile, "13800138000")).toBeNull();
    expect(check(validateMobile, "19912345678")).toBeNull();
    expect(check(validateMobile, "19812345678")).toBeNull();
  });

  it("非法手机号拒绝（含 12 开头、位数不对、带空格）", () => {
    expect(check(validateMobile, "12345678901")).toBe("手机号格式错误");
    expect(check(validateMobile, "1380013800")).toBe("手机号格式错误");
    expect(check(validateMobile, " 13800138000")).toBe("手机号格式错误");
    expect(check(validateMobile, "")).toBe("手机号格式错误");
  });
});

describe("validateIDCard", () => {
  it("18 位合法身份证通过（末位可 X）", () => {
    expect(check(validateIDCard, "110101199003071234")).toBeNull();
    expect(check(validateIDCard, "11010119900307123X")).toBeNull();
    expect(check(validateIDCard, "11010119900307123x")).toBeNull();
  });

  it("15 位 / 位数不足 / 非法月份都拒绝", () => {
    expect(check(validateIDCard, "110101900307123")).toBe("身份证号码格式错误");
    expect(check(validateIDCard, "11010119900307123")).toBe("身份证号码格式错误");
    expect(check(validateIDCard, "110101199013071234")).toBe("身份证号码格式错误");
    expect(check(validateIDCard, "")).toBe("身份证号码格式错误");
  });
});

describe("isInteger", () => {
  afterEach(() => {
    vi.useRealTimers();
  });

  it("空值立即报错，不进入 1s 延迟", () => {
    expect(check(isInteger, "")).toBe("输入不可以为空");
    expect(check(isInteger, null)).toBe("输入不可以为空");
  });

  it("正整数通过、0 与小数被拒（延迟 1s 后回调）", () => {
    vi.useFakeTimers();
    const results: Array<string | null> = [];
    const cb: ValidateCallback = (error) => results.push(error ? error.message : null);

    isInteger({}, "12", cb);
    isInteger({}, "0", cb);
    isInteger({}, "1.5", cb);
    expect(results).toHaveLength(0);

    vi.advanceTimersByTime(1000);
    expect(results).toEqual([null, "请输入正整数", "请输入正整数"]);
  });
});

describe("isMoney", () => {
  it("空值立即报错", () => {
    expect(check(isMoney, "")).toBe("输入不可以为空");
    expect(check(isMoney, 0)).toBe("输入不可以为空");
  });

  it("整数金额通过", () => {
    expect(check(isMoney, "100")).toBeNull();
    expect(check(isMoney, "1")).toBeNull();
  });

  it("两位小数通过，一位 / 三位小数被拒", () => {
    expect(check(isMoney, "10.50")).toBeNull();
    expect(check(isMoney, "0.99")).toBeNull();
    expect(check(isMoney, "10.5")).toBe("请输入正确金额");
    expect(check(isMoney, "10.500")).toBe("请输入正确金额");
  });

  it("带前导 0 的整数（如 01）被拒", () => {
    expect(check(isMoney, "01")).toBe("请输入正确金额");
  });
});
