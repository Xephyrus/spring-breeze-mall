<template>
  <div class="wrapper">
    <!-- 拖拽栏 ，展示栏  -->
    <div class="model-view">
      <div class="model-view-menu">
        <div
          v-for="grp in modelGroups"
          :key="grp.key"
          class="model-group"
        >
          <div class="model-group-title">{{ grp.title }}</div>
          <draggable
            class="model-view-menu-item"
            :list="grp.list"
            :item-key="getModelKey"
            :clone="cloneModel"
            :move="handleMove"
            :group="{ name: 'model', pull: 'clone', put: false }"
            :sort="false"
            ghost-class="ghost"
            :animation="150"
          >
            <template #item="{ element: model }">
              <li class="model-item">
                <el-icon
                  v-if="model.icon && iconMap[model.icon as keyof typeof iconMap]"
                  :size="22"
                >
                  <component :is="iconMap[model.icon as keyof typeof iconMap]" />
                </el-icon>
                <span>{{ model.name }}</span>
              </li>
            </template>
          </draggable>
        </div>
      </div>

      <div class="model-view-content">
        <div class="page-setting-entry" @click="showPageSetting">页面设置</div>
        <div class="content" :style="canvasStyle">
          <div class="wap-title" :style="titleBarStyle">{{ contentData.title || "店铺首页" }}</div>
          <draggable
            class="draggable"
            group="model"
            ghost-class="ghost"
            @add="handleContentlAdd"
            @end="handleContentlEnd"
            v-model="contentData.list"
            :item-key="getContentItemKey"
          >
            <template #item="{ element, index }">
              <div class="list">
                <div class="floor-name">{{ element.name || element.type }}</div>
                <div
                  v-if="templates[element.type]"
                  class="component"
                  :class="{ active: selected == index }"
                  @click="handleComponent(element, index)"
                >
                  <component :is="templates[element.type]" :res="element.options"></component>
                </div>
                <div
                  v-else
                  class="component unknown-component"
                  @click="handleUnknownComponent(element, index)"
                >
                  未知组件「{{ element.type }}」已下线，点击删除
                </div>
                <div v-if="element.hidden" class="floor-hidden-mask">已隐藏</div>
                <div v-if="selected == index" class="floor-tools">
                  <el-icon
                    :class="{ disabled: index === 0 }"
                    @click="moveComponent(index, -1)"
                    ><Top
                  /></el-icon>
                  <el-icon
                    :class="{ disabled: index === contentData.list.length - 1 }"
                    @click="moveComponent(index, 1)"
                    ><Bottom
                  /></el-icon>
                  <el-icon @click="copyComponent(index)"><CopyDocument /></el-icon>
                  <el-icon @click="closeComponent(index)"><Delete /></el-icon>
                  <el-icon @click="toggleHide(index)"
                    ><View v-if="!element.hidden" /><Hide v-else
                  /></el-icon>
                </div>
              </div>
            </template>
          </draggable>
        </div>
      </div>

      <!-- 右侧栏 -->
      <div class="model-config">
        <decorate
          @handleDrawer="handleDrawer"
          v-if="decorateData"
          :res="decorateData as never"
        ></decorate>
        <PanelPageSetting v-else :res="contentData" />
      </div>
    </div>
  </div>
</template>
<script setup lang="ts">
import { Modal } from "@/utils/message";
import { ref, watch, nextTick, onMounted, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  Picture,
  PictureFilled,
  Document,
  Grid,
  Search,
  Goods,
  Bell,
  VideoCamera,
  Ticket,
  Collection,
  Crop,
  Minus,
  EditPen,
  Top,
  Bottom,
  CopyDocument,
  Delete,
  View,
  Hide,
} from "@element-plus/icons-vue";
import templates from "./template/index";
import Draggable from "@/types/draggable";
import { asPage } from "@/types/vo/common";
import { modelData } from "@/constants/decorate-wap";
import decorate from "./decorate.vue";
import PanelPageSetting from "./config-panel/panel-page-setting.vue";
import * as API_Other from "@/api/other";
import { getStore } from "@spring-breeze/shared";
import { useAppStore } from "@/stores/app";

const route = useRoute();

const router = useRouter();

/** 路由 query 统一成字符串 */
function queryValue(raw: unknown): string {
  return Array.isArray(raw) ? String(raw[0] ?? "") : String(raw ?? "");
}

const appStore = useAppStore();

// script setup 下 :is 无法按字符串解析局部导入，用映射表渲染组件图标
const iconMap = {
  Picture,
  PictureFilled,
  Document,
  Grid,
  Search,
  Goods,
  Bell,
  VideoCamera,
  Ticket,
  Collection,
  Crop,
  Minus,
  EditPen,
};

/** 画布楼层项 */
interface DecorateItem {
  key?: string | number;
  model?: string;
  type?: string;
  name?: string;
  [key: string]: unknown;
}

/** 页面内容数据 */
interface PageContentData {
  name: string;
  title: string;
  bgType: string;
  bgColor: string;
  bgImage: string;
  bgFill: string;
  topColor: string;
  titleColor: string;
  list: DecorateItem[];
  [key: string]: unknown;
}

const selected = ref(0); // 已选下标
// 页面设置默认值（老数据没有这些字段，加载时合并）
const PAGE_SETTING_DEFAULTS: Omit<PageContentData, "list"> = {
  name: "",
  title: "",
  bgType: "color", // color | image
  bgColor: "#F5F5F5",
  bgImage: "",
  bgFill: "stretch", // stretch 拉伸 | contain 缩放 | cover 填充
  topColor: "#ffffff",
  titleColor: "black", // black | white
};

function mergePageData(data?: Record<string, unknown> | null): PageContentData {
  const source = (data && typeof data === "object" ? data : {}) as Record<string, unknown>;
  return {
    ...PAGE_SETTING_DEFAULTS,
    ...source,
    list: Array.isArray(source.list) ? (source.list as DecorateItem[]) : [],
  } as PageContentData;
}

const contentData = ref<PageContentData>(mergePageData());

const decorateData = ref<DecorateItem>({}); // 装修数据

watch(
  contentData,
  (val) => {
    appStore.styleStore = val as never;
  },
  { deep: true, immediate: true }
);

// 画布背景：背景色或背景图（拉伸/缩放/填充）
const canvasStyle = computed(() => {
  const d = contentData.value;
  if (d.bgType === "image" && d.bgImage) {
    const size =
      ({ stretch: "100% 100%", contain: "contain", cover: "cover" } as Record<string, string>)[
        d.bgFill
      ] ||
      "100% 100%";
    return {
      backgroundImage: `url(${d.bgImage})`,
      backgroundSize: size,
      backgroundRepeat: "no-repeat",
      backgroundColor: d.bgColor || "#F5F5F5",
    };
  }
  return { backgroundColor: d.bgColor || "#F5F5F5" };
});
// 画布顶部标题栏：背景用顶部颜色，文字色随标题颜色
const titleBarStyle = computed(() => {
  const d = contentData.value;
  return {
    background: d.topColor || "#ffffff",
    color: d.titleColor === "black" ? "#000" : "#fff",
  };
});
// 清空楼层选中，右侧回到页面设置面板
function showPageSetting() {
  selected.value = -1;
  decorateData.value = {};
}

// 组件面板三类分组（drawer 标记的是图片魔方的可选风格，不进左侧组件列表）
const modelGroups = computed(() => {
  const groups = [
    { key: "base", title: "基础组件" },
    { key: "marketing", title: "商品营销" },
    { key: "tools", title: "工具组件" },
  ];
  return groups.map((g) => ({
    ...g,
    list: modelData.filter((m) => m.group === g.key && !m.drawer),
  }));
});

onMounted(() => {
  init();
});

function getModelKey(model: Record<string, unknown>): string {
  return String(model.type ?? model.name ?? "");
}

function getContentItemKey(element: DecorateItem): string {
  return String(element.key ?? element.model ?? element.type ?? "");
}

function cloneModel(model: Record<string, unknown>): DecorateItem {
  const key = Date.now() + "_" + Math.ceil(Math.random() * 99999);
  // 图片魔方拖入画布时默认使用「左一右二」风格
  const source =
    model.type === "tpl_ad_list"
      ? modelData.find((m) => m.type === "leftOneRightTwo") || model
      : model;
  const cloned = JSON.parse(JSON.stringify(source));
  return {
    ...cloned,
    key,
    model: cloned.type + "_" + key,
  };
}
// 初始化数据
function init(): void {
  // 先读缓存，如果缓存有值则询问是否使用缓存
  const cache = getStore("sellerMobilePageCache") || getStore("managerMobilePageCache");
  if (cache) {
    Modal.confirm({
      title: "提示",
      content: "获取到本地有缓存数据，是否使用缓存数据？",
      okText: "使用",
      cancelText: "取消",
      onOk: () => {
        const data = JSON.parse(cache);
        contentData.value = mergePageData(data);
      },
    });
  }

  if (!route.query.id) {
    if (route.query.mode !== "add" && (!route.query.pagetype || route.query.pagetype === "INDEX" || route.query.pagetype === "STORE")) {
      API_Other.getHomeList({
        pageNumber: 1,
        pageSize: 10,
        pageClientType: "H5",
      }).then((res) => {
        const records = (res && res.result && asPage(res.result).records) || [];
        const active =
          (records as Array<Record<string, unknown>>).find(
            (r) => r.pageShow === "OPEN" || r.pageShow === true,
          ) ?? (records as Array<Record<string, unknown>>)[0];
        if (!active || !active.id) return;
        router.replace({
          path: route.path,
          query: {
            ...route.query,
            id: String(active.id ?? ""),
            name: String(active.name ?? ""),
            type: active.pageShow === "OPEN" || active.pageShow === true ? "1" : "0",
          },
        });
        API_Other.getHomeData(String(active.id)).then((detail) => {
          const detailData = (detail.result ?? {}) as unknown as { pageData?: string };
          const parsed = JSON.parse(String(detailData.pageData ?? "{}"));
          contentData.value = mergePageData(parsed);
          if (!contentData.value.name) {
            contentData.value.name = String(active.name ?? "");
          }
          const first = contentData.value.list[0];
          if (first && first.type && (templates as Record<string, unknown>)[first.type]) {
            handleComponent(first, 0);
          }
        });
      });
      return;
    }
    // 新建页面：模板名称取路由参数
    if (!contentData.value.name) {
      contentData.value.name = queryValue(route.query.name) || "店铺首页模板";
    }
    return;
  }

  API_Other.getHomeData(queryValue(route.query.id)).then((res) => {
    const data = (res.result ?? {}) as unknown as { pageData?: string; name?: string };
    const parsed = JSON.parse(String(data.pageData ?? "{}"));
    contentData.value = mergePageData(parsed);
    if (!contentData.value.name) {
      contentData.value.name = queryValue(route.query.name) || String(data.name ?? "");
    }
    const first = contentData.value.list[0];
    if (first && first.type && (templates as Record<string, unknown>)[first.type]) {
      handleComponent(first, 0);
    }
  });
}

// 中间组件拖动，右侧数据绑定不变
function handleContentlEnd(evt: { newIndex: number }): void {
  const { newIndex } = evt;
  handleComponent(contentData.value.list[newIndex], newIndex);
}

// 关闭楼层装修
function closeComponent(index: number): void {
  nextTick(() => {
    decorateData.value = {};

    // 如果当前楼层不为一
    if (contentData.value.list.length > 1) {
      if (index - 1 === -1) {
        handleComponent(contentData.value.list[index], index);
      } else {
        handleComponent(contentData.value.list[index - 1], index - 1);
      }
      contentData.value.list.splice(index, 1);
    } else {
      contentData.value.list.splice(index, 1);
      selected.value = -1;
    }
  });
}

// 点击楼层装修
function handleComponent(val: DecorateItem, index: number): void {
  selected.value = index;
  decorateData.value = val;
}
// 已下线的未知组件：点击占位条直接删除
function handleUnknownComponent(element: DecorateItem, index: number): void {
  console.warn(`[page-decoration] 未知组件类型: ${element.type}`);
  closeComponent(index);
}
// 上移/下移楼层
function moveComponent(index: number, dir: number): void {
  const target = index + dir;
  if (target < 0 || target >= contentData.value.list.length) return;
  const list = contentData.value.list;
  [list[index], list[target]] = [list[target], list[index]];
  selected.value = target;
  handleComponent(contentData.value.list[target], target);
}
// 复制楼层
function copyComponent(index: number): void {
  const cloned = JSON.parse(JSON.stringify(contentData.value.list[index]));
  const key = Date.now() + "_" + Math.ceil(Math.random() * 99999);
  cloned.key = key;
  cloned.model = cloned.type + "_" + key;
  contentData.value.list.splice(index + 1, 0, cloned);
  handleComponent(contentData.value.list[index + 1], index + 1);
}
// 隐藏/显示楼层（渲染端跳过 hidden 楼层）
function toggleHide(index: number): void {
  const item = contentData.value.list[index];
  item.hidden = !item.hidden;
}
// 右侧栏回调（广告魔方风格切换等）
function handleDrawer(val: DecorateItem & { options?: Record<string, unknown>; type?: string }): void {
  let newIndex = selected.value;
  decorateData.value = {};
  contentData.value.list[newIndex] = {
    ...val,
    options: {
      ...val.options,
    },
    model: val.type,
  };
  contentData.value.list = JSON.parse(
    JSON.stringify(contentData.value.list)
  );
  decorateData.value = contentData.value.list[newIndex];
}

// 封装拖拽参数
function packageModel(
  val: DecorateItem & { options?: Record<string, unknown>; type?: string },
  newIndex: number,
): void {
  contentData.value.list[newIndex] = {};
  val = JSON.parse(JSON.stringify(val));
  const key = val.key || Date.now() + "_" + Math.ceil(Math.random() * 99999);
  contentData.value.list[newIndex] = {
    ...val,
    options: {
      ...val.options,
    },
    key,
    model: val.model || val.type + "_" + key,
  };
}
// 拖动
function handleContentlAdd(evt: { newIndex: number }): void {
  const { newIndex } = evt;
  packageModel(contentData.value.list[newIndex], newIndex);
  handleComponent(contentData.value.list[newIndex], newIndex);
}

function handleMove() {
  return true;
}
</script>
<style scoped lang="scss">
@import "./shared.scss";

// 页面设置：画布容器支持悬浮入口、画布背景可透出到拖拽区
.model-view-content {
  position: relative;
}
.page-setting-entry {
  position: absolute;
  top: 12px;
  right: 16px;
  z-index: 200;
  padding: 6px 14px;
  font-size: 13px;
  color: #409eff;
  background: #ffffff;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.2s;
  &:hover {
    border-color: #409eff;
    color: #409eff;
    box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
  }
}
.content > .draggable {
  background: transparent;
}
.wap-title {
  border-bottom: none;
}
</style>
