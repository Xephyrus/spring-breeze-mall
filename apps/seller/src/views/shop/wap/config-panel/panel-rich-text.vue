<template>
  <div class="panel-rich-text">
    <div class="panel-header">
      <span class="panel-name">{{ res.name }}</span>
      <div class="panel-tabs">
        <div
          v-for="tab in tabs"
          :key="tab.key"
          class="panel-tab"
          :class="{ active: activeTab === tab.key }"
          @click="activeTab = tab.key"
        >
          {{ tab.title }}
        </div>
      </div>
    </div>

    <template v-if="activeTab === 'content'">
      <div class="panel-card panel-card-fill">
        <div class="section-title">富文本内容</div>
        <editor v-model="res.options.content" height="300px" />
      </div>
    </template>

    <template v-else>
      <div class="panel-card">
        <div class="section-title">颜色设置</div>
        <gradient-field
          v-model:start="res.options.bgColor1"
          v-model:end="res.options.bgColor2"
          :default-start="defaults.bgColor1"
          :default-end="defaults.bgColor2"
        />
      </div>

      <div class="panel-card">
        <div class="section-title">边距设置</div>
        <slider-field v-model="res.options.paddingX" label="左右边距" :min="0" :max="40" />
        <slider-field v-model="res.options.pageGap" label="页面间距" :min="0" :max="100" />
      </div>

      <div class="panel-card panel-card-fill">
        <div class="section-title">圆角设置</div>
        <slider-field v-model="res.options.borderRadius" label="背景圆角" :min="0" :max="30" />
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import editor from "@/views/breeze-components/editor/index.vue";
import GradientField from "../controls/gradient-field.vue";
import SliderField from "../controls/slider-field.vue";
import type { WapFloor } from "@/types/decorate";

/** 富文本楼层的可配置项 */
interface RichTextOptions {
  content: string;
  bgColor?: string;
  bgColor1: string;
  bgColor2: string;
  paddingX: number;
  pageGap: number;
  borderRadius: number;
  [key: string]: unknown;
}

const DEFAULTS = {
  content: "",
  bgColor: "#FFFFFF",
  bgColor1: "#FFFFFF",
  bgColor2: "#FFFFFF",
  paddingX: 12,
  pageGap: 0,
  borderRadius: 0,
};

defineOptions({ name: "PanelRichText", hideDecorateTitle: true });

const props = defineProps<{ res: WapFloor<RichTextOptions> }>();

const defaults = DEFAULTS;

const activeTab = ref<"content" | "style">("content");
const tabs: Array<{ key: "content" | "style"; title: string }> = [
  { key: "content", title: "内容" },
  { key: "style", title: "样式" },
];
// 面板契约：用默认值补齐后直接改 res.options，保存链路自动感知
props.res.options = Object.assign({}, DEFAULTS, props.res.options);
</script>

<style scoped lang="scss">
@import "@/styles/decorate-panel.scss";

.panel-rich-text {
  background: #f5f7fa;
  margin: 0 -20px;
  padding: 0 12px 12px;
  min-height: 100%;
  box-sizing: border-box;
}
</style>
