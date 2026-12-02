<template>
  <div class="search">
    <el-card shadow="never">
      <el-tabs
        :model-value="searchForm.pageType"
        @update:model-value="(v) => (searchForm.pageType = v == null ? '' : String(v))"
        class="page-type-tabs"
        @tab-change="(name: string | number) => handleTabChange(String(name))"
      >
        <el-tab-pane
          v-for="typeItem in pageTypes"
          :key="typeItem.type"
          :name="typeItem.type"
          :label="typeItem.title"
        />
      </el-tabs>
      <div class="operation mb_10">
        <el-button type="primary" tag="a" :href="addHref" target="_blank" class="add-page-btn">
          添加页面
        </el-button>
      </div>
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column prop="name" label="页面名称" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row">{{ row.name || "暂无模板昵称" }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
        <el-table-column prop="updateTime" label="修改时间" width="180" align="center" />
        <el-table-column
          v-if="searchForm.pageType !== 'SPECIAL'"
          label="状态"
          width="120"
          align="center"
        >
          <template #default="{ row }">
            <el-switch
              v-if="row"
              v-model="row.pageShow"
              inline-prompt
              active-text="开"
              inactive-text="关"
              :before-change="() => beforeRelease(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="right" fixed="right">
          <template #default="{ row }">
            <template v-if="row">
              <a class="link-text" @click="Template(row)">编辑</a>
              <span class="op-split">|</span>
              <a class="link-text" :href="decorateHref(row)" target="_blank">装修</a>
              <span class="op-split">|</span>
              <a class="link-text" @click="confirmDel(row.id)">删除</a>
            </template>
          </template>
        </el-table-column>
      </el-table>
      <div class="mt_10" style="display: flex; justify-content: flex-end">
        <el-pagination
          v-model:current-page="searchForm.pageNumber"
          v-model:page-size="searchForm.pageSize"
          :total="total"
          :page-sizes="[20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          size="small"
          background
          @current-change="changePageNum"
          @size-change="changePageSize"
        />
      </div>
    </el-card>
    <el-dialog
      v-model="showModal"
      title="模板设置"
      width="600px"
      :close-on-click-modal="false"
      append-to-body
      destroy-on-close
    >
      <el-form ref="formRef" :model="formData" label-width="80px">
        <el-form-item label="模板名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入模板名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showModal = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="newTemplate">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import * as API_floor from "@/api/other";
import { Message, Modal } from "@/utils/message";

defineOptions({ name: "floor-list" });

const router = useRouter();

const showModal = ref(false);

const total = ref(0);
/** Element Plus 表单实例 */
interface FormInstanceLike {
  validate: (callback: (valid: boolean) => void) => void;
}

/** 楼层模板表单 */
interface FloorForm {
  id?: string | number;
  status?: boolean;
  name: string;
  pageShow?: string | boolean;
  /** 绑在 el-tabs 上，TabPaneName = string | number */
  pageType?: string | number;
  pageClientType?: string;
  [key: string]: unknown;
}

/** 楼层模板行 */
interface FloorRow {
  id?: string | number;
  name?: string;
  pageShow?: string | boolean;
  /** 绑在 el-tabs 上，TabPaneName = string | number */
  pageType?: string | number;
  [key: string]: unknown;
}

const formData = ref<FloorForm>({
  status: false,
  name: "",
});

const searchForm = reactive({
  pageNumber: 1,
  pageSize: 20,
  sort: "createTime",
  order: "desc",
  pageType: "INDEX",
  pageClientType: "PC",
});

const loading = ref(false);

const pageTypes = ref([
  { type: "INDEX", title: "首页" },
  { type: "SPECIAL", title: "专题" },
]);

const list = ref<FloorRow[]>([]);

// formRef：模板 ref 改名避免与顶层变量互相覆盖
const formRef = ref<FormInstanceLike | null>(null);

onMounted(() => {
  getTemplateList();
});

function newTemplate(): void {
  const elForm = formRef.value;
  if (!elForm) return;
  elForm.validate((valid: boolean) => {
    if (valid) {
      const data: FloorForm = { ...formData.value };
      data.pageShow = data.status ? "OPEN" : "CLOSE";
      data.status = undefined;
      data.pageType = searchForm.pageType;
      data.pageClientType = "PC";
      if (data.id) {
        API_floor.updateHome(String(data.id), data).then(() => {
          Message.success("编辑模板成功");
          showModal.value = false;
          getTemplateList();
        });
      } else {
        API_floor.setHomeSetup(data).then(() => {
          Message.success("新建模板成功");
          showModal.value = false;
          getTemplateList();
        });
      }
    } else {
      loading.value = false;
    }
  });
}

function handleTabChange(type?: string): void {
  searchForm.pageNumber = 1;
  searchForm.pageType = type ?? "INDEX";
  getTemplateList();
}

const addHref = computed(
  () =>
    router.resolve({
      name: "renovation",
      query: { pageType: searchForm.pageType },
    }).href,
);

function decorateHref(val: FloorRow): string {
  const data = {
    id: String(val.id ?? ""),
    pageShow: String(val.pageShow ?? ""),
    pageType: searchForm.pageType,
  };
  return router.resolve({
    name: "renovation",
    query: data,
  }).href;
}

function Template(item: FloorRow): void {
  item.status = Boolean(item.pageShow);
  formData.value = { ...item, name: String(item.name ?? "") };
  showModal.value = true;
}

function changePageNum(val: number): void {
  searchForm.pageNumber = val;
  getTemplateList();
}

function changePageSize(val: number): void {
  searchForm.pageNumber = 1;
  searchForm.pageSize = val;
  getTemplateList();
}

function getTemplateList(): void {
  loading.value = true;
  API_floor.getHomeList(searchForm).then((res) => {
    loading.value = false;
    if (res.success) {
      const page = res.result as unknown as { records?: FloorRow[]; total?: number } | undefined;
      total.value = page?.total ?? 0;
      list.value = page?.records ?? [];
      list.value.forEach((e) => {
        if (e.pageShow === "OPEN") {
          e.pageShow = true;
        } else {
          e.pageShow = false;
        }
      });
    }
  });
}

function beforeRelease(row: FloorRow): boolean | Promise<boolean> {
  if (row.pageShow) {
    Message.warning(
      total.value === 1 ? "当前为唯一页面，无法关闭" : "请直接开启其他页面，当前页面会自动关闭",
    );
    return false;
  }
  return new Promise((resolve, reject) => {
    API_floor.releasePageHome(String(row.id ?? ""))
      .then((res) => {
        if (res && res.success) {
          Message.success("发布模板成功");
          resolve(true);
          getTemplateList();
        } else {
          reject(new Error("release failed"));
        }
      })
      .catch(() => {
        reject(new Error("release failed"));
      });
  });
}

function confirmDel(id: string | number): void {
  Modal.confirm({
    title: "提示",
    content: "删除此模板？",
    onOk: () => delTemplate(id),
  });
}

function delTemplate(id: string | number): void {
  API_floor.removePageHome(id).then((res) => {
    if (res.success) {
      Message.success("删除模板成功");
      getTemplateList();
    }
  });
}
</script>

<style lang="scss" scoped>
.page-type-tabs {
  margin-bottom: 16px;
}
.add-page-btn {
  text-decoration: none;
}
</style>
