import { describe, expect, it } from "vitest";
import {
  positiveInteger,
  nonNegativeInteger,
  integerRule,
  numberRule,
  mobile,
  email,
  password,
  money,
  IDCard,
  TINumber,
  licenseNum,
  TEL,
} from "../src/regexp";

describe("positiveInteger", () => {
  it("接受正整数", () => {
    for (const v of ["1", "2", "10", "999"]) expect(positiveInteger.test(v)).toBe(true);
  });

  it("拒绝 0 / 前导 0 / 小数 / 负数 / 空串", () => {
    for (const v of ["0", "01", "007", "1.5", "-1", "", "abc", "1abc"]) {
      expect(positiveInteger.test(v)).toBe(false);
    }
  });
});

describe("nonNegativeInteger", () => {
  it("接受 0 与正整数", () => {
    for (const v of ["0", "1", "10"]) expect(nonNegativeInteger.test(v)).toBe(true);
  });

  it("沿用旧行为：允许前导 0", () => {
    for (const v of ["007", "01"]) expect(nonNegativeInteger.test(v)).toBe(true);
  });

  it("拒绝小数 / 负数 / 空串", () => {
    for (const v of ["1.5", "-1", "", "abc"]) expect(nonNegativeInteger.test(v)).toBe(false);
  });
});

describe("integerRule", () => {
  it("接受 0 与最多 11 位整数", () => {
    for (const v of ["0", "1", "10", "12345678901"]) {
      expect(integerRule.pattern.test(v)).toBe(true);
    }
  });

  it("拒绝前导 0 / 超长 / 小数 / 混入字母", () => {
    for (const v of ["01", "007", "123456789012", "1.5", "1abc", "abc0", "-1", ""]) {
      expect(integerRule.pattern.test(v)).toBe(false);
    }
  });

  it("带提示文案", () => {
    expect(integerRule.message).toBe("请输入正整数");
  });
});

describe("numberRule", () => {
  it("允许正负号与空整数部分", () => {
    for (const v of ["1", "-1", "+1", ""]) expect(numberRule.pattern.test(v)).toBe(true);
    for (const v of ["1.5", "abc", "1a"]) expect(numberRule.pattern.test(v)).toBe(false);
  });
});

describe("mobile / email / password", () => {
  it("mobile", () => {
    for (const v of ["13800138000", "19912345678"]) expect(mobile.test(v)).toBe(true);
    for (const v of ["1234", "23800138000", "1380013800"]) expect(mobile.test(v)).toBe(false);
  });

  it("email", () => {
    expect(email.test("a.b+c@example.com")).toBe(true);
    for (const v of ["a@", "@example.com", "a b@example.com"]) expect(email.test(v)).toBe(false);
  });

  it("password 6-20 位且允许的字符集", () => {
    expect(password.test("abc123")).toBe(true);
    for (const v of ["abc12", "a".repeat(21), "abc 123", "中文密码123"]) {
      expect(password.test(v)).toBe(false);
    }
  });
});

describe("money / IDCard / TINumber / licenseNum / TEL", () => {
  it("money", () => {
    for (const v of ["0", "1", "12.5", "0.5"]) expect(money.test(v)).toBe(true);
    for (const v of ["01", "1.234", "-1", "abc"]) expect(money.test(v)).toBe(false);
  });

  it("IDCard 15 / 18 位", () => {
    for (const v of [
      "110101199003071234",
      "110101900307123",
      "11010119900307123X",
      "11010119900307123x",
    ]) {
      expect(IDCard.test(v)).toBe(true);
    }
    for (const v of ["11010119900307123", "abc"]) expect(IDCard.test(v)).toBe(false);
  });

  it("TINumber 15 位 / 18-20 位", () => {
    expect(TINumber.test("123456123456789")).toBe(true);
    for (const v of ["12345", "abcdefghijklmnopq"]) expect(TINumber.test(v)).toBe(false);
  });

  it("licenseNum 15 位或 18 位统一社会信用代码", () => {
    for (const v of ["91350100M000100Y43", "123456789012345"]) expect(licenseNum.test(v)).toBe(true);
    for (const v of ["91350100M000100Y4", "abc"]) expect(licenseNum.test(v)).toBe(false);
  });

  it("TEL 固定电话", () => {
    expect(TEL.test("010-12345678")).toBe(true);
    expect(TEL.test("01012345678")).toBe(false);
  });
});
