<template>
  <div class="item-class-show" ref="rootEl">
    <div class="head-bar">
      <!-- 有商品分类展示商品分类 -->
      <template v-if="$route.query.categoryId">
        <div @click="cateClick(tabBar, 1)">{{ tabBar.name }}</div>
        <template v-if="tabBar.first && tabBar.first.name">
          <el-icon><ArrowRight /></el-icon>
          <div class="bar">
            {{ tabBar.first.name }}
            <el-icon><ArrowDown /></el-icon>
            <ul>
              <li v-for="item in tabBar.children" :key="item.id" @click="cateClick(item, 2)">
                {{ item.name }}
              </li>
            </ul>
          </div>
        </template>
        <template v-if="tabBar.second && tabBar.second.name">
          <el-icon><ArrowRight /></el-icon>
          <div class="bar">
            {{ tabBar.second.name }}
            <el-icon><ArrowDown /></el-icon>
            <ul>
              <li v-for="item in tabBar.first?.children" :key="item.id" @click="cateClick(item, 3)">
                {{ item.name }}
              </li>
            </ul>
          </div>
        </template>
      </template>
      <!-- 无商品分类，展示搜索结果 -->
      <template v-else>
        <div class="result-label">全部结果</div>
        <el-icon><ArrowRight /></el-icon>
        <div class="result-keyword">“{{ params.keyword }}”</div>
      </template>
      <!-- 所选分类 -->
      <a
        class="selected-item"
        @click="cancelSelected(item, index)"
        v-for="(item, index) in selectedItem"
        :key="index"
        :title="item.name"
      >
        <span>{{ item.type }}：</span>
        <span>{{ item.name }}</span>
        <el-icon><Close /></el-icon>
      </a>
    </div>

    <!-- 筛选主体 -->
    <div class="content">
      <!-- 品牌， 有图片，独立出来 -->
      <div class="brand" v-show="tagsContent[0].show && tagsContent[0].values.length">
        <div>{{ tagsContent[0].key }}：</div>
        <div>
          <ul :class="{ 'show-more': tagsContent[0].more }">
            <li :class="{ 'is-active': !isGroupSelected(0) }" @click="selectAll(0)">
              <span>全部</span>
            </li>
            <li
              @click="selectBrand(item.name, 0)"
              v-for="(item, index) in tagsContent[0].values"
              :key="index"
            >
              <span>{{ item.name }}</span>
            </li>
          </ul>

          <div class="btn" v-show="rowOverflow[0]">
            <span @click="moreBrand(0)">
              {{ tagsContent[0].more ? "收起" : "更多" }}
              <el-icon>
                <ArrowUp v-if="tagsContent[0].more" />
                <ArrowDown v-else />
              </el-icon>
            </span>
          </div>
        </div>
      </div>

      <!-- 其他筛选项 -->
      <template v-for="(tag, tagIndex) in tagsContent">
        <div
          class="other"
          v-if="tag.show && tagIndex !== 0"
          v-show="tagIndex < showTagCount"
          :key="tagIndex"
        >
          <div>{{ tag.key }}：</div>
          <div>
            <ul :class="{ 'show-more': tag.more }" :data-index="tagIndex" class="list">
              <li
                class="item"
                :class="{ 'is-active': !isGroupSelected(tagIndex) }"
                @click="selectAll(tagIndex)"
              >
                全部
              </li>
              <li
                @click="selectBrand(item, tagIndex)"
                class="item"
                v-for="(item, index) in tag.values"
                :key="index"
              >
                {{ item }}
              </li>
            </ul>

            <div class="btn" v-show="rowOverflow[tagIndex]">
              <span @click="moreBrand(tagIndex)">
                {{ tag.more ? "收起" : "更多" }}
                <el-icon>
                  <ArrowUp v-if="tag.more" />
                  <ArrowDown v-else />
                </el-icon>
              </span>
            </div>
          </div>
        </div>
      </template>
      <div @click="moreOptions" v-if="tagsContent.length > 4" class="more-options">
        {{ showTagCount === 5 ? "更多筛选项" : "收起筛选项" }}
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { asDict, asArray, asString } from "@/types/vo/common";
import type { CategoryNode, Id, PageQuery } from "@/types/vo/common";
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ArrowDown, ArrowRight, ArrowUp, Close } from "@element-plus/icons-vue";
import * as APIGoods from "@/api/goods";
import { useAppStore } from "@/stores/app";

defineOptions({ name: "GoodsClassNav" });

const emit = defineEmits(["getParams"]);

const route = useRoute();

const router = useRouter();

const appStore = useAppStore();

const tabBar = ref<CategoryNode & { first?: CategoryNode | null; second?: CategoryNode | null }>({
  name: "",
  children: [],
  first: null,
  second: null,
});

const showTagCount = ref(5); // 展示的搜索项数量

/**
 * 筛选项取值：品牌维度下发 { name, value }，其他维度下发纯字符串，
 * 展示时统一经 filterValueLabel 收敛成文案。
 */
interface FilterValue {
  name?: string;
  value?: Id;
}

/** 一组筛选项（品牌 / 规格 / 价格等） */
interface FilterTag {
  key: string;
  more: boolean;
  show: boolean;
  values: FilterValue[];
}

/** 顶部已选条件 */
interface SelectedItem {
  type: string;
  name: string;
}

const tagsContent = ref<FilterTag[]>([
  // 标签
  {
    key: "品牌",
    more: false,
    show: true,
    values: [],
  },
]);

const selectedItem = ref<SelectedItem[]>([]); // 已选分类集合 顶部展示
const brandIds = ref<Id[]>([]); // 品牌id合集
const params = reactive<PageQuery>({}); // 请求参数
const rowOverflow = ref<Record<string, boolean>>({}); // 一行排不下时才显示更多
const rootEl = ref<HTMLElement | null>(null); // 根元素，用于测量行溢出

const cateList = computed(() => (appStore.category || []) as CategoryNode[]); // 商品分类

// 监听已选条件，来调用列表接口
watch(
  selectedItem,
  (val) => {
    const classification: string[] = [];
    params.brandId = "";
    params.prop = "";
    val.forEach((item) => {
      if (item.type === "品牌") {
        params.brandId = brandIds.value.join("@");
      } else {
        const nameArr = item.name.split("、");
        nameArr.forEach((name) => {
          classification.push(item.type + "_" + name);
        });
      }
    });
    params.prop = classification.join("@");
    getFilterList(params);
    emit("getParams", params);
  },
  { deep: true },
);

// 监听路由
watch(
  () => route.query,
  () => {
    if (route.query.categoryId) {
      let cateId = String(route.query.categoryId).split(",");
      Object.assign(params, route.query);
      params.categoryId = cateId[cateId.length - 1];
    } else {
      Object.assign(params, route.query);
    }
    getFilterList(params);
    getNav();
  },
  { deep: true },
);

function getNav() {
  // 获取商品分类，分类下展示
  if (!route.query.categoryId) return;
  if (!cateList.value.length) {
    // 商品分类存储在localstorage，接口未调用成功前再次刷新数据
    setTimeout(() => {
      getNav();
    }, 500);
    return;
  }
  const arr = String(route.query.categoryId).split(",");
  const source = cateList.value.find((e) => e.id === arr[0]);
  if (!source) return;
  const newTabBar = {
    id: source.id,
    name: source.name,
    parentId: source.parentId,
    children: source.children || [],
    first: null as CategoryNode | null,
    second: null as CategoryNode | null,
  };
  if (arr.length > 1) {
    newTabBar.first = newTabBar.children.find((e) => e.id === arr[1]) || null;
  }
  if (arr.length > 2 && newTabBar.first && newTabBar.first.children) {
    newTabBar.second = newTabBar.first.children.find((e) => e.id === arr[2]) || null;
  }
  tabBar.value = newTabBar;
}

function cateClick(item: CategoryNode, index: number) {
  // 点选分类
  switch (index) {
    case 1:
      router.push({
        path: "/goods-list",
        query: { categoryId: item.id },
      });
      break;
    case 2:
      router.push({
        path: "/goods-list",
        query: { categoryId: [item.parentId, item.id].toString() },
      });
      break;
    case 3:
      router.push({
        path: "/goods-list",
        query: { categoryId: [tabBar.value.id, item.parentId, item.id].toString() },
      });
      break;
  }
}

function isGroupSelected(index: number) {
  const group = tagsContent.value[index];
  if (!group) return false;
  return selectedItem.value.some((selected) => selected.type === group.key);
}

function selectAll(index: number) {
  const group = tagsContent.value[index];
  if (!group) return;
  const selectedIndex = selectedItem.value.findIndex((selected) => selected.type === group.key);
  if (selectedIndex === -1) return;
  cancelSelected(selectedItem.value[selectedIndex], selectedIndex);
}

/** 筛选项取值可能是字符串，也可能是 { name, value }，统一取展示文案 */
function filterValueLabel(item: unknown): string {
  if (typeof item === "string" || typeof item === "number") return String(item);
  return asString(asDict(item).name);
}

function selectBrand(item: unknown, index: number) {
  const type = asString(tagsContent.value[index]?.key);
  if (selectedItem.value.some((selected) => selected.type === type)) {
    return;
  }
  const name = filterValueLabel(item);
  selectedItem.value.push({
    type,
    name,
  });
  tagsContent.value[index].show = false;
  if (index === 0) {
    appendBrandIdsByNames([name]);
  }
}

function cancelSelected(item: SelectedItem, index: number) {
  // 顶部栏 取消已选中的项
  selectedItem.value.splice(index, 1);

  tagsContent.value.forEach((tag) => {
    if (tag.key === item.type) {
      tag.show = true;
      tag.more = false;
    }
  });
  if (item.type === "品牌") {
    brandIds.value = [];
  }
}

function moreBrand(index: number) {
  // 更多按钮
  const flag = !tagsContent.value[index].more;
  tagsContent.value[index]["more"] = flag;
  nextTick(() => measureRows());
}

function measureRows() {
  if (!rootEl.value) return;
  const next: Record<string, boolean> = {};
  const brand = rootEl.value.querySelector(".brand ul") as HTMLElement | null;
  if (brand && brand.offsetParent) {
    next[0] =
      !!(tagsContent.value[0] && tagsContent.value[0].more) ||
      brand.scrollHeight > brand.clientHeight + 1;
  }
  rootEl.value.querySelectorAll(".other .list").forEach((node) => {
    const list = node as HTMLElement;
    if (!list.offsetParent) return;
    const index = Number(list.dataset.index);
    const tag = tagsContent.value[index];
    next[index] = !!(tag && tag.more) || list.scrollHeight > list.clientHeight + 1;
  });
  const prev = rowOverflow.value;
  const keys = new Set([...Object.keys(prev), ...Object.keys(next)]);
  const changed = [...keys].some((key) => !!prev[key] !== !!next[key]);
  if (changed) rowOverflow.value = next;
}

function appendBrandIdsByNames(names: string[]) {
  const selectedNames = names || [];
  const brands = tagsContent.value[0]?.values ?? [];
  brands.forEach((val) => {
    const name = asString(val.name);
    const id = val.value;
    if (selectedNames.includes(name) && id != null && !brandIds.value.includes(id)) {
      brandIds.value.push(id);
    }
  });
}

function getFilterList(params: PageQuery) {
  // 筛选、分类  列表
  APIGoods.filterList(params).then((res) => {
    if (res.success) {
      const data = asDict(res.result);
      const hiddenKeys = new Set(selectedItem.value.map((item) => item.type));
      const brandTag: FilterTag = {
        key: "品牌",
        more: false,
        show: !hiddenKeys.has("品牌"),
        values: asArray<FilterValue>(data.brands),
      };
      // paramOptions 为其他筛选维度，字段结构与 FilterTag 一致（接口边界收窄）
      tagsContent.value = [brandTag].concat(asArray<FilterTag>(data.paramOptions));
      tagsContent.value.forEach((item) => {
        item.show = !hiddenKeys.has(item.key);
        item.more = false;
      });
      nextTick(() => measureRows());
    }
  });
}

// 展示更多搜索项
function moreOptions() {
  showTagCount.value = showTagCount.value === 5 ? 100 : 5;
  nextTick(() => measureRows());
}

onMounted(() => {
  // 有分类id就根据id搜索
  if (route.query.categoryId) {
    let cateId = String(route.query.categoryId).split(",");
    Object.assign(params, route.query);
    params.categoryId = cateId[cateId.length - 1];
  } else {
    Object.assign(params, route.query);
  }
  getFilterList(params);
  getNav();
  window.addEventListener("resize", measureRows);
});

onBeforeUnmount(() => {
  window.removeEventListener("resize", measureRows);
});
</script>

<style scoped lang="scss">
/** 头部展示筛选项 */
.head-bar {
  width: 100%;
  background: #fff;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  min-height: 48px;
  align-items: center;
  padding: 8px 16px;
  border: 1px solid #eee;
  border-bottom: none;
  border-radius: 4px 4px 0 0;
  color: #666;
  font-size: 14px;
  box-sizing: border-box;

  > div:first-child {
    padding: 0;
    font-size: 14px;
    font-weight: 400;
    color: #666;
    &:hover {
      color: $theme_color;
      cursor: pointer;
    }
  }

  .result-label {
    color: #666;
  }

  .result-keyword {
    margin-left: 4px;
    color: #171a26;
    font-size: 15px;
    font-weight: 600;
  }

  > .el-icon {
    color: #ccc;
    font-size: 12px;
  }

  .bar {
    position: relative;
    display: inline-flex;
    align-items: center;
    gap: 4px;
    height: 28px;
    margin: 0 4px;
    padding: 0 10px;
    border: 1px solid #e5e5e5;
    border-radius: 4px;
    background: #fff;
    color: #171a26;
    font-size: 14px;
    line-height: 26px;

    &:hover {
      border-color: $theme_color;
      color: $theme_color;
      cursor: pointer;

      ul {
        display: flex;
      }

      > .el-icon {
        transform: rotate(180deg);
      }
    }

    ul {
      display: none;
      position: absolute;
      top: calc(100% + 6px);
      left: 0;
      z-index: 5;
      width: 280px;
      margin: 0;
      padding: 8px;
      flex-wrap: wrap;
      list-style: none;
      background: #fff;
      border: 1px solid #eee;
      border-radius: 4px;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);

      li {
        width: 33.33%;
        padding: 6px 8px;
        box-sizing: border-box;
        color: #171a26;
        font-size: 14px;
        line-height: 20px;
        text-align: left;

        &:hover {
          color: $theme_color;
          cursor: pointer;
        }
      }
    }
  }
  //所选分类
  .selected-item {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    max-width: 240px;
    height: 28px;
    margin: 0;
    padding: 0 8px;
    border: 1px solid #ffd0cb;
    border-radius: 4px;
    background: #fff5f4;
    color: #666;
    font-size: 13px;
    line-height: 26px;
    text-decoration: none;
    box-sizing: border-box;
    cursor: pointer;

    span:first-child {
      flex-shrink: 0;
      color: #666;
    }

    span:nth-child(2) {
      min-width: 0;
      overflow: hidden;
      color: $theme_color;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .el-icon {
      position: static;
      flex-shrink: 0;
      width: 14px;
      height: 14px;
      color: #999;
      font-size: 12px;
      line-height: 1;
      background: transparent;
    }

    &:hover {
      border-color: $theme_color;
      background: #fff5f4;

      .el-icon {
        color: $theme_color;
        background: transparent;
      }
    }
  }
}
/** 筛选主体 */
.content {
  background: #fff;
  border: 1px solid #eee;
  border-top: none;
  margin: 0 0 12px;
  border-radius: 0 0 4px 4px;
}
/** 品牌 start */
.brand {
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  min-height: 44px;
  font-size: 14px;
  > div:first-child {
    width: 88px;
    background: transparent;
    padding-left: 16px;
    line-height: 44px;
    color: #666;
    font-weight: 400;
    flex-shrink: 0;
  }
  > div:last-child {
    flex: 1;
    min-width: 0;
    width: auto;
    padding: 0 16px;
    position: relative;
    ul {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      width: calc(100% - 72px);
      height: 44px;
      margin: 0;
      padding: 0;
      overflow: hidden;
      list-style: none;
      li {
        flex: 0 0 auto;
        width: auto;
        max-width: none;
        height: 44px;
        margin: 0 40px 0 0;
        line-height: 44px;
        overflow: visible;
        padding: 0;
        cursor: pointer;

        &:hover span {
          color: $theme_color;
        }

        &.is-active span {
          color: $theme_color;
          font-weight: 400;
        }

        span {
          display: block;
          overflow: visible;
          color: #171a26;
          text-align: left;
          font-size: 14px;
          font-weight: 400;
          line-height: 44px;
          white-space: nowrap;
          text-overflow: clip;
          cursor: pointer;
        }
      }
    }
    .show-more {
      height: auto;
      max-height: none;
      overflow: visible;
    }
    .btn {
      position: absolute;
      right: 16px;
      top: 8px;
      span {
        margin-left: 12px;
        color: #438cde;
        display: inline-flex;
        align-items: center;
        gap: 2px;
        padding: 0;
        border: none;
        font-size: 14px;
        line-height: 28px;
        &:hover {
          cursor: pointer;
          color: $theme_color;
        }
      }
    }
  }
}
/** 品牌 end */
/** 其他筛选项  start */
.other {
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  min-height: 44px;
  font-size: 14px;
  &:last-child {
    border: none;
  }
  > div:first-child {
    width: 88px;
    background: transparent;
    padding-left: 16px;
    line-height: 44px;
    color: #666;
    font-weight: 400;
    flex-shrink: 0;
  }
  > div:last-child {
    flex: 1;
    min-width: 0;
    width: auto;
    padding: 0 16px;
    position: relative;
    .list {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      width: calc(100% - 72px);
      height: 44px;
      margin: 0;
      padding: 0;
      overflow: hidden;
      list-style: none;
      .item {
        flex: 0 0 auto;
        width: auto;
        max-width: none;
        height: 44px;
        margin: 0 40px 0 0;
        line-height: 44px;
        color: #171a26;
        overflow: visible;
        white-space: nowrap;
        text-overflow: clip;
        font-size: 14px;
        font-weight: 400;
        padding: 0;
        cursor: pointer;
        &:hover {
          color: $theme_color;
        }

        &.is-active {
          color: $theme_color;
          font-weight: 400;
        }
      }
    }

    .show-more {
      height: auto;
      max-height: none;
      overflow: visible;
    }

    .btn {
      position: absolute;
      right: 16px;
      top: 8px;
      span {
        margin-left: 12px;
        color: #438cde;
        display: inline-flex;
        align-items: center;
        gap: 2px;
        padding: 0;
        border: none;
        font-size: 14px;
        line-height: 28px;
        &:hover {
          cursor: pointer;
          color: $theme_color;
        }
      }
    }
  }
}
.more-options {
  margin: 0;
  padding: 10px 16px;
  color: #438cde;
  font-size: 14px;
  cursor: pointer;
  text-align: right;
}
.more-options:hover {
  color: $theme_color;
}
/** 其他筛选项  end */
</style>
