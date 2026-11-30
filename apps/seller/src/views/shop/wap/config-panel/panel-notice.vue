<template>
  <div class="panel-notice">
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
      <div class="panel-card">
        <div class="section-title">图标设置</div>
        <div class="section-tip">支持上传 1 张图片，建议宽度 130*36px</div>
        <div class="icon-row">
          <div class="icon-preview" v-if="item.img">
            <img :src="item.img" alt="" />
          </div>
          <div class="icon-placeholder" v-else>图标</div>
          <el-button plain type="primary" @click="pickImage">上传图标</el-button>
        </div>
      </div>

      <div class="panel-card panel-card-fill">
        <div class="section-title">公告设置</div>
        <div class="section-tip">最多可添加 10 个版块</div>
        <div class="notice-item" v-for="(notice, index) in item.title" :key="index">
          <div class="notice-item-head">
            <span>版块 {{ index + 1 }}</span>
            <div class="img-item-ops">
              <el-icon :class="{ disabled: index === 0 }" @click="moveItem(index, -1)"><Top /></el-icon>
              <el-icon
                :class="{ disabled: index === item.title.length - 1 }"
                @click="moveItem(index, 1)"
                ><Bottom
              /></el-icon>
              <el-icon class="del" @click="removeItem(index)"><Delete /></el-icon>
            </div>
          </div>
          <div class="field-row">
            <div class="field-label">标题</div>
            <el-input v-model="notice.context" maxlength="50" placeholder="请输入公告内容" />
          </div>
          <div class="field-row">
            <div class="field-label">链接</div>
            <div class="link-text" v-if="notice.url && notice.url.___type">{{ linkText(notice.url) }}</div>
            <el-button plain type="primary" @click="pickLink(notice)">选择链接</el-button>
          </div>
        </div>
        <el-button
          v-if="item.title.length < 10"
          class="add-btn"
          plain
          type="primary"
          @click="addItem"
          >+ 添加模块</el-button
        >
      </div>
    </template>

    <template v-else>
      <div class="panel-card">
        <div class="section-title">文字设置</div>
        <div class="ctrl-row">
          <div class="ctrl-label">滚动方向</div>
          <div class="ctrl-body">
            <div class="seg layout-seg">
              <div
                class="seg-item"
                :class="{ active: item.direction !== 'horizontal' }"
                @click="item.direction = 'vertical'"
              >
                上下
              </div>
              <div
                class="seg-item"
                :class="{ active: item.direction === 'horizontal' }"
                @click="item.direction = 'horizontal'"
              >
                左右
              </div>
            </div>
          </div>
        </div>
        <div class="ctrl-row">
          <div class="ctrl-label">文本位置</div>
          <div class="ctrl-body">
            <div class="seg layout-seg-3">
              <div
                v-for="opt in alignOptions"
                :key="opt.value"
                class="seg-item"
                :class="{ active: (item.textAlign || 'left') === opt.value }"
                @click="item.textAlign = opt.value"
              >
                {{ opt.title }}
              </div>
            </div>
          </div>
        </div>
        <color-field
          v-model="item.color"
          label="文字颜色"
          :default-value="defaults.itemColor"
        />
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
        <slider-field v-model="res.options.paddingX" label="左右边距" :min="0" :max="40" />
        <slider-field v-model="res.options.pageGap" label="页面间距" :min="0" :max="100" />
      </div>

      <div class="panel-card panel-card-fill">
        <div class="section-title">圆角设置</div>
        <slider-field v-model="res.options.borderRadius" label="背景圆角" :min="0" :max="30" />
      </div>
    </template>

    <liliDialog ref="liliDialog" @selectedLink="selectedLink"></liliDialog>

    <el-dialog v-model="picModelFlag" width="1200px" append-to-body destroy-on-close>
      <ossManage
        @callback="callbackSelected"
        :is-component="true"
        :initialize="picModelFlag"
        :max-select="1"
        ref="oss-manage"
      />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeMount, ref, useTemplateRef } from "vue";
import { Top, Bottom, Delete } from "@element-plus/icons-vue";
import ColorField from "../controls/color-field.vue";
import GradientField from "../controls/gradient-field.vue";
import SliderField from "../controls/slider-field.vue";
import ossManage from "@/views/sys/oss-manage/oss-manage";
import ways from "@/views/lili-dialog/wap";

const DEFAULTS = {
  bgColor1: "#FFFFFF",
  bgColor2: "#FFFFFF",
  paddingTop: 0,
  paddingBottom: 0,
  paddingX: 12,
  pageGap: 0,
  borderRadius: 0,
  itemColor: "#333333",
};

defineOptions({ name: "PanelNotice", hideDecorateTitle: true });

const props = defineProps<{
  res: { name?: string; options?: Record<string, any>; [key: string]: any };
}>();

const defaults = DEFAULTS;
const activeTab = ref("content");
const tabs = [
        { key: "content", title: "内容" },
        { key: "style", title: "样式" },
      ];
const picModelFlag = ref(false);

const item = computed(() => props.res.options.list[0] as Record<string, unknown>);
const currentItem = ref<Record<string, unknown> | null>(null);
const alignOptions = [
  { value: "left", title: "居左" },
  { value: "center", title: "居中" },
  { value: "right", title: "居右" },
];

const ossManageRef = useTemplateRef<{
  selectImage: boolean;
  fileType: string;
  changeFileType: () => void;
}>("oss-manage");
const liliDialog = useTemplateRef<{
  clearGoodsSelected: () => void;
  goodsFlag: boolean;
  flag: boolean;
}>("liliDialog");

// 等价于原 created：补齐默认样式、列表与首条公告
onBeforeMount(() => {
  props.res.options = Object.assign({}, DEFAULTS, props.res.options);
  if (!Array.isArray(props.res.options.list) || !props.res.options.list.length) {
    props.res.options.list = [{ title: [], color: "#333333", direction: "vertical", img: "" }];
  }
  const first = item.value;
  if (!Array.isArray(first.title) || !first.title.length) {
    first.title = [{ context: "这是一条公告", url: "" }];
  }
});

function linkText(url: Record<string, unknown>): string {
  const way = ways.find((e) => e.name === url.___type);
  const typeTitle = way ? way.title : "发现";
  const name = url.name || url.goodsName || url.memberName || url.title || "";
  return name ? `${typeTitle} - ${name}` : typeTitle;
}

function pickImage(): void {
  picModelFlag.value = true;
  void nextTick(() => {
    const oss = ossManageRef.value;
    if (!oss) return;
    oss.selectImage = true;
    oss.fileType = "pic";
    oss.changeFileType();
  });
}

function callbackSelected(val?: { url?: string }): void {
  picModelFlag.value = false;
  if (val?.url) {
    item.value.img = val.url;
  }
}

function pickLink(notice: Record<string, unknown>): void {
  currentItem.value = notice;
  const dialog = liliDialog.value;
  if (!dialog) return;
  dialog.clearGoodsSelected();
  dialog.goodsFlag = false;
  dialog.flag = true;
}

function selectedLink(val: Record<string, unknown>): void {
  if (!currentItem.value) return;
  delete val.selected;
  delete val.intro;
  delete val.mobileIntro;
  currentItem.value.url = val;
}

function moveItem(index: number, dir: number): void {
  const list = item.value.title as Array<Record<string, unknown>>;
  const target = index + dir;
  if (target < 0 || target >= list.length) return;
  list.splice(target, 1, ...list.splice(index, 1, list[target]));
}

function removeItem(index: number): void {
  (item.value.title as Array<Record<string, unknown>>).splice(index, 1);
}

function addItem(): void {
  (item.value.title as Array<Record<string, unknown>>).push({ context: "", url: "" });
}
</script>

<style scoped lang="scss">
@import "@spring-breeze/shared/styles/decorate/field-common.scss";
@import "../controls/panel-common.scss";
.panel-notice {
  background: #f5f7fa;
  margin: 0 -20px;
  padding: 0 12px 12px;
  min-height: 100%;
  box-sizing: border-box;
}
.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 50px;
  margin-bottom: 12px;
  padding: 0 14px;
  background: #ffffff;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  box-sizing: border-box;
  .panel-name {
    font-size: 16px;
    font-weight: bold;
    color: #303133;
  }
}
.panel-tabs {
  display: inline-flex;
  background: #f4f4f5;
  border-radius: 8px;
  padding: 3px;
  .panel-tab {
    padding: 5px 14px;
    font-size: 13px;
    border-radius: 6px;
    cursor: pointer;
    color: #606266;
    transition: all 0.2s ease;
    &.active {
      background: #ffffff;
      color: #409eff;
      font-weight: 600;
      box-shadow: 0 1px 4px rgba(0, 0, 0, 0.12);
    }
  }
}
.panel-card {
  background: #ffffff;
  border-radius: 8px;
  padding: 14px;
  margin-bottom: 12px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}
.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px;
}
.section-tip {
  font-size: 13px;
  color: #909399;
  margin-bottom: 10px;
}
.icon-row {
  display: flex;
  align-items: center;
  gap: 10px;
}
.icon-preview {
  width: 88px;
  height: 32px;
  border: 1px dashed #dcdfe6;
  border-radius: 6px;
  padding: 3px;
  box-sizing: border-box;
  img {
    width: 100%;
    height: 100%;
    display: block;
    object-fit: contain;
  }
}
.icon-placeholder {
  width: 88px;
  height: 32px;
  border: 1px dashed #dcdfe6;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 12px;
}
.notice-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 10px;
  margin-bottom: 10px;
  .notice-item-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-size: 14px;
    color: #303133;
    margin-bottom: 8px;
  }
}
.img-item-ops {
  display: flex;
  gap: 4px;
  .el-icon {
    padding: 4px;
    cursor: pointer;
    color: #606266;
    &:hover {
      color: #409eff;
    }
    &.del:hover {
      color: #e1251b;
    }
    &.disabled {
      color: #dcdfe6;
      cursor: not-allowed;
    }
  }
}
.field-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  &:last-child {
    margin-bottom: 0;
  }
  .field-label {
    font-size: 14px;
    color: #606266;
    margin-right: 10px;
    flex-shrink: 0;
    width: 32px;
  }
  .el-input {
    flex: 1;
    min-width: 0;
  }
  .el-button {
    flex-shrink: 0;
  }
}
.link-text {
  flex: 1;
  min-width: 0;
  font-size: 12px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.add-btn {
  width: 100%;
}
</style>
