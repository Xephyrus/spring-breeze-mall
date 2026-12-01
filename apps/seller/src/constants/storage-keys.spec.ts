import { beforeEach, describe, expect, it } from "vitest";
import {
  COOKIE_KEYS,
  LOGOUT_STORAGE_KEYS,
  STORAGE_KEYS,
  migrateLegacyStorageKeys,
} from "./storage-keys";

/**
 * 存储键常量的单元测试。
 *
 * 两类断言：
 * 1) **命名规则**：全部 camelCase、商家专属键以 seller 开头、退出登录要覆盖所有会话键；
 * 2) **旧键迁移**：老用户的 `seller_expiration_time` / `sellersiteName` / `sellerlogoImg`
 *    必须被搬到新键上，且迁移幂等（重复调用不重复写）。
 */
describe("命名规则", () => {
  it("所有 localStorage 键都是 camelCase", () => {
    for (const key of Object.values(STORAGE_KEYS)) {
      expect(key).toMatch(/^[a-z][a-zA-Z0-9]*$/);
    }
  });

  it("商家专属键统一以 seller 开头", () => {
    const sellerKeys = Object.values(STORAGE_KEYS).filter((key) => key.startsWith("seller"));
    expect(sellerKeys).toHaveLength(4);
    // 不允许再出现 seller_xxx（蛇形）或 sellersite 这类大小写混乱的键
    for (const key of sellerKeys) {
      expect(key).not.toContain("_");
      expect(key.charAt(6)).toBe(key.charAt(6).toUpperCase());
    }
  });

  it("cookie 键保持不变（改名会让已登录用户掉线）", () => {
    expect(COOKIE_KEYS.userInfoSeller).toBe("userInfoSeller");
  });

  it("退出登录要清掉所有会话键", () => {
    for (const key of Object.values(STORAGE_KEYS)) {
      expect(LOGOUT_STORAGE_KEYS).toContain(key);
    }
  });
});

describe("migrateLegacyStorageKeys", () => {
  beforeEach(() => {
    localStorage.clear();
  });

  it("把三个旧键搬到新键并删除旧键", () => {
    localStorage.setItem("seller_expiration_time", "1700000000000");
    localStorage.setItem("sellersiteName", "我的小店");
    localStorage.setItem("sellerlogoImg", "https://cdn/logo.png");

    expect(migrateLegacyStorageKeys()).toBe(3);

    expect(localStorage.getItem(STORAGE_KEYS.sellerExpirationTime)).toBe("1700000000000");
    expect(localStorage.getItem(STORAGE_KEYS.sellerSiteName)).toBe("我的小店");
    expect(localStorage.getItem(STORAGE_KEYS.sellerLogoImg)).toBe("https://cdn/logo.png");
    expect(localStorage.getItem("seller_expiration_time")).toBeNull();
    expect(localStorage.getItem("sellersiteName")).toBeNull();
    expect(localStorage.getItem("sellerlogoImg")).toBeNull();
  });

  it("新键已有值时以新值为准，只清理旧键", () => {
    localStorage.setItem("sellersiteName", "旧名字");
    localStorage.setItem(STORAGE_KEYS.sellerSiteName, "新名字");

    expect(migrateLegacyStorageKeys()).toBe(0);
    expect(localStorage.getItem(STORAGE_KEYS.sellerSiteName)).toBe("新名字");
    expect(localStorage.getItem("sellersiteName")).toBeNull();
  });

  it("没有旧键时返回 0（幂等）", () => {
    expect(migrateLegacyStorageKeys()).toBe(0);
    localStorage.setItem("sellersiteName", "x");
    expect(migrateLegacyStorageKeys()).toBe(1);
    expect(migrateLegacyStorageKeys()).toBe(0);
  });
});
