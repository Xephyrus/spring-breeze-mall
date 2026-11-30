<template>
  <div class="panel-coupon">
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
        <div class="section-title">展示设置</div>
        <div class="ctrl-row">
          <div class="ctrl-label">标题</div>
          <div class="ctrl-body">
            <el-input v-model="firstItem.title" />
          </div>
        </div>
        <slider-field v-model="firstItem.count" label="展示数量" :min="1" :max="10" />
      </div>
    </template>

    <template v-else>
      <div class="panel-card">
        <div class="section-title">布局设置</div>
        <div class="ctrl-row">
          <div class="ctrl-label">展示样式</div>
          <div class="ctrl-body">
            <div class="seg layout-seg">
              <div
                v-for="opt in layoutOptions"
                :key="opt.value"
                class="seg-item"
                :class="{ active: (res.options.layoutStyle || '1') === opt.value }"
                @click="res.options.layoutStyle = opt.value"
              >
                {{ opt.title }}
              </div>
            </div>
          </div>
        </div>
      </div>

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
        <slider-field v-model="res.options.paddingTop" label="上边距" :min="0" :max="100" />
        <slider-field v-model="res.options.paddingBottom" label="下边距" :min="0" :max="100" />
        <slider-field v-model="res.options.contentGap" label="内容间距" :min="0" :max="20" />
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
import { computed, onBeforeMount, ref } from "vue";
import GradientField from "../controls/gradient-field.vue";
import SliderField from "../controls/slider-field.vue";

const DEFAULTS = {
  layoutStyle: "1",
  bgColor: "#FFFFFF",
  bgColor1: "#FFFFFF",
  bgColor2: "#FFFFFF",
  paddingTop: 10,
  paddingBottom: 10,
  contentGap: 5,
  paddingX: 12,
  pageGap: 0,
  borderRadius: 0,
};

defineOptions({ name: "PanelCoupon", hideDecorateTitle: true });

const props = defineProps<{
  res: { name?: string; options?: Record<string, any>; [key: string]: any };
}>();

const defaults = DEFAULTS;
const activeTab = ref("content");
const tabs = [
        { key: "content", title: "内容" },
        { key: "style", title: "样式" },
      ];
const layoutOptions = [
        { value: "1", title: "样式一" },
        { value: "2", title: "样式二" },
        { value: "3", title: "样式三" },
        { value: "4", title: "样式四" },
      ];

const firstItem = computed(() => {
      return props.res.options.list[0];
    });


// 等价于原 created：补齐默认样式，并保证 list[0] 存在
onBeforeMount(() => {
  props.res.options = Object.assign({}, DEFAULTS, props.res.options);
  if (!Array.isArray(props.res.options.list) || !props.res.options.list[0]) {
    props.res.options.list = [{ ...DEFAULT_ITEM }];
  }
});
</script>

<style scoped lang="scss">
@import "@spring-breeze/shared/styles/decorate/field-common.scss";
@import "../controls/panel-common.scss";

.panel-coupon {
  background: #f5f7fa;
  margin: 0 -20px;
  padding: 0 12px 12px;
  min-height: 100%;
  box-sizing: border-box;
}
</style>
