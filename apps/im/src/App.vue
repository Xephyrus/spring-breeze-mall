<template>
  <!-- element-plus 改为按需引入后，语言包通过 ConfigProvider 提供（原来是 app.use(ElementPlus, { locale })） -->
  <el-config-provider :locale="zhCn">
    <div id="app">
      <router-view v-if="showView" />
    </div>
  </el-config-provider>
</template>
<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, ref } from "vue";
import zhCn from "element-plus/es/locale/lang/zh-cn";
import { setRefreshView } from "@/utils/view-refresh";

defineOptions({ name: "App" });

// 用于点击当前页的router时，刷新当前页
const showView = ref(true);

let beforeUnload = 0;

let handlerDelta = 0;

function refreshView() {
  showView.value = false;
  nextTick(() => {
    showView.value = true;
  });
}

function beforeunloadHandler() {
  beforeUnload = Date.now();
}

/** 页面关闭后：若关闭极快则清本地缓存（原 unload 逻辑） */
function unloadHandler(_e: PageTransitionEvent) {
  handlerDelta = Date.now() - beforeUnload;
  if (handlerDelta <= 5) {
    window.localStorage.clear();
    localStorage.setItem("btnHide", "1");
  }
}

onMounted(() => {
  setRefreshView(refreshView);
  window.addEventListener("beforeunload", beforeunloadHandler);
  // unload 事件已被 Chrome 弃用（Permissions-Policy 禁止），改用 pagehide
  window.addEventListener("pagehide", unloadHandler);
});
onBeforeUnmount(() => {
  window.removeEventListener("beforeunload", beforeunloadHandler);
  window.removeEventListener("pagehide", unloadHandler);
});
</script>
