import { getCurrentPermissionList } from "@/api/index";
import lazyLoading from "./lazy-loading";
import { router } from "@/router/index";
import Cookies from "js-cookie";
import config from "@/config/index";
import { useAppStore } from "@/stores/app";
import type { MenuNode, MenuRoute, NavItem, OpenedTag, SellerProfile } from "@/types/menu";

import { COOKIE_KEYS, STORAGE_KEYS } from "@/constants/storage-keys";
/** 动态路由名（用于退出/切换账号时清理） */
interface UtilApi {
  dynamicRouteNames: string[];
  pickSellerProfile(raw: Partial<SellerProfile> | null | undefined): Partial<SellerProfile>;
  clearDynamicRoutes(): void;
  resolveRouteComponent(menu: MenuNode): (() => Promise<unknown>) | null;
  collectLeafRoutes(routes: MenuRoute[], result?: MenuRoute[], parentPath?: string): MenuRoute[];
  registerDynamicRoutes(menuData: MenuNode[], options?: { rematch?: boolean }): void;
  bootstrapDynamicRoutesFromCache(): boolean;
  getSiteName(): string;
  title(title?: string): void;
  oneOf<T>(ele: T, targetArr: T[]): boolean;
  getRouterObjByName(routers: MenuRoute[] | undefined, name: string): MenuRoute | null;
  handleTitle(
    vm: unknown,
    item: MenuRoute | MenuNode | null | undefined,
  ): string | Record<string, string>;
  setCurrentPath(name: string): OpenedTag[];
  openNewPage(name: string, argu?: unknown, query?: unknown): void;
  toDefaultPage(
    routers: MenuRoute[],
    name: string | undefined,
    route: { replace(location: { name?: string }): unknown },
    next: () => void,
  ): void;
  initRouter(): void;
  initAllMenuData(constRoutes: MenuRoute[], data: MenuNode[]): void;
  initMenuData(data: MenuNode[]): void;
  initRouterNode(routers: MenuRoute[], data: MenuNode[]): void;
  getFirstRouterName(routeName?: string): string | null;
}

const util = {} as UtilApi;

// 避免旧缓存中的已下线菜单重新注册路由
const DEPRECATED_FRONT_ROUTES = new Set<string>([
  "promotion/flash-discount/flash-discount",
  "promotion/nth-item-discount/nth-item-discount",
]);

/** 店铺主页一级菜单 */
export const HOME_NAV_NAME = "home";
export const HOME_NAV_ITEM: NavItem = { name: HOME_NAV_NAME, title: "主页" };

/** 静态路由名，禁止被动态路由清理误删 */
const STATIC_ROUTE_NAMES = new Set<string>([
  "home-index",
  "change-password",
  "message-index",
  "main",
  "renovation",
  "login",
  "forget-password",
]);

util.dynamicRouteNames = [];

/**
 * 提取商家端会话必需的基础展示字段，避免超长经营范围或入驻详情导致 Cookie 超限
 */
util.pickSellerProfile = function (raw) {
  if (!raw) return {};
  return {
    id: raw.id,
    storeId: raw.storeId || raw.id,
    storeName: raw.storeName,
    storeLogo: raw.storeLogo,
    nickName: raw.nickName,
    storeDisable: raw.storeDisable,
    serviceScore: raw.serviceScore,
    deliveryScore: raw.deliveryScore,
    descriptionScore: raw.descriptionScore,
  };
};

util.clearDynamicRoutes = function () {
  util.dynamicRouteNames.forEach((name) => {
    if (STATIC_ROUTE_NAMES.has(name)) {
      return;
    }
    if (router.hasRoute(name)) {
      router.removeRoute(name);
    }
  });
  util.dynamicRouteNames = util.dynamicRouteNames.filter((name) => !STATIC_ROUTE_NAMES.has(name));
};

util.resolveRouteComponent = function (menu) {
  const routeKey =
    menu.frontRoute ||
    (typeof menu.component === "string" && menu.component && menu.component !== "main"
      ? menu.component
      : "");
  return routeKey ? (lazyLoading(routeKey) as () => Promise<unknown>) : null;
};

util.collectLeafRoutes = function (routes, result = [], parentPath = "") {
  routes.forEach((route) => {
    let segment = route.path != null ? String(route.path) : "";
    segment = segment.replace(/^\//, "");
    const fullPath = [parentPath, segment].filter(Boolean).join("/");
    const hasChildren = route.children && route.children.length > 0;

    if (hasChildren) {
      util.collectLeafRoutes(route.children as MenuRoute[], result, fullPath);
    } else if (
      route.name &&
      typeof route.component === "function" &&
      !String(route.name).endsWith("__layout")
    ) {
      result.push({
        path: fullPath || segment || route.name,
        name: route.name,
        component: route.component,
        meta: route.meta || {},
      });
    }
  });
  return result;
};

util.registerDynamicRoutes = function (menuData, options = {}) {
  const { rematch = true } = options;
  const pendingPath = router.currentRoute.value.fullPath;
  const pendingUnmatched = router.currentRoute.value.matched.length === 0;

  util.clearDynamicRoutes();
  const constRoutes: MenuRoute[] = [];
  util.initAllMenuData(constRoutes, menuData);

  const leaves: MenuRoute[] = [];
  constRoutes.forEach((top) => {
    const base = (top.path || "").replace(/^\//, "");
    if (top.children && top.children.length) {
      util.collectLeafRoutes(top.children, leaves, base);
    } else if (
      top.name &&
      typeof top.component === "function" &&
      !String(top.name).endsWith("__layout")
    ) {
      leaves.push({
        path: base || top.name,
        name: top.name,
        component: top.component,
        meta: top.meta || {},
      });
    }
  });

  leaves.forEach((leaf) => {
    const path = (leaf.path || leaf.name || "").replace(/^\//, "");
    let component = leaf.component;
    if (typeof component === "string") {
      component = util.resolveRouteComponent({ component });
    }
    if (
      typeof component !== "function" ||
      STATIC_ROUTE_NAMES.has(leaf.name as string) ||
      router.hasRoute(leaf.name as string)
    ) {
      return;
    }
    router.addRoute("other-router", {
      path,
      name: leaf.name,
      component: component as () => Promise<unknown>,
      meta: leaf.meta,
    });
    util.dynamicRouteNames.push(leaf.name as string);
  });

  if (!router.hasRoute("error-404")) {
    router.addRoute({
      path: "/:pathMatch(.*)*",
      name: "error-404",
      component: lazyLoading("error-page/404"),
      meta: { title: "404-页面不存在" },
    });
    util.dynamicRouteNames.push("error-404");
  }

  if (rematch && pendingUnmatched && pendingPath && pendingPath !== "/login") {
    const resolved = router.resolve(pendingPath);
    if (resolved.matched.length > 0) {
      router.replace(pendingPath).catch(() => undefined);
    }
  }
};

util.bootstrapDynamicRoutesFromCache = function () {
  if (!Cookies.get(COOKIE_KEYS.userInfoSeller)) {
    return false;
  }
  try {
    const raw = window.localStorage.getItem(STORAGE_KEYS.menuData);
    if (!raw) {
      return false;
    }
    util.registerDynamicRoutes(JSON.parse(raw) as MenuNode[], { rematch: false });
    return true;
  } catch (e) {
    console.warn("[router] menuData parse failed", e);
    return false;
  }
};

/** 站点名称：优先取接口下发并缓存的站点名，兜底用本地配置 */
util.getSiteName = function () {
  return window.localStorage.getItem(STORAGE_KEYS.sellerSiteName) || config.title;
};

util.title = function (rawTitle) {
  const siteName = util.getSiteName();
  const title = rawTitle ? `${rawTitle} - ${siteName}商家后台` : `${siteName} 商家后台`;
  window.document.title = title;
};

util.oneOf = function (ele, targetArr) {
  return targetArr.indexOf(ele) >= 0;
};

util.getRouterObjByName = function (routers, name) {
  if (!name || !routers || !routers.length) {
    return null;
  }
  let routerObj: MenuRoute | null;
  for (const item of routers) {
    if (item.name === name) {
      return item;
    }
    routerObj = util.getRouterObjByName(item.children, name);
    if (routerObj) {
      return routerObj;
    }
  }
  return null;
};

util.handleTitle = function (_vm, item) {
  if (!item) {
    return "";
  }
  return item.title ?? "";
};

util.setCurrentPath = function (name) {
  const appStore = useAppStore();
  let title: string | Record<string, string> = "";
  let isOtherRouter = false;
  appStore.routers.forEach((item) => {
    if (item.children?.length === 1) {
      if (item.children[0].name === name) {
        title = util.handleTitle(null, item);
        if (item.name === "other-router") {
          isOtherRouter = true;
        }
      }
    } else {
      item.children?.forEach((child) => {
        if (child.name === name) {
          title = util.handleTitle(null, child);
          if (item.name === "other-router") {
            isOtherRouter = true;
          }
        }
      });
    }
  });

  let currentPathArr: OpenedTag[];
  if (name === "home-index") {
    currentPathArr = [
      {
        title: String(
          util.handleTitle(null, util.getRouterObjByName(appStore.routers, "home-index")),
        ),
        path: "",
        name: "home-index",
      },
    ];
  } else if ((name.indexOf("_index") >= 0 || isOtherRouter) && name !== "home-index") {
    currentPathArr = [
      {
        title: String(
          util.handleTitle(null, util.getRouterObjByName(appStore.routers, "home-index")),
        ),
        path: "/home",
        name: "home-index",
      },
      {
        title: String(title),
        path: "",
        name,
      },
    ];
  } else {
    const currentPathObj = appStore.routers.filter((item) => {
      if (!item.children || item.children.length <= 1) {
        return item.children?.[0]?.name === name;
      }
      return item.children.some((child) => child.name === name);
    })[0];

    if (!currentPathObj) {
      currentPathArr = [];
    } else if ((currentPathObj.children?.length ?? 0) <= 1 && currentPathObj.name === "home") {
      currentPathArr = [{ title: "首页", path: "", name: "home-index" }];
    } else if ((currentPathObj.children?.length ?? 0) <= 1 && currentPathObj.name !== "home") {
      currentPathArr = [
        { title: "首页", path: "/home", name: "home-index" },
        { title: String(currentPathObj.title ?? ""), path: "", name },
      ];
    } else {
      const childObj = currentPathObj.children?.filter((child) => child.name === name)[0];
      currentPathArr = [
        { title: "首页", path: "/home", name: "home-index" },
        {
          title: String(currentPathObj.title ?? ""),
          path: "",
          name: currentPathObj.name as string,
        },
        {
          title: String(childObj?.title ?? ""),
          path: `${currentPathObj.path ?? ""}/${childObj?.path ?? ""}`,
          name,
        },
      ];
    }
  }

  return currentPathArr;
};

util.openNewPage = function (name, argu, query) {
  const appStore = useAppStore();
  const storeOpenedList = appStore.storeOpenedList;
  const openedPageLen = storeOpenedList.length;
  let i = 0;
  let tagHasOpened = false;
  while (i < openedPageLen) {
    if (name === storeOpenedList[i].name) {
      appStore.updateOpenedList({
        index: i,
        argu: argu,
        query: query,
      });
      tagHasOpened = true;
      break;
    }
    i++;
  }
  if (!tagHasOpened) {
    const matched = appStore.tagsList.filter((item) => {
      if (item.children) {
        return name === item.children[0].name;
      }
      return name === item.name;
    });
    const found = matched[0];
    if (found) {
      const tag = (found.children ? found.children[0] : found) as unknown as OpenedTag;
      if (argu) tag.argu = argu;
      if (query) tag.query = query;
      appStore.increateTag(tag);
    }
  }
};

util.toDefaultPage = function (routers, name, route, next) {
  const len = routers.length;
  let i = 0;
  let notHandle = true;
  while (i < len) {
    if (routers[i].name === name && routers[i].children && routers[i].redirect === undefined) {
      route.replace({
        name: routers[i].children?.[0]?.name,
      });
      notHandle = false;
      next();
      break;
    }
    i++;
  }
  if (notHandle) {
    next();
  }
};

util.initRouter = function () {
  const appStore = useAppStore();
  const constRoutes: MenuRoute[] = [];
  const userInfo = Cookies.get(COOKIE_KEYS.userInfoSeller);
  if (!userInfo) {
    return;
  }
  if (!appStore.added) {
    void getCurrentPermissionList().then((res) => {
      if (!res.success) return false;
      // 权限接口返回的是菜单树，api 层标的是 unknown，这里按实际结构断言
      const menuData = (res.result ?? []) as unknown as MenuNode[];

      for (let i = 0; i < menuData.length; i++) {
        const t = menuData[i].children ?? [];
        for (let k = 0; k < t.length; k++) {
          const tt = t[k].children ?? [];
          for (let z = 0; z < tt.length; z++) {
            tt[z].children = null;
            tt[z].firstRouterName = menuData[i].name;
          }
        }
      }

      if (!menuData) {
        return;
      }
      util.initAllMenuData(constRoutes, menuData);
      util.registerDynamicRoutes(menuData);
      appStore.updateAppRouter(
        constRoutes.filter((item) => (item.children?.length ?? 0) > 0) as never,
      );
      util.initMenuData(menuData);
      window.localStorage.setItem(STORAGE_KEYS.menuData, JSON.stringify(menuData));
      appStore.setAdded(true);
      return true;
    });
  } else {
    const data = window.localStorage.getItem(STORAGE_KEYS.menuData);
    if (!data) {
      appStore.setAdded(false);
      util.initRouter();
      return;
    }
    const menuData = JSON.parse(data) as MenuNode[];
    util.registerDynamicRoutes(menuData);
    util.initMenuData(menuData);
  }
};

util.initAllMenuData = function (constRoutes, data) {
  const allMenuData: MenuNode[] = [];
  data.forEach((e) => {
    if (e.level === 0) {
      (e.children ?? []).forEach((item) => {
        allMenuData.push(item);
      });
    }
  });
  util.initRouterNode(constRoutes, allMenuData);
};

util.initMenuData = function (data) {
  const appStore = useAppStore();
  // 全量导航与搜索只使用当前账号权限接口返回的菜单，沿用已下线菜单过滤规则
  appStore.navigationMenus = data
    .map((top) => {
      const children: MenuRoute[] = [];
      util.initRouterNode(children, top.children ?? []);
      return {
        ...top,
        children: children.filter((group) => group.children?.length),
      } as MenuRoute;
    })
    .filter((top) => (top.children?.length ?? 0) > 0);

  const navList: NavItem[] = [{ ...HOME_NAV_ITEM }];
  appStore.navigationMenus.forEach((e) => {
    navList.push({ name: String(e.name ?? ""), title: String(e.title ?? "") });
  });
  appStore.setNavList(navList);

  let currNav = window.localStorage.getItem(STORAGE_KEYS.currNav);
  if (!navList.some((item) => item.name === currNav)) {
    currNav = HOME_NAV_NAME;
  }
  appStore.setCurrNav(currNav ?? HOME_NAV_NAME);

  // 首页也必须准备全部标签入口；切换栏目只更新展示，不能依赖再次初始化路由补齐标签
  appStore.tagsList = appStore.routers.flatMap((item) => item.children ?? []) as never;

  appStore.updateMenulist(
    (appStore.navigationMenus.find((item) => item.name === currNav)?.children ?? []) as never,
  );
};

util.initRouterNode = function (routers, data) {
  for (const item of data) {
    if (item.frontRoute && DEPRECATED_FRONT_ROUTES.has(item.frontRoute)) {
      continue;
    }
    const menu = Object.assign({}, item) as MenuRoute;
    const hasChildren = (item.children?.length ?? 0) > 0;
    if (
      !hasChildren &&
      (menu.frontRoute === "promotion/full-discount/full-discount" ||
        menu.name === "full-discount" ||
        menu.name === "full-cut") &&
      menu.title === "满额活动"
    ) {
      menu.title = "满减活动";
    }

    if (hasChildren) {
      menu.children = [];
      if (menu.name) {
        menu.name = `${menu.name}__layout`;
      }
      util.initRouterNode(menu.children, item.children ?? []);
      const layoutComponent = util.resolveRouteComponent(menu as MenuNode);
      if (layoutComponent) {
        menu.component = layoutComponent;
      } else {
        delete menu.component;
      }
    } else {
      const component = util.resolveRouteComponent(menu as MenuNode);
      if (component) {
        menu.component = component;
      } else {
        delete menu.component;
      }
    }

    const meta: Record<string, unknown> = {};
    // 站点后缀统一由 util.title 在路由跳转时动态拼接，避免初始化时定死
    meta.title = menu.title ? menu.title : null;
    meta.firstRouterName = item.firstRouterName;
    meta.keepAlive = menu.keepAlive ? true : false;
    menu.meta = meta;

    routers.push(menu);
  }
};

util.getFirstRouterName = function (routeName) {
  if (!routeName) {
    return null;
  }
  const raw = window.localStorage.getItem(STORAGE_KEYS.menuData);
  if (!raw) {
    return null;
  }
  try {
    const menuData = JSON.parse(raw) as MenuNode[];
    for (const top of menuData) {
      const level1 = top.children ?? [];
      for (const mid of level1) {
        const leaves = mid.children ?? [];
        for (const leaf of leaves) {
          if (leaf.name === routeName) {
            return leaf.firstRouterName || top.name || null;
          }
        }
      }
    }
  } catch (e) {
    console.warn("[util] getFirstRouterName failed", e);
  }
  return null;
};

export default util;
