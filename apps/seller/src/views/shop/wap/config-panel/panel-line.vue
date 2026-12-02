<template>
  <div class="panel-line">
    <div class="panel-header">
      <span class="panel-name">{{ res.name }}</span>
    </div>

    <div class="panel-card">
      <div class="section-title">颜色设置</div>
      <gradient-field
        v-model:start="res.options.bgColor1"
        v-model:end="res.options.bgColor2"
        :default-start="defaults.bgColor1"
        :default-end="defaults.bgColor2"
      />
      <color-field
        v-model="res.options.lineColor"
        label="线条颜色"
        :default-value="defaults.lineColor"
      />
    </div>

    <div class="panel-card panel-card-fill">
      <div class="section-title">样式设置</div>
      <segment-field
        v-model="res.options.lineStyle"
        label="线条样式"
        :options="lineStyleOptions"
      />
      <slider-field v-model="res.options.lineHeight" label="线条高度" :min="1" :max="100" />
      <slider-field v-model="res.options.paddingX" label="左右边距" :min="0" :max="40" />
      <slider-field v-model="res.options.pageGap" label="页面间距" :min="0" :max="100" />
    </div>
  </div>
</template>

<script setup lang="ts">
import ColorField from "../controls/color-field.vue";
import GradientField from "../controls/gradient-field.vue";
import SliderField from "../controls/slider-field.vue";
import SegmentField from "../controls/segment-field.vue";
import type { WapFloor } from "@/types/decorate";

/** 分割线楼层的可配置项 */
interface LineOptions {
  bgColor?: string;
  bgColor1: string;
  bgColor2: string;
  lineColor: string;
  lineStyle: string;
  lineHeight: number;
  paddingX: number;
  pageGap: number;
  [key: string]: unknown;
}

const DEFAULTS = {
  bgColor: "#FFFFFF",
  bgColor1: "#FFFFFF",
  bgColor2: "#FFFFFF",
  lineColor: "#979797",
  lineStyle: "dashed",
  lineHeight: 1,
  paddingX: 0,
  pageGap: 0,
};

defineOptions({ name: "PanelLine", hideDecorateTitle: true });

const props = defineProps<{ res: WapFloor<LineOptions> }>();

const defaults = DEFAULTS;

const lineStyleOptions = [
        { label: "虚线", value: "dashed" },
        { label: "实线", value: "solid" },
        { label: "点状线", value: "dotted" },
      ];
// 面板契约：用默认值补齐后直接改 res.options，保存链路自动感知
props.res.options = Object.assign({}, DEFAULTS, props.res.options);
</script>

<style scoped lang="scss">
@import "@/styles/decorate-panel.scss";

.panel-line {
  background: #f5f7fa;
  margin: 0 -20px;
  padding: 0 12px 12px;
  min-height: 100%;
  box-sizing: border-box;
}
</style>
