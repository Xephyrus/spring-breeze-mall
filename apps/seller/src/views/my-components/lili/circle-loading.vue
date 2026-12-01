<template>
  <div style="display: inline-block">
    <el-icon class="spin-icon-load" :size="18" color="#ff5c58">
      <Loading />
    </el-icon>
  </div>
</template>

<script setup lang="ts">
// @ts-nocheck -- 历史页面类型待补，见 apps/seller/README.md（迁移进度）
import { Loading } from "@element-plus/icons-vue";

defineOptions({ name: "circleLoading" });
</script>

<style lang="scss" scoped>
.spin-icon-load {
  animation: ani-demo-spin 1s linear infinite;
}
@keyframes ani-demo-spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
