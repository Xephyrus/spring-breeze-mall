<template>
  <div class="layout">
    <div class="hot-area">
      <!-- <img :src="res.list[0].img" alt="" /> -->
      <hotzone @changeZone="changeHotzone" :zonesInit="res.list[0].zoneInfo" :image="res.list[0].img"></hotzone>
    </div>
  </div>
</template>
<script setup lang="ts">
import hotzone from "@/views/shop/hotzone";

const props = defineProps(["res"]);

function changeHotzone(info: unknown[]): void {
  props.res.list[0].zoneInfo = info;
}
</script>
<style lang="scss" scoped>
@import "@spring-breeze/shared/styles/decorate/tpl.scss";
.hot-area {
  width: 100%;
  display: block;
  overflow: hidden;
  > img {
    width: 300px;
    height: 500px;
  }
}
</style>