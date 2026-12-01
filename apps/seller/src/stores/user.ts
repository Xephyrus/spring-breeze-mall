import { defineStore } from "pinia";
import Cookies from "js-cookie";
import { removeStore } from "@spring-breeze/shared";
import { useAppStore } from "@/stores/app";
import { COOKIE_KEYS, LOGOUT_STORAGE_KEYS } from "@/constants/storage-keys";

export const useUserStore = defineStore("user", {
  actions: {
    logout(): void {
      Cookies.remove(COOKIE_KEYS.userInfoSeller);
      // 精确清除会话相关键（键名统一在 constants/storage-keys.ts 维护），
      // 不再 localStorage.clear() 误删无关数据
      LOGOUT_STORAGE_KEYS.forEach((key) => removeStore(key));
      // 导航和已打开标签属于当前账号，退出时同步清理内存，避免下一账号复用旧权限菜单
      const appStore = useAppStore();
      appStore.navigationMenus = [];
      appStore.setNavList([]);
      appStore.updateMenulist([]);
      appStore.setCurrNav("");
      appStore.setAdded(false);
      appStore.setUnreadMessageCount(0);
      appStore.resetNavigationRoutes();
      appStore.storeOpenedList = [{ title: "首页", path: "", name: "home-index" }];
    },
  },
});
