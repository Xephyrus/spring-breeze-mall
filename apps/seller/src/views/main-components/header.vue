<template>
  <div>
    <el-row class="header">
      <img alt="平台 Logo" class="logo" :src="storeSideLogo" />
    </el-row>
  </div>
</template>

<script setup lang="ts">
import logoLilishopUrl from "@/assets/logo-lilishop.png";
import { onMounted, ref } from "vue";
import { loadSiteSettings } from "@/composables/use-site-settings";

import { STORAGE_KEYS } from "@/constants/storage-keys";

const storeSideLogo = ref(logoLilishopUrl);

function init() {
  getSite();
}

function applyFavicon(href?: string | null): void {
  if (!href || href === "undefined" || href === "null") return;
  const link =
    (document.querySelector("link[rel*='icon']") as HTMLLinkElement | null) ||
    document.createElement("link");
  link.type = "image/x-icon";
  link.href = href;
  link.rel = "shortcut icon";
  document.getElementsByTagName("head")[0].appendChild(link);
}

function getSite() {
  loadSiteSettings()
    .then((data) => {
      if (data) {
        const logo = data.storeSideLogo || data.domainLogo || "";
        const icon = data.storeSideIcon || data.domainIcon || "";
        const expirationTime = new Date().setHours(new Date().getHours() + 1);
        localStorage.setItem(STORAGE_KEYS.sellerExpirationTime, String(expirationTime));
        localStorage.setItem(STORAGE_KEYS.sellerSiteName, data.siteName || "");
        if (logo) localStorage.setItem(STORAGE_KEYS.sellerLogoImg, logo);
        if (icon) localStorage.setItem(STORAGE_KEYS.sellerIconImg, icon);
        localStorage.setItem("sellerCompanyName", data.companyName || "");
        localStorage.setItem("sellerCompanyUrl", data.companyUrl || "");
        storeSideLogo.value = logo || storeSideLogo.value;
        if (data.siteName) window.document.title = data.siteName;
        applyFavicon(icon);
      }
    })
    .catch(() => {});
}

onMounted(() => {
  init();
});
</script>

<style lang="scss" scoped>
.header {
  margin-bottom: 0;
  align-items: center;
  display: flex;
  justify-content: center !important;
}
.logo {
  width: 168px;
  height: auto;
}
</style>
