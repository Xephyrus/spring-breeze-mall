<style lang="scss">
@import "./oss-manage.scss";
</style>
<template>
  <div class="search oss-manage" :class="{ 'oss-manage-picker': isComponent }">
    <div class="oss-panel">
      <div class="oss-toolbar">
        <div class="oss-tabs">
          <div
            class="oss-tab"
            :class="{ active: activeCategoryTab === 'IMAGE' }"
            @click="handleCategoryTabChange('IMAGE')"
          >
            图片
          </div>
          <div
            class="oss-tab"
            :class="{ active: activeCategoryTab === 'VIDEO' }"
            @click="handleCategoryTabChange('VIDEO')"
          >
            视频
          </div>
          <div
            v-if="!isComponent"
            class="oss-tab"
            :class="{ active: activeCategoryTab === 'FILE' }"
            @click="handleCategoryTabChange('FILE')"
          >
            文件
          </div>
        </div>
        <div class="oss-actions">
          <el-upload
            v-if="canUploadImages"
            ref="upRef"
            :action="sellerUrl + '/store/common/upload/file'"
            :accept="uploadAccept"
            :data="uploadData"
            :headers="accessToken"
            :before-upload="beforeUpload"
            :on-error="handleError"
            :on-success="handleSuccess"
            :show-file-list="false"
            multiple
            style="display: inline-block"
          >
            <el-button type="primary">{{ uploadButtonText }}</el-button>
          </el-upload>
          <el-button v-if="!isComponent && showType == 'list'" @click="removeAll">
            批量删除
          </el-button>
        </div>
      </div>

      <el-row class="oss-manage-box">
        <el-col v-if="canShowGroups" :span="isComponent ? 5 : 4">
          <div class="oss-side">
            <div v-if="!isComponent" class="oss-add-group">
              <el-button class="oss-add-group-btn" @click="handleClickAddGroup">
                + 添加分组
              </el-button>
            </div>
            <el-tree
              :key="treeRenderKey"
              :data="treeData"
              node-key="value"
              :props="{ label: 'title', children: 'children' }"
              :indent="0"
              highlight-current
              class="demo-tree-render oss-group-tree"
              @node-click="handleTreeNodeClick"
            >
              <template #default="{ data }">
                <span v-if="data" class="oss-tree-node">
                  <span class="oss-tree-label">
                    <el-icon class="oss-tree-icon"><Folder /></el-icon>
                    {{ data.title }}
                  </span>
                  <el-dropdown
                    v-if="data.value !== '0' && !isComponent"
                    trigger="click"
                    @command="(cmd) => onTreeDropdownCommand(cmd, data)"
                  >
                    <span class="oss-tree-more" @click.stop>···</span>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <el-dropdown-item command="edit">编辑</el-dropdown-item>
                        <el-dropdown-item command="delete">删除</el-dropdown-item>
                      </el-dropdown-menu>
                    </template>
                  </el-dropdown>
                </span>
              </template>
            </el-tree>
          </div>
        </el-col>
        <el-col :span="canShowGroups ? (isComponent ? 19 : 20) : 24">
          <div class="oss-main">
            <el-checkbox-group
              :model-value="selectedOss"
              @update:model-value="(v) => (selectedOss = (Array.isArray(v) ? v : [v]).map(String))"
              @change="(val: unknown) => selectOssChange(Array.isArray(val) ? val.map(String) : [])"
            >
              <div class="oss-grid">
                <div v-for="(item, index) in data" :key="index" class="oss-grid-item">
                  <div
                    class="oss-card"
                    :class="{
                      'is-checked': selectedOss.includes(item.id + ',' + item.url),
                      'oss-card-selectable': isComponent && selectImage,
                    }"
                    @click="handleCardClick(item, $event)"
                  >
                    <el-checkbox
                      :value="item.id + ',' + item.url"
                      class="oss-card-check"
                      @click.stop
                    />
                    <img
                      v-if="isImageFile(item) && !imgFailIds.has(item.id)"
                      :src="item.url"
                      alt=""
                      @error="onImgError(item)"
                    />
                    <div v-else-if="isImageFile(item)" class="card-file">
                      <el-icon :size="28"><Picture /></el-icon>
                    </div>
                    <video v-else-if="isVideoFile(item)" class="card-media" :src="item.url" muted />
                    <div v-else class="card-file">
                      <el-icon :size="28"><Document /></el-icon>
                    </div>
                    <div class="oss-card-ops">
                      <div @click.prevent="download(item)">
                        <el-tooltip content="下载" placement="top">
                          <el-icon :size="18"><Download /></el-icon>
                        </el-tooltip>
                      </div>
                      <div @click.prevent="remove(item)">
                        <el-tooltip content="删除" placement="top">
                          <el-icon :size="18"><Delete /></el-icon>
                        </el-tooltip>
                      </div>
                      <div @click.prevent="previewFile(item)">
                        <el-tooltip content="预览" placement="top">
                          <el-icon :size="22"><View /></el-icon>
                        </el-tooltip>
                      </div>
                    </div>
                  </div>
                  <el-tooltip :content="item.name" placement="bottom">
                    <div class="oss-name">{{ item.name }}</div>
                  </el-tooltip>
                </div>
              </div>
            </el-checkbox-group>
            <el-empty v-if="!loading && !data.length" description="暂无文件" :image-size="100" />
            <div class="oss-pager">
              <el-pagination
                v-model:current-page="searchForm.pageNumber"
                v-model:page-size="searchForm.pageSize"
                :total="total"
                layout="total, prev, pager, next, jumper"
                size="small"
                @current-change="pageChange"
              />
            </div>
            <div v-if="isComponent && selectImage && !hideSelectFooter" class="oss-select-footer">
              <el-button @click="handleSelectCancel">取消</el-button>
              <el-button type="primary" @click="handleSelectConfirm">确定</el-button>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    <el-dialog
      v-model="modalVisible"
      :close-on-click-modal="false"
      :title="modalTitle"
      width="500px"
      destroy-on-close
    >
      <el-form ref="formRef" label-width="95px" :model="form" :rules="formValidate">
        <el-form-item label="原文件名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="存储文件名" prop="fileKey">
          <el-input v-model="form.fileKey" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleCancel">取消</el-button>
        <el-button :loading="submitLoading" type="primary" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="picVisible" :title="picTitle" width="600px">
      <img :src="file.url" alt="图片加载失败" style="width: 100%; margin: 0 auto; display: block" />
      <template #footer>
        <span>
          文件类型：{{ file.fileType }} 文件大小：{{ file.msize }} 创建时间：{{ file.createTime }}
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="fileVisible" :title="fileTitle" width="800px" destroy-on-close>
      <iframe
        v-if="isPdfFile(file)"
        :src="file.url"
        style="width: 100%; height: 70vh; border: none"
        title="文件预览"
      />
      <div v-else class="file-preview-fallback">
        <el-icon :size="64"><Document /></el-icon>
        <p class="file-preview-name">{{ file.name }}</p>
        <p class="file-preview-tip">该文件类型暂不支持在线预览</p>
        <el-button type="primary" @click="download(file)">下载文件</el-button>
      </div>
      <template #footer>
        <span>
          文件类型：{{ file.fileType }} 文件大小：{{ file.msize }} 创建时间：{{ file.createTime }}
        </span>
      </template>
    </el-dialog>

    <el-dialog
      v-model="videoVisible"
      :title="videoTitle"
      width="800px"
      destroy-on-close
      @close="closeVideo"
      @opened="initDPlayer"
    >
      <div ref="dplayerRef"></div>
      <template #footer>
        <span>
          文件类型：{{ file.fileType }} 文件大小：{{ file.msize }} 创建时间：{{ file.createTime }}
        </span>
      </template>
    </el-dialog>

    <el-dialog
      v-model="enableGroup"
      :title="insertOrUpdate === 'insert' ? '添加分组' : '修改分组'"
      width="500px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="formValidateRef"
        label-width="80px"
        :model="groupFormValidate"
        :rules="groupRuleValidate"
      >
        <el-form-item label="分组名称" prop="directoryName">
          <el-input v-model="groupFormValidate.directoryName" />
        </el-form-item>
      </el-form>
      <div class="modal-footer">
        <el-button @click="enableGroup = false">取消</el-button>
        <el-button type="primary" :loading="groupLoading" @click="submitAddGroup">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script lang="ts">
/**
 * 商家素材管理（OSS 资源库）。
 * - 固定 STORE 角色，仅管理本店素材，API 走 /store/common/*
 * - 支持图片/视频/文件分类、分组 CRUD、上传、预览、下载、删除
 * - isComponent=true 时作为弹窗选择器嵌入商品编辑、店铺装修等页面
 */

export {};
</script>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { Delete, Download, View, Document, Folder, Picture } from "@element-plus/icons-vue";
import {
  addFileDirectory,
  deleteFile,
  delFileDirectory,
  getFileDirectory,
  getFileListData,
  renameFile,
  updateFileDirectory,
} from "@/api/index";
import { sellerUrl } from "@/libs/axios";
import { getStore } from "@spring-breeze/shared";

import { STORAGE_KEYS } from "@/constants/storage-keys";
defineOptions({ name: "oss-manage" });

const props = defineProps({
  isComponent: {
    default: false,
    type: Boolean,
  },
  choose: {
    type: String,
    default: "",
  },
  initialize: {
    type: Boolean,
    default: false,
  },
  maxSelect: {
    type: Number,
    default: 0,
  },
  hideSelectFooter: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["callback", "selected"]);

// 加载失败的图片 id 集合：裂图时用图标占位代替浏览器默认裂图样式
const imgFailIds = ref(new Set());

function onImgError(item: OssFileRow): void {
  imgFailIds.value.add(item.id);
}

interface GroupForm {
  id: string | number;
  level: number;
  parentId: string;
  directoryName: string;
}

const groupFormValidate = ref<GroupForm>({
  id: "",
  level: 0,
  parentId: "0",
  directoryName: "",
});

const groupRuleValidate = {
  directoryName: [
    {
      required: true,
      message: "请输入分组名称",
      trigger: "blur",
    },
  ],
};

const enableGroup = ref(false); // 是否展示分组
const selectImage = ref(false); //是否是选择
/** 素材文件行 */
interface OssFileRow {
  id?: string | number;
  name?: string;
  url?: string;
  fileType?: string;
  fileCategory?: string;
  msize?: number | string;
  createTime?: string;
  fileKey?: string;
  directoryId?: string | number;
  [key: string]: unknown;
}

/** 分组树节点 */
interface OssGroupNode {
  id?: string | number;
  name?: string;
  directoryName?: string;
  parentId?: string | number;
  children?: OssGroupNode[];
  [key: string]: unknown;
}

/** Element Plus 表单实例 */
interface FormInstanceLike {
  validate: (callback: (valid: boolean) => void) => void;
  resetFields?: () => void;
}

const accessToken = ref<{ accessToken?: unknown }>({}); // 上传token鉴权
const loading = ref(false); // 表单加载状态
const showType = ref("list"); // 展示类型
const modalVisible = ref(false); // 添加或编辑显示
const videoVisible = ref(false); // 视频预览
const picVisible = ref(false); // 图片预览
const fileVisible = ref(false); // 文件预览
const picTitle = ref(""); // 图片 title
const videoTitle = ref(""); // 视频 title
const fileTitle = ref(""); // 文件 title
const pendingVideoUrl = ref(""); // 待播放视频地址
const modalTitle = ref(""); // 添加或编辑标题
const activeRoleTab = ref("STORE"); // 商家固定为 STORE，与素材 ownerId（storeId）一致
const activeCategoryTab = ref("IMAGE");

const searchForm = reactive<{
  name: string;
  fileKey: string;
  fileType: string;
  fileCategory: string;
  userEnums: string;
  pageNumber: number;
  pageSize: number;
  sort: string;
  order: string;
  fileDirectoryId?: string;
  directoryPath?: string;
}>({
  // 搜索框对应data对象
  name: "",
  fileKey: "",
  fileType: "",
  fileCategory: "IMAGE",
  userEnums: "STORE",
  pageNumber: 1, // 当前页数
  pageSize: 20, // 页面大小
  sort: "createTime", // 默认排序字段
  order: "desc", // 默认排序方式
});

const oldKey = ref(""); // 请求参数
const form = ref<{ id?: string | number; name: string; fileKey: string }>({
  // 表单
  id: "",
  name: "",
  fileKey: "",
});

const file = ref<OssFileRow>({}); // 文件数据
// 表单验证规则
const formValidate = {
  name: [{ required: true, message: "不能为空", trigger: "blur" }],
  fileKey: [{ required: true, message: "不能为空", trigger: "blur" }],
};

const submitLoading = ref(false); // 添加或编辑提交状态
const selectList = ref<OssFileRow[]>([]); // 多选数据
const selectCount = ref(0); // 多选计数
const data = ref<OssFileRow[]>([]); // 表单数据
const total = ref(0); // 表单数据总数
const pageSizeOpts = ref([5, 10, 20]); // 页码展示项
const list = ref<OssFileRow[]>([]); // 列表
//树结构
const treeData = ref<OssGroupNode[]>([]);

const treeDataDefault = ref<OssGroupNode[]>([]);

const treeRenderKey = ref(0);

const selectedGroupData = ref("");

const insertOrUpdate = ref("insert");

const groupLoading = ref(false);
// 图片列表
/** 已选素材的 "id,url" 键（与模板 includes 的判断口径一致） */
const selectedOss = ref<string[]>([]);

// 模板 ref：up/form/formValidate 与顶层变量重名，改名避免互相覆盖
const upRef = ref(null);

const formRef = ref<FormInstanceLike | null>(null);

const formValidateRef = ref<FormInstanceLike | null>(null);

const dplayerRef = ref(null);

watch(selectImage, (val) => {
  if (val) {
    if (props.isComponent) {
      // 弹窗选图模式：加载本店素材，而非平台管理员资源
      activeRoleTab.value = "STORE";
      searchForm.userEnums = "STORE";
      init();
    } else if (!data.value.length) {
      init();
    }
  }
});
watch(
  () => props.choose,
  (val) => {
    if (val) selectImage.value = Boolean(val);
  },
);
watch(selectedOss, (val) => {
  if (val?.length && !(props.isComponent && selectImage.value)) {
    emit("callback", { url: val[val.length - 1]?.split(",")[1] ?? "" });
  }
});
// 弹窗打开时重置状态并加载分组与素材列表
watch(
  () => props.initialize,
  (val) => {
    if (val && props.isComponent) {
      selectedOss.value = [];
      activeRoleTab.value = "STORE";
      activeCategoryTab.value = "IMAGE";
      searchForm.userEnums = "STORE";
      searchForm.fileCategory = "IMAGE";
      delete searchForm.fileDirectoryId;
      selectedGroupData.value = "";
      selectImage.value = true;
    }
  },
);

// 商家端展示分组树与分组维护能力
const canShowGroups = computed(() => {
  return activeRoleTab.value === "STORE";
});
// 商家端允许上传图片/视频（文件仅在发票上传业务中使用）
const canUploadImages = computed(() => {
  return activeRoleTab.value === "STORE" && activeCategoryTab.value !== "FILE";
});

const uploadAccept = computed(() => {
  if (activeCategoryTab.value === "VIDEO") return "video/*";
  return "image/*";
});

const uploadButtonText = computed(() => {
  const textMap: Record<string, string> = {
    IMAGE: "上传图片",
    VIDEO: "上传视频",
  };
  return textMap[activeCategoryTab.value] || "上传图片";
});

const uploadData = computed<Record<string, string>>(() => {
  const data: Record<string, string> = {
    userEnums: activeRoleTab.value,
    directoryType: activeRoleTab.value,
  };
  const directoryId = searchForm.fileDirectoryId;
  if (directoryId && directoryId !== "0") {
    data.directoryPath = directoryId;
  }
  return data;
});

function beforeUpload(file: File): boolean {
  if (!canUploadImages.value) {
    ElMessage.warning("当前模块不支持上传");
    return false;
  }
  if (activeCategoryTab.value === "IMAGE") {
    const isImg =
      (file?.type && file.type.startsWith("image/")) ||
      /\.(jpg|jpeg|png|gif|webp|bmp|svg)$/i.test(file?.name ?? "");
    if (!isImg) {
      ElMessage.warning("请上传图片格式文件");
      return false;
    }
  } else if (activeCategoryTab.value === "VIDEO") {
    const isVid =
      (file?.type && file.type.startsWith("video/")) ||
      /\.(mp4|webm|ogg|mov|avi|mkv)$/i.test(file?.name ?? "");
    if (!isVid) {
      ElMessage.warning("请上传视频格式文件");
      return false;
    }
  }
  const maxSize = 20480 * 1024;
  if (file && file.size > maxSize) {
    handleMaxSize(file);
    return false;
  }
  return true;
}

function handleTreeNodeClick(data?: OssGroupNode): void {
  if (data) {
    handleCateChange([data]);
  }
}

function onTreeDropdownCommand(cmd: string, data: OssGroupNode | string): void {
  selectedGroupData.value = typeof data === "string" ? data : String(data?.id ?? "");
  if (cmd === "edit") {
    handleContextMenuEdit(null, null, data as OssGroupNode);
  } else if (cmd === "delete") {
    handleContextMenuDelete(data as OssGroupNode);
  }
}

function handleCategoryTabChange(name: string): void {
  activeCategoryTab.value = name;
  searchForm.fileCategory = name;
  searchForm.fileType = "";
  searchForm.pageNumber = 1;
  delete searchForm.fileDirectoryId;
  selectedGroupData.value = "";
  selectedOss.value = [];
  if (showType.value === "list") {
    searchForm.pageSize = 20;
  } else {
    searchForm.pageSize = 12;
  }
  updateTreeDataByRole();
  getDataList();
}

function updateTreeDataByRole(): void {
  const rootTitleMap: Record<string, string> = {
    IMAGE: "全部图片",
    VIDEO: "全部视频",
    FILE: "全部文件",
  };
  const currentTree = filterTreeByRole(treeDataDefault.value, activeRoleTab.value);
  treeData.value = [
    {
      title: rootTitleMap[activeCategoryTab.value] || "全部图片",
      label: "全部分类",
      value: "0",
      type: activeRoleTab.value,
      level: 0,
      children: [],
      id: "0",
      categoryId: 0,
    },
    ...currentTree,
  ];
  treeRenderKey.value += 1;
}

function filterTreeByRole(tree: OssGroupNode[] = [], role?: string): OssGroupNode[] {
  if (!tree?.length) return [];
  return tree
    .filter((item) => item.type === role)
    .map((item) => ({
      ...item,
      children: [],
    }));
}
// 复选框值改变时触发
function selectOssChange(e: string[]): void {
  if (props.maxSelect === 1 && e.length > 1) {
    const last = e[e.length - 1];
    selectedOss.value = [last];
    e = [last];
  }
  if (e) {
    selectList.value = e.map((item) => ({
      id: item.split(",")[0],
    }));
    selectCount.value = e.length;
    // let size = 0;
    // e.forEach((item) => {size += item.fileSize * 1.0;});
    // totalSize.value = ((size * 1.0) / (1024 * 1024)).toFixed(2) + " MB";
    emit("selected", e);
  }
}

function handleCardClick(item: OssFileRow, event?: MouseEvent): void {
  if (!(props.isComponent && selectImage.value)) return;
  const target = event?.target as HTMLElement | null;
  if (target?.closest?.(".preview") || target?.closest?.(".card-checkbox")) {
    return;
  }
  const key = `${item.id},${item.url}`;
  let next;
  if (props.maxSelect === 1) {
    next = selectedOss.value.includes(key) ? [] : [key];
  } else if (selectedOss.value.includes(key)) {
    next = selectedOss.value.filter((k) => k !== key);
  } else {
    next = [...selectedOss.value, key];
  }
  selectedOss.value = next;
  selectOssChange(next);
}
// 页码改变时回调
function pageChange(value: number): void {
  selectedOss.value = [];
  searchForm.pageNumber = value;
  getDataList();
}

// 编辑分组
function handleContextMenuEdit(_root: unknown, _node: unknown, data: OssGroupNode): void {
  insertOrUpdate.value = "update";
  enableGroup.value = true;
  groupFormValidate.value.id = String(data.value ?? data.id ?? "");
  groupFormValidate.value.directoryName = String(data.title ?? data.label ?? "");
  groupFormValidate.value.level = 0;
  groupFormValidate.value.parentId = "0";
}
// 删除分组
async function handleContextMenuDelete(val?: OssGroupNode | null): Promise<void> {
  void val;
  ElMessageBox.confirm("是否删除该分组", "提示", { type: "warning" })
    .then(async () => {
      const res = await delFileDirectory(String(selectedGroupData.value));
      if (res.success) {
        ElMessage.success("删除成功!");
        getDataList();
        getAllList();
      }
    })
    .catch(() => {});
}

async function submitAddGroup(): Promise<void> {
  const elForm = formValidateRef.value;
  if (!elForm) return;
  elForm.validate(async (valid: boolean) => {
    if (valid) {
      let res;
      const params = {
        directoryName: groupFormValidate.value.directoryName,
        level: 0,
        parentId: "0",
        directoryType: activeRoleTab.value,
      };
      if (insertOrUpdate.value === "insert") {
        res = await addFileDirectory(params);
      } else {
        Object.assign(params, { id: groupFormValidate.value.id });
        res = await updateFileDirectory(params);
      }

      if (res.success) {
        ElMessage.success("操作成功!");
        enableGroup.value = false;
        getAllList();
      }
    } else {
      ElMessage.error("请填写完整信息!");
    }
  });
}

function handleClickAddGroup(): void {
  insertOrUpdate.value = "insert";
  groupFormValidate.value = {
    id: "",
    level: 0,
    parentId: "0",
    directoryName: "",
  };
  enableGroup.value = true;
}

// 获取全部文件目录
function getAllList(parent_id?: string | number): void {
  loading.value = true;
  void parent_id;
  getFileDirectory().then((res) => {
    loading.value = false;
    if (res.success) {
      treeDataDefault.value = getTree((res.result ?? []) as unknown as OssGroupNode[]);
      updateTreeDataByRole();
    }
  });
}
// 文件目录分类格式化：仅展示一级分组
function getTree(tree: OssGroupNode[] = []): OssGroupNode[] {
  const flat: OssGroupNode[] = [];
  const walk = (nodes?: OssGroupNode[]): void => {
    if (!nodes || !nodes.length) return;
    nodes.forEach((item) => {
      flat.push({
        title: item.directoryName,
        value: item.id,
        type: item.directoryType,
        label: item.directoryName,
        level: 0,
        expand: false,
        selected: false,
        contextmenu: false,
        parentId: "0",
        children: [],
      });
      if (item.children && item.children.length) {
        walk(item.children);
      }
    });
  };
  walk(tree);
  return flat;
}

// 选择分类回调
function handleCateChange(data?: OssGroupNode[]): void {
  if (data) {
    const node = data[0] ?? {};
    selectedGroupData.value = String(node.value ?? "");
    const { value, type, level } = node;
    list.value.push({ value, type, level });
    searchForm.fileDirectoryId = value == null ? undefined : String(value);
    if (String(value ?? "") === "0") {
      searchForm.fileDirectoryId = undefined;
    }
    searchForm.userEnums = String(type ?? activeRoleTab.value);
    getDataList();
    selectedOss.value = [];
  }
}

function handleSelectConfirm() {
  if (!selectedOss.value.length) {
    ElMessage.warning("请选择图片");
    return;
  }
  const last = selectedOss.value[selectedOss.value.length - 1];
  emit("callback", { url: last.split(",")[1] });
}

function handleSelectCancel() {
  selectedOss.value = [];
  emit("callback", { url: "" });
}
// 初始化数据
function init() {
  accessToken.value = {
    accessToken: getStore(STORAGE_KEYS.accessToken),
  };
  searchForm.userEnums = activeRoleTab.value;
  searchForm.fileCategory = activeCategoryTab.value;
  getDataList();
  getAllList();
}
// 查看大图
function showPic(v: OssFileRow): void {
  prepareFileMeta(v);
  picTitle.value = v.name || "图片预览";
  picVisible.value = true;
}
// 查看文件（PDF 等）
function showFile(v: OssFileRow): void {
  prepareFileMeta(v);
  fileTitle.value = v.name || "文件预览";
  fileVisible.value = true;
}
// 查看视频
function showVideo(v: OssFileRow): void {
  prepareFileMeta(v);
  videoTitle.value = v.name || "视频预览";
  pendingVideoUrl.value = String(v.url ?? "");
  videoVisible.value = true;
}
/** DPlayer 实例（只用到 destroy） */
interface DPlayerInstance {
  destroy?: () => void;
}

let dp: DPlayerInstance | null = null;

async function initDPlayer(): Promise<void> {
  const container = dplayerRef.value;
  if (!container || !pendingVideoUrl.value) return;
  if (dp) {
    dp.destroy?.();
    dp = null;
  }
  const { default: DPlayer } = await import("dplayer");
  dp = new DPlayer({
    container,
    screenshot: true,
    video: {
      url: pendingVideoUrl.value,
    },
  });
}
// 关闭视频
function closeVideo(): void {
  if (dp) {
    dp.destroy?.();
    dp = null;
  }
  pendingVideoUrl.value = "";
}
// 获取列表数据
function getDataList(_type: string | null = null): void {
  if (showType.value === "list") {
    pageSizeOpts.value = [10, 20, 50];
  } else {
    pageSizeOpts.value = [12, 24, 48];
  }
  loading.value = true;
  getFileListData(searchForm)
    .then((res) => {
      if (res?.success && res.result) {
        imgFailIds.value = new Set();
        const page = res.result as unknown as
          { records?: OssFileRow[]; total?: number } | undefined;
        data.value = page?.records ?? [];
        total.value = page?.total ?? 0;
      } else {
        data.value = [];
        total.value = 0;
      }
    })
    .catch(() => {
      data.value = [];
      total.value = 0;
    })
    .finally(() => {
      loading.value = false;
    });
}

function isImageFile(row?: OssFileRow | null): boolean {
  return row?.fileCategory === "IMAGE" || Boolean(row?.fileType?.includes("image"));
}

function isVideoFile(row?: OssFileRow | null): boolean {
  return row?.fileCategory === "VIDEO" || Boolean(row?.fileType?.includes("video"));
}

function isPdfFile(row?: OssFileRow | null): boolean {
  return row?.fileType === "application/pdf" || Boolean(row?.name?.toLowerCase().endsWith(".pdf"));
}

function previewFile(item: OssFileRow): void {
  if (isVideoFile(item)) {
    showVideo(item);
  } else if (isImageFile(item)) {
    showPic(item);
  } else {
    showFile(item);
  }
}

function prepareFileMeta(v: OssFileRow): void {
  file.value = v;
  file.value.msize = `${((Number(v.fileSize ?? 0) * 1.0) / (1024 * 1024)).toFixed(2)} MB`;
}
// 上传文件超过大小限制
function handleMaxSize(_file?: File): void {
  ElMessage.warning("所选文件大小过大，不得超过 20MB");
}
// 上传成功回调
function handleSuccess(
  res: { success?: boolean; message?: string },
  file: { name?: string },
): void {
  if (!canUploadImages.value) {
    ElMessage.warning("当前模块不支持上传");
    return;
  }
  if (res.success) {
    ElMessage.success("上传文件 " + file.name + " 成功");
    getDataList();
  } else {
    ElMessage.error(res.message ?? "上传失败");
  }
}
// 上传失败回调
function handleError(error: unknown): void {
  ElMessage.error(String(error));
}
// 取消修改文件名
function handleCancel() {
  modalVisible.value = false;
}
// 下载文件
function download(v: OssFileRow): void {
  window.open(`${String(v.url ?? "")}?attname=&response-content-type=application/octet-stream`);
}
// 批量删除文件
function removeAll(): void {
  if (selectCount.value <= 0) {
    ElMessage.warning("您还未选择要删除的数据");
    return;
  }
  ElMessageBox.confirm("您确认要删除所选的 " + selectCount.value + " 个文件?", "确认删除", {
    type: "warning",
  })
    .then(() => {
      let ids = "";
      selectList.value.forEach(function (e) {
        ids += e.id + ",";
      });
      ids = ids.substring(0, ids.length - 1);
      deleteFile(ids, {})
        .then((res: { success?: boolean }) => {
          if (res.success) {
            selectedOss.value = [];
            // clearSelectAll();
            init();
            ElMessage.success("批量删除文件成功");
          }
        })
        .catch(() => {});
    })
    .catch(() => {});
}
// 单个删除文件
function remove(v: OssFileRow): void {
  ElMessageBox.confirm("您确认要删除文件 " + v.name + " ?", "确认删除", { type: "warning" })
    .then(() => {
      deleteFile(String(v.id ?? ""), {}).then((res: { success?: boolean }) => {
        if (res.success) {
          ElMessage.success("删除文件 " + v.name + " 成功");
          getDataList();
        }
      });
    })
    .catch(() => {});
}
// 提交修改文件名
function handleSubmit(): void {
  const elForm = formRef.value;
  if (!elForm) return;
  elForm.validate((valid: boolean) => {
    if (valid) {
      submitLoading.value = true;
      let params = {
        id: form.value.id,
        key: oldKey.value,
        newKey: form.value.fileKey,
        newName: form.value.name,
      };
      renameFile(params).then((res) => {
        submitLoading.value = false;
        if (res.success) {
          ElMessage.success("操作成功");
          getDataList();
          modalVisible.value = false;
        }
      });
    }
  });
}

onMounted(() => {
  if (!props.isComponent) {
    // 是组件的话，初始化不调用接口
    init();
  } else {
    searchForm.pageSize = 18; // 页面大小
  }
});

// 父组件通过 ref 设置 selectImage 开启选图模式
defineExpose({ selectImage });
</script>
