<template>
  <div class="layout">
    <div class="hot-area">
      <!-- <img :src="res.list[0].img" alt="" /> -->
      <hotzone
        :zones-init="(res.list[0].zoneInfo ?? []) as never[]"
        :image="res.list[0].img ?? ''"
        @change="changeHotzone"
      />
    </div>
  </div>
</template>
<script setup lang="ts">
// 热区编辑器本体（接受 image / zonesInit，emit change）；
// 而 @/views/shop/hotzone 是「弹窗包装」，只暴露 open() 和 changeZone/closeFlag
import hotzone from "@/views/shop/hotzone/components/hotzone.vue";

/** 装修数据：list[0] 是当前热区组件的配置 */
interface HotAreaItem {
  img?: string;
  zoneInfo?: unknown[];
  [key: string]: unknown;
}

const props = defineProps<{ res: { list: HotAreaItem[] } }>();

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
