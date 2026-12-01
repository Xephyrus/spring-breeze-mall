/**
 * 商家端的本地存储键（localStorage / cookie）。
 *
 * 统一规则：**全部 camelCase**，商家专属的键以 `seller` 开头。
 * 历史上有 `seller_expiration_time`（蛇形）、`sellersiteName` / `sellerlogoImg`（大小写不规范）
 * 混在里面，这里收敛成一份常量，并提供一次性迁移，老用户不会因此掉登录态或丢店铺信息。
 */

/** localStorage 键 */
export const STORAGE_KEYS = {
  accessToken: "accessToken",
  refreshToken: "refreshToken",
  menuData: "menuData",
  currNav: "currNav",
  storeOpenedList: "storeOpenedList",
  /** 店铺会员到期时间（毫秒时间戳） */
  sellerExpirationTime: "sellerExpirationTime",
  /** 店铺名称 */
  sellerSiteName: "sellerSiteName",
  /** 店铺 logo */
  sellerLogoImg: "sellerLogoImg",
  /** 店铺 favicon */
  sellerIconImg: "sellerIconImg",
} as const;

/** cookie 键 */
export const COOKIE_KEYS = {
  /** 登录用户信息（登录态判断） */
  userInfoSeller: "userInfoSeller",
} as const;

/**
 * 退出登录时需要清除的会话/店铺数据。
 *
 * 保留 uuid（设备标识）、setting（主题）、category（缓存）、saveLogin（记住登录状态）等无关键。
 */
export const LOGOUT_STORAGE_KEYS: string[] = [
  STORAGE_KEYS.accessToken,
  STORAGE_KEYS.refreshToken,
  STORAGE_KEYS.menuData,
  STORAGE_KEYS.currNav,
  STORAGE_KEYS.storeOpenedList,
  STORAGE_KEYS.sellerExpirationTime,
  STORAGE_KEYS.sellerSiteName,
  STORAGE_KEYS.sellerLogoImg,
  STORAGE_KEYS.sellerIconImg,
];

/** 旧键 → 新键（历史命名不统一的那些） */
const LEGACY_STORAGE_KEY_MAP: Array<[legacy: string, current: string]> = [
  ["seller_expiration_time", STORAGE_KEYS.sellerExpirationTime],
  ["sellersiteName", STORAGE_KEYS.sellerSiteName],
  ["sellerlogoImg", STORAGE_KEYS.sellerLogoImg],
];

/**
 * 把旧命名的键迁移到新键（幂等）。
 *
 * 只在「新键还没有值」时复制旧值，随后删除旧键；
 * 两端都有值时以新键为准，只清理旧键。
 *
 * @returns 实际迁移的键数量（便于启动时打日志/排查）
 */
export function migrateLegacyStorageKeys(): number {
  if (typeof window === "undefined" || !window.localStorage) return 0;
  let migrated = 0;
  for (const [legacy, current] of LEGACY_STORAGE_KEY_MAP) {
    const legacyValue = window.localStorage.getItem(legacy);
    if (legacyValue === null) continue;
    if (window.localStorage.getItem(current) === null) {
      window.localStorage.setItem(current, legacyValue);
      migrated++;
    }
    window.localStorage.removeItem(legacy);
  }
  return migrated;
}
