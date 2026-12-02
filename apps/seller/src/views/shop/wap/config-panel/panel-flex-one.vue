<template>
  <div class="panel-flex-one">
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
        <div class="section-title">内容设置</div>
        <div class="img-preview" v-if="item.img">
          <img :src="item.img" alt="" />
        </div>
        <div class="img-placeholder" v-else>尺寸不限</div>
        <div class="btn-row">
          <el-button plain type="primary" size="small" @click="pickImage">选择照片</el-button>
          <el-button plain type="primary" size="small" @click="openHotzone">绘制热区</el-button>
        </div>
      </div>
    </template>

    <template v-else>
      <div class="panel-card">
        <div class="section-title">颜色设置</div>
        <color-field
          v-model="res.options.bgColor"
          label="背景颜色"
          :default-value="defaults.bgColor"
        />
      </div>
      <div class="panel-card">
        <div class="section-title">边距设置</div>
        <slider-field
          v-model="res.options.paddingTop"
          label="上边距"
          :min="0"
          :max="100"
        />
        <slider-field
          v-model="res.options.paddingBottom"
          label="下边距"
          :min="0"
          :max="100"
        />
        <slider-field
          v-model="res.options.paddingX"
          label="左右边距"
          :min="0"
          :max="40"
        />
        <slider-field
          v-model="res.options.pageGap"
          label="页面间距"
          :min="0"
          :max="100"
        />
      </div>
      <div class="panel-card panel-card-fill">
        <div class="section-title">圆角设置</div>
        <slider-field
          v-model="res.options.borderRadius"
          label="背景圆角"
          :min="0"
          :max="30"
        />
        <slider-field
          v-model="res.options.imgRadius"
          label="内容圆角"
          :min="0"
          :max="30"
        />
      </div>
    </template>

    <hotzone ref="hotzone" @changeZone="changeZone"></hotzone>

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

<script lang="ts">
import type { HotzoneInstance, OssManageInstance } from "@/types/components";
import { defineComponent, type PropType } from "vue";
import ColorField from "../controls/color-field.vue";
import SliderField from "../controls/slider-field.vue";
import hotzone from "@/views/shop/hotzone";
import ossManage from "@/views/sys/oss-manage/oss-manage.vue";
import { ElMessage } from "element-plus";

/** 弹性布局项（图片 + 热区） */
interface FlexOneItem {
  img: string;
  url: unknown;
  link: string;
  size: string;
  model: string;
  /** 热区数据（百分比坐标数组），由热区编辑器回写 */
  zoneInfo?: unknown[];
}

/** 面板 options */
interface FlexOneOptions {
  bgColor: string;
  borderRadius: number;
  imgRadius: number;
  paddingTop: number;
  paddingBottom: number;
  paddingX: number;
  pageGap: number;
  list: FlexOneItem[];
}

/** 装饰器注入的数据对象 */
interface FlexOneRes {
  options: FlexOneOptions;
  [key: string]: unknown;
}

const DEFAULTS = {
  bgColor: "#FFFFFF",
  paddingTop: 10,
  paddingBottom: 10,
  paddingX: 12,
  pageGap: 0,
  borderRadius: 0,
  imgRadius: 0,
};

export default defineComponent({
  name: "PanelFlexOne",
  hideDecorateTitle: true,
  components: { ColorField, SliderField, hotzone, ossManage },
  props: {
    /** 装修数据（options 由装饰器注入并原地修改） */
    res: { type: Object as PropType<FlexOneRes>, required: true },
  },
  data() {
    return {
      defaults: DEFAULTS,
      activeTab: "content",
      tabs: [
        { key: "content", title: "内容" },
        { key: "style", title: "样式" },
      ],
      picModelFlag: false,
    };
  },
  computed: {
    item() {
      return this.res.options.list[0];
    },
  },
  created() {
    this.res.options = Object.assign({}, DEFAULTS, this.res.options);
    if (!Array.isArray(this.res.options.list) || !this.res.options.list.length) {
      this.res.options.list = [
        { img: "", url: "", link: "", size: "750*280", model: "hotzone" },
      ];
    }
  },
  methods: {
    pickImage() {
      this.picModelFlag = true;
      this.$nextTick(() => {
        const oss = this.$refs.ossManage as unknown as OssManageInstance | undefined;
        if (!oss) return;
        oss.selectImage = true;
        oss.fileType = "pic";
        oss.changeFileType();
      });
    },
    callbackSelected(val: { url?: string } | null): void {
      this.picModelFlag = false;
      if (val && val.url) {
        this.item.img = val.url;
      }
    },
    openHotzone() {
      if (!this.item.img) {
        ElMessage.warning("请先选择照片");
        return;
      }
      const hotzone = this.$refs.hotzone as unknown as HotzoneInstance | undefined;
      hotzone?.open(this.item);
    },
    changeZone(zoneInfo: unknown[]): void {
      this.item.zoneInfo = zoneInfo;
    },
  },
});
</script>

<style scoped lang="scss">
@import "@/styles/decorate-panel.scss";
.panel-flex-one {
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
.panel-card {
  background: #ffffff;
  border-radius: 8px;
  padding: 14px;
  margin-bottom: 12px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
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
.img-preview {
  border: 1px dashed #dcdfe6;
  border-radius: 6px;
  padding: 6px;
  margin-bottom: 10px;
  img {
    width: 100%;
    display: block;
    border-radius: 4px;
  }
}
.img-placeholder {
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px dashed #dcdfe6;
  border-radius: 6px;
  color: #909399;
  font-size: 12px;
  margin-bottom: 10px;
}
.btn-row {
  display: flex;
  gap: 8px;
  :deep(.el-button),
  .el-button {
    flex: 1;
    min-width: 0;
    margin: 0 !important;
  }
}
</style>
