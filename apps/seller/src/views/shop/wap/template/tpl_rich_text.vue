<template>
  <div
    class="tpl-rich-text"
    :style="{
      background: richBg,
      padding: `0 ${px(res.paddingX ?? 12)}`,
      marginBottom: px(res.pageGap ?? 0),
      borderRadius: px(res.borderRadius ?? 0),
      overflow: 'hidden',
    }"
  >
    <div class="rich-content" v-html="$sanitizeHtml(res.content ?? '')"></div>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";

defineOptions({ name: "tpl_rich_text" });

const props = defineProps<{
  res: { name?: string; content?: string; [key: string]: unknown };
}>();

/** 设计稿单位（px 的一半）换算 */
function px(v: unknown): string {
  return `${(Number(v) || 0) / 2}px`;
}

const richBg = computed(() => {
  const res = props.res || {};
  if (res.bgColor1 !== undefined) {
    return !res.bgColor2 || res.bgColor1 === res.bgColor2
      ? res.bgColor1
      : `linear-gradient(180deg, ${res.bgColor1}, ${res.bgColor2})`;
  }
  return res.bgColor || "#FFFFFF";
});
</script>

<style scoped lang="scss">
.rich-content {
  :deep(img) {
    max-width: 100%;
    height: auto;
  }
}
</style>
