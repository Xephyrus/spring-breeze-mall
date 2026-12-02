<template>
  <div class="wrapper">
    <el-tabs v-model="activeTab" class="tabs">
      <el-tab-pane
        :label="item.title"
        :name="item.title"
        v-for="(item, i) in wap"
        :key="i"
      >
        <component
          ref="liliComponentRef"
          :is="templateWay[item.name]"
          @selected="
            (val: LinkItem) => {
              changed = val;
            }
          "
        />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup lang="ts">
import { nextTick, onMounted, ref, watch } from "vue";
import wapList from "@/constants/link-categories";
import templateWay from "./template/index";

const emit = defineEmits(["selectedLink"]);

/** 「选择链接」回填的链接项（字段由各 tab 组件决定） */
interface LinkItem {
  ___type?: string;
  name?: string;
  goodsName?: string;
  memberName?: string;
  title?: string;
  url?: string;
  selected?: boolean;
  [key: string]: unknown;
}

const changed = ref<LinkItem | null>(null);
// wap 为共享的模块级数组，保持原 data 引用同一数组的行为
const wap = ref(wapList);

const activeTab = ref<string | number>(wapList[0]?.title || "");
// v-for 内模板 ref 收集为数组
const liliComponentRef = ref([]);

watch(
  changed,
  (val) => {
    emit("selectedLink", val);
  },
  { deep: true },
);

onMounted(() => {
  nextTick(() => {
    const comp = (liliComponentRef.value as Array<{ type?: string }> | null)?.[0];
    if (comp) {
      comp.type = "single";
    }
  });
  wap.value.forEach((item) => {
    if (item) {
      (item as LinkItem).selected = false;
    }
  });
});
</script>
<style scoped lang="scss">
@import "./shared.scss";
.wap-content-list {
  display: flex;
  flex-wrap: wrap;
}
.wap-flex {
  margin: 2px;
}
.tabs {
  width: 100%;
}
:deep(.el-tabs__content) {
  height: 500px;
  overflow: auto;
}
</style>
