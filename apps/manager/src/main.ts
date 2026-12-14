import { createApp } from "vue";
import { createPinia } from "pinia";
import "./styles/theme.scss";
import "@/styles/common.scss";
import "@/styles/tinymce.scss";
import App from "./app.vue";
import { router } from "./router/index";
import i18n from "@/locale/index";
import { setupElementPlus } from "@/plugins/element";
import { setupImgFallback } from "@/utils/img-fallback";
import breezeDialog from "@/components/breeze-dialog/index.vue";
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
import { md5 } from "@/utils/md5";
import * as filters from "@/utils/filters";
import config from "@/config/index";

const { aMapSecurityJsCode, mainColor } = config;

if (aMapSecurityJsCode) {
  window._AMapSecurityConfig = {
    securityJsCode: aMapSecurityJsCode,
  };
}

const PC_URL = BASE.PC_URL;

const WAP_URL = BASE.WAP_URL;

// 刷新深链（如 /member/user-manage）前先从缓存注册动态路由
util.bootstrapDynamicRoutesFromCache();

const app = createApp(App);

// 富文本统一走白名单清洗：模板里用 v-html="$sanitizeHtml(x)"，避免存储型 XSS
app.config.globalProperties.$sanitizeHtml = sanitizeHtml;

setupElementPlus(app);
setupImgFallback();
installVueQr(app);

app.use(router);
app.use(createPinia());
app.use(i18n);

app.component("breezeDialog", breezeDialog);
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

app.config.globalProperties.linkTo = function (goodsId: string | number, skuId?: string | number) {
  let src: string;
  if (skuId) {
    src = `${PC_URL}/goodsDetail?skuId=${skuId}&goodsId=${goodsId}`;
  } else {
    src = `${PC_URL}/goodsDetail?goodsId=${goodsId}`;
  }
  window.open(src, "_blank");
};

app.config.globalProperties.wapLinkTo = function (
  goodsId: string | number,
  skuId?: string | number,
) {
  if (skuId) {
    return `${WAP_URL}/pages/product/goods?id=${skuId}&goodsId=${goodsId}`;
  }
  return `${WAP_URL}/pages/product/goods?goodsId=${goodsId}`;
};

router.isReady().then(() => {
  app.mount("#app");
});

window.addEventListener("unhandledrejection", (event: PromiseRejectionEvent) => {
  const reason = event.reason as { isAxiosError?: boolean } | undefined;
  if (reason?.isAxiosError) {
    event.preventDefault();
  }
});

export { app, util };
