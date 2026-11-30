import type { App } from "vue";
import { unitPrice } from "@spring-breeze/shared/money";

export { unitPrice };

/** 注册全局过滤器到 app.config.globalProperties.$filters */
export function setupFilters(app: App): void {
  app.config.globalProperties.$filters = {
    unitPrice,
  };
}
