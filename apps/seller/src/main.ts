import { createApp } from "vue";
import { createPinia } from "pinia";
import "./styles/common.scss";
import "./styles/theme.scss";
import App from "./app.vue";
import { router } from "./router/index";
import { setupElementPlus } from "@/plugins/element";
import { setupLegacyMessage } from "@/utils/message";
import { setupImgFallback } from "@/utils/img-fallback";
import liliDialog from "@/views/lili-dialog/index.vue";
import PriceColorScheme from "@spring-breeze/shared/components/PriceColorScheme.vue";
import { install as installVueQr } from "vue-qr";
import {
  getRequest,
  postRequest,
  putRequest,
  deleteRequest,
  importRequest,
  uploadFileRequest,
} from "@/libs/axios";
import { setStore, getStore, removeStore, sanitizeHtml } from "@spring-breeze/shared";
import util from "@/libs/util";
import { md5 } from "@/utils/md5.js";
import * as filters from "@/utils/filters";
import config from "@/config/index";
import { migrateLegacyStorageKeys } from "@/constants/storage-keys";

const { aMapSecurityJsCode, mainColor } = config;

if (aMapSecurityJsCode) {
  window._AMapSecurityConfig = {
    securityJsCode: aMapSecurityJsCode,
  };
}

const PC_URL = BASE.PC_URL;
const WAP_URL = BASE.WAP_URL;

// 历史存储键（seller_expiration_time / sellersiteName / sellerlogoImg）先迁移到统一命名，
// 必须在使用 getStore 之前执行，避免老用户丢登录态或店铺信息
migrateLegacyStorageKeys();

util.bootstrapDynamicRoutesFromCache();

const app = createApp(App);

// 富文本统一走白名单清洗：模板里用 v-html="$sanitizeHtml(x)"，避免存储型 XSS
app.config.globalProperties.$sanitizeHtml = sanitizeHtml;

setupElementPlus(app);
setupLegacyMessage(app);
setupImgFallback();
installVueQr(app);

app.use(router);
app.use(createPinia());

app.component("liliDialog", liliDialog);
app.component("priceColorScheme", PriceColorScheme);

app.config.globalProperties.getRequest = getRequest;
app.config.globalProperties.postRequest = postRequest;
app.config.globalProperties.putRequest = putRequest;
app.config.globalProperties.deleteRequest = deleteRequest;
app.config.globalProperties.importRequest = importRequest;
app.config.globalProperties.uploadFileRequest = uploadFileRequest;
app.config.globalProperties.setStore = setStore;
app.config.globalProperties.getStore = getStore;
app.config.globalProperties.removeStore = removeStore;
app.config.globalProperties.$mainColor = mainColor;
app.config.globalProperties.md5 = md5;
app.config.globalProperties.$filters = filters;

app.config.globalProperties.linkTo = function (goodsId: string, skuId: string): void {
  window.open(`${PC_URL}/goodsDetail?skuId=${skuId}&goodsId=${goodsId}`, "_blank");
};

app.config.globalProperties.wapLinkTo = function (goodsId: string, skuId: string): string {
  return `${WAP_URL}/pages/product/goods?id=${skuId}&goodsId=${goodsId}`;
};

void router.isReady().then(() => {
  app.mount("#app");
});

// axios 拦截器已对所有请求失败统一弹出提示（Message.error），
// 调用方未写 .catch 的 axios rejection 不再触发开发环境错误弹层；
// 非 axios 的未处理 rejection（真代码 bug）仍会正常暴露
window.addEventListener("unhandledrejection", (event) => {
  const reason = event.reason as { isAxiosError?: boolean } | undefined;
  if (reason?.isAxiosError) {
    event.preventDefault();
  }
});

export { app, util };
