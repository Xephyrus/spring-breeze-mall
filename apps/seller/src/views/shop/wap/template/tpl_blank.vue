<template>
  <div
    class="tpl-blank"
    :style="{
      background: blankBg,
      height: px(res.height ?? 10),
      margin: `0 ${px(res.paddingX ?? 0)} ${px(res.pageGap ?? 0)}`,
    }"
  ></div>
</template>

<script setup lang="ts">
import { computed } from "vue";

const px = (v: unknown) => `${(Number(v) || 0) / 2}px`;

defineOptions({ name: "tpl_blank" });

/** 空白楼层的入参：面板保存的是散字段（bgColor1/height/paddingX…），这里按需读取 */
interface BlankRes {
  bgColor?: string;
  bgColor1?: string;
  bgColor2?: string;
  height?: number | string;
  paddingX?: number | string;
  pageGap?: number | string;
  [key: string]: unknown;
}

const props = withDefaults(defineProps<{ res?: BlankRes }>(), {
  res: () => ({}),
});

const blankBg = computed(() => {
  const res = props.res || {};
  if (res.bgColor1 !== undefined) {
    return !res.bgColor2 || res.bgColor1 === res.bgColor2
      ? res.bgColor1
      : `linear-gradient(180deg, ${res.bgColor1}, ${res.bgColor2})`;
  }
  return res.bgColor || "#f5f5f5";
});
</script>
