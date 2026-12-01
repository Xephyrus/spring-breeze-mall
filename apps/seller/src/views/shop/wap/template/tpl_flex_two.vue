<template>
  <div class="layout" :style="wrapperStyle">
    <div class="flex-two" :style="gapStyle">
      <div class="flex-item" :style="imgStyle">
        <img :src="res.list[0].img" alt />
      </div>
      <div class="flex-item" :style="imgStyle">
        <img :src="res.list[1].img" alt />
      </div>
    </div>
  </div>
</template>
<script setup lang="ts">
// @ts-nocheck -- 历史页面类型待补，见 apps/seller/README.md（迁移进度）
import { computed } from "vue";
import { cubeWrapperStyle, cubeImgStyle, cubeGapStyle } from "@/utils/decorate/cube-style";

defineOptions({ title: "两张横图" });
const props = defineProps(["res"]);

const wrapperStyle = computed(() => cubeWrapperStyle(props.res));
const imgStyle = computed(() => cubeImgStyle(props.res));
const gapStyle = computed(() => cubeGapStyle(props.res));
</script>
<style lang="scss" scoped>
@import "@spring-breeze/shared/styles/decorate/tpl.scss";
.flex-two {
  width: 100%;
  display: flex;
  height: 110px;
  overflow: hidden;
}
.flex-item {
  flex: 1;
  min-width: 0;
  > img {
    display: block;
    width: 100%;
    height: 100%;
  }
}
</style>
