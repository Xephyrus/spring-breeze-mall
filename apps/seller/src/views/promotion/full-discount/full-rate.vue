<!--
  商家端-满折活动列表页
  @author Bulbasaur
  @since 2026-11-09
-->
<template>
  <FullDiscountList default-activity-type="FULL_RATE" />
</template>

<script setup lang="ts">
// @ts-nocheck -- 历史页面类型待补，见 apps/seller/README.md（迁移进度）
import FullDiscountList from "./full-discount.vue";

defineOptions({ name: "store-full-rate" });
</script>
