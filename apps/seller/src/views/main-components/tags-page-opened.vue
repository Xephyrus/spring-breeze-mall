<template>
  <div
    ref="scrollCon"
    @DOMMouseScroll="handlescroll"
    @mousewheel="handlescroll"
    class="tags-outer-scroll-con"
  >
    <ul
      v-show="visible"
      :style="{ left: contextMenuLeft + 'px', top: contextMenuTop + 'px' }"
      class="contextmenu"
    >
      <li
        v-for="(item, key) of actionList"
        :key="key"
        @click="handleTagsOption(key)"
      >
        {{ item }}
      </li>
    </ul>
    <div
      ref="scrollBody"
      class="tags-inner-scroll-body"
      :style="{ left: tagBodyLeft + 'px' }"
    >
      <el-tag
        v-for="item in pageTagsList"
        :key="item.name"
        :closable="item.name !== 'home-index'"
        :type="tagType(item)"
        :effect="isActive(item) ? 'dark' : 'plain'"
        class="page-tag"
        size="large"
        @close="closePage($event, item.name)"
        @click="linkTo(item)"
        @contextmenu.prevent="contextMenu(item, $event)"
      >
        {{ itemTitle(item) }}
      </el-tag>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onBeforeUnmount } from "vue";
import { useRoute, useRouter, type RouteLocationRaw } from "vue-router";
import { useAppStore } from "@/stores/app";

/** 已打开标签页（store 里的结构：name / title / argu / query / children） */
interface TabItem {
  name?: string;
  title?: string | Record<string, string>;
  argu?: Record<string, string>;
  query?: Record<string, string>;
  children?: TabItem[];
  [key: string]: unknown;
}

defineOptions({ name: "tagsPageOpened" });

const props = withDefaults(
  defineProps<{
    pageTagsList?: TabItem[];
    beforePush?: (item: TabItem) => boolean;
  }>(),
  {
    pageTagsList: () => [],
    beforePush: () => true,
  },
);

const route = useRoute();

const router = useRouter();

const appStore = useAppStore();

const currentPageName = ref(String(route.name ?? ""));

const tagBodyLeft = ref(0);

const visible = ref(false);

const contextMenuLeft = ref(0);

const contextMenuTop = ref(0);

const actionList = {
  others: "关闭其他",
  clearAll: "关闭所有",
};

const scrollCon = ref<HTMLElement | null>(null);

const scrollBody = ref<HTMLElement | null>(null);

const isActive = (item: TabItem): boolean =>
  item.children?.length
    ? item.children[0].name === currentPageName.value
    : item.name === currentPageName.value;

const tagType = (item: TabItem): "primary" | "info" => (isActive(item) ? "primary" : "info");

const itemTitle = (item: TabItem): string => {
  const title = item.title;
  if (typeof title === "string") return title;
  if (title && typeof title === "object") {
    // i18n 标题对象：优先取 zh-CN，其次取第一个值
    return title["zh-CN"] ?? Object.values(title)[0] ?? "";
  }
  return "";
};

const closePage = (event: MouseEvent | null, name?: string): void => {
  let storeOpenedList = appStore.storeOpenedList;
  let lastPageObj = storeOpenedList[0];
  if (currentPageName.value === name) {
    const len = storeOpenedList.length;
    for (let i = 1; i < len; i++) {
      if (storeOpenedList[i].name === name) {
        lastPageObj =
          i < len - 1 ? storeOpenedList[i + 1] : storeOpenedList[i - 1];
        break;
      }
    }
  } else if (event && event.target) {
    const target = event.target as HTMLElement;
    const tagWidth = (target.parentNode as HTMLElement | null)?.offsetWidth || 0;
    tagBodyLeft.value = Math.min(tagBodyLeft.value + tagWidth, 0);
  }
  appStore.removeTag(name ?? "");
  storeOpenedList = appStore.storeOpenedList;
  (localStorage as unknown as Record<string, string>).storeOpenedList = JSON.stringify(
    storeOpenedList,
  );
  if (currentPageName.value === name && lastPageObj) {
    linkTo(lastPageObj as TabItem);
  }
};

const linkTo = (item: TabItem): void => {
  if (route.name === item.name) return;
  const routerObj: RouteLocationRaw = { name: item.name };
  if (item.argu) routerObj.params = item.argu;
  if (item.query) routerObj.query = item.query;
  if (props.beforePush(item)) {
    void router.push(routerObj);
  }
};

type WheelLikeEvent = Event & { wheelDelta?: number; detail?: number };

const handlescroll = (e: WheelLikeEvent): void => {
  const type = e.type;
  let delta = 0;
  if (type === "DOMMouseScroll" || type === "mousewheel") {
    delta = e.wheelDelta ? e.wheelDelta : -(e.detail || 0) * 40;
  }
  const con = scrollCon.value;
  const body = scrollBody.value;
  let left = 0;
  if (delta > 0) {
    left = Math.min(0, tagBodyLeft.value + delta);
  } else if (con && body && con.offsetWidth - 100 < body.offsetWidth) {
    if (tagBodyLeft.value < -(body.offsetWidth - con.offsetWidth + 100)) {
      left = tagBodyLeft.value;
    } else {
      left = Math.max(tagBodyLeft.value + delta, con.offsetWidth - body.offsetWidth - 100);
    }
  } else {
    tagBodyLeft.value = 0;
  }
  tagBodyLeft.value = left;
};

const handleTagsOption = (type: string): void => {
  if (type === "clearAll") {
    appStore.clearAllTags();
    router.push({ name: "home-index" });
  } else {
    appStore.clearOtherTags(String(route.name ?? ""));
  }
  tagBodyLeft.value = 0;
};

const contextMenu = (_item: TabItem, e: MouseEvent): void => {
  visible.value = true;
  const offsetLeft = scrollCon.value?.getBoundingClientRect().left ?? 0;
  contextMenuLeft.value = e.clientX - offsetLeft + 10;
  contextMenuTop.value = e.clientY - 64;
};

const closeMenu = () => {
  visible.value = false;
};

watch(
  () => route.name,
  (name) => {
    currentPageName.value = String(name ?? "");
  }
);

watch(visible, (value) => {
  if (value) {
    document.body.addEventListener("click", closeMenu);
  } else {
    document.body.removeEventListener("click", closeMenu);
  }
});

onBeforeUnmount(() => {
  document.body.removeEventListener("click", closeMenu);
});
</script>

<style lang="scss">
@import "@/styles/layout.scss";
.contextmenu {
  position: absolute;
  margin: 0;
  padding: 5px 0;
  background: #fff;
  z-index: 11000;
  list-style-type: none;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.12), 0 0 6px rgba(0, 0, 0, 0.04);
  li {
    margin: 0;
    padding: 5px 15px;
    cursor: pointer;
    &:hover {
      background: rgba($color: $theme_color, $alpha: 0.1);
    }
  }
}
.page-tag {
  margin-right: 8px;
  cursor: pointer;
  height: 28px;
  padding: 0 12px;
  border-radius: 4px;
  font-size: 13px;
  transition: all 0.2s ease;

  &.el-tag--info.el-tag--plain {
    color: #606266;
    border-color: #dcdfe6;
    background-color: #fff;
  }

  &.el-tag--info.el-tag--plain .el-tag__close {
    color: #909399;

    &:hover {
      color: #606266;
      background-color: transparent;
    }
  }

  & + .page-tag {
    margin-left: 0;
  }

  &:hover {
    opacity: 0.85;
  }

  .el-tag__close {
    margin-left: 6px;
  }
}
</style>
