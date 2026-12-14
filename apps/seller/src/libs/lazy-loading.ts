import type { Component } from "vue";

/**
 * 视图懒加载解析器：后端菜单只存相对路径（如 `goods/index`，即 `breeze_store_menu.front_route`），
 * 这里映射成动态 import。
 *
 * 命名约定：`front_route` 与 `views/` 下的文件路径保持一致（kebab-case）。
 * 显式表用于「菜单路径 ≠ 文件路径」的历史页面，新增页面请优先修正菜单数据而不是加映射。
 *
 * 实现要点（踩过的坑）：早先这里写的是模板字符串动态导入
 * `import(`@/views/${url}.vue`)`。Vite 对带变量的动态导入**只支持一级路径**，
 * 遇到 `goods/goods-seller/goods` 这种多级路径会在运行时报
 * "Unknown variable dynamic import ... only represent file names one level deep"，
 * 菜单点开即白屏。改用 `import.meta.glob` 建立全量映射后不再有层级限制。
 */
type AsyncView = () => Promise<Component | { default: Component }>;

// 相对路径 glob：key 形如 `../views/goods/goods-seller/goods.vue`
const viewModules = import.meta.glob("../views/**/*.vue") as Record<string, AsyncView>;

/** 菜单路径与视图文件不一致时的别名 */
const explicitViews: Record<string, AsyncView> = {
  // 商品发布/编辑三步页（菜单只记了入口名）
  "goods-operation": () => import("@/views/goods/goods-seller/goods-operation.vue"),
  // 消息中心
  message: () => import("@/views/message/message.vue"),
};

function viewKey(viewPath: string): string {
  return `../views/${viewPath}.vue`;
}

/**
 * 依次尝试：原样 → 目录 index → 全小写 → 全小写 + index。
 * 兜底历史菜单数据里残留的驼峰 front_route，否则这类菜单会整页空白，
 * 只在控制台报 "view not found"。
 */
function findLoader(viewPath: string): AsyncView | undefined {
  const candidates = [
    viewPath,
    `${viewPath}/index`,
    viewPath.toLowerCase(),
    `${viewPath.toLowerCase()}/index`,
  ];
  for (const candidate of candidates) {
    const loader = viewModules[viewKey(candidate)];
    if (loader) return loader;
  }
  return undefined;
}

export default (url: string): AsyncView => {
  const loader = explicitViews[url] || findLoader(url);
  if (loader) {
    return loader;
  }
  console.error(`[lazyLoading] view not found: ${url}`);
  return (
    viewModules[viewKey("error-page/404")] ||
    (() => Promise.reject(new Error(`View not found: ${url}`)))
  );
};
