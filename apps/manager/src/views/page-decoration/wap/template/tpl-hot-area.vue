<template>
  <div class="layout">
    <div class="hot-area">
      <!-- <img :src="res.list[0].img" alt="" /> -->
      <hotzone
        :zones-init="hotzoneZones"
        :image="hotzoneImage"
        @change="changeHotzone"
      />
    </div>
  </div>
</template>
<script setup lang="ts">
import { computed } from "vue";
// 热区编辑器本体（接受 image / zonesInit、emit change）；
// @/components/hotzone/index.vue 是「弹窗包装」，只暴露 open() 与 changeZone/closeFlag
import hotzone from "@/components/hotzone/components/hotzone.vue";
import type { HotzoneSetting } from "@/components/hotzone/types";

/** 单个装修项：这个模板只读 img 与 zoneInfo */
interface HotAreaItem {
  img?: string;
  zoneInfo?: HotzoneSetting[];
}

const props = defineProps<{ res: { list: HotAreaItem[] } }>();

const res = computed(() => props.res);

const hotzoneImage = computed(() => res.value.list[0]?.img ?? "");

const hotzoneZones = computed<HotzoneSetting[]>(() => res.value.list[0]?.zoneInfo ?? []);

function changeHotzone(info: HotzoneSetting[]) {
  res.value.list[0].zoneInfo = info;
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