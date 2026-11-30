<template>
  <div class="search">
    <el-card shadow="never">
      <el-tabs v-model="searchForm.pageType" class="page-type-tabs" @tab-change="handleTabChange">
        <el-tab-pane
          v-for="typeItem in pageTypes"
          :key="typeItem.type"
          :name="typeItem.type"
          :label="typeItem.title"
        />
      </el-tabs>
      <div class="operation mb_10">
        <el-button type="primary" tag="a" :href="addHref" target="_blank" class="add-page-btn">添加页面</el-button>
      </div>
      <el-table v-loading="loading" :data="data" style="width: 100%">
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
        <TablePager
          v-model:page="searchForm.pageNumber"
          v-model:size="searchForm.pageSize"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="getDataList"
          @size-change="() => { searchForm.pageNumber = 1; getDataList(); }"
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
import { computed, ref } from "vue";
import { useRouter } from "vue-router";
import * as API_floor from "@/api/other";
import { Message, Modal } from "@/utils/message";
import { useTable } from "@/utils/use-table";

defineOptions({ name: "floor-list" });

const router = useRouter();

const showModal = ref(false);
const formData = ref({
  status: false,
  name: "",
});
const pageTypes = ref([
  { type: "INDEX", title: "首页" },
  { type: "SPECIAL", title: "专题" },
]);

const { loading, data, total, searchForm, getDataList } = useTable(API_floor.getHomeList, {
  pageSize: 20,
  sort: "createTime",
  order: "desc",
  form: {
    pageType: "INDEX",
    pageClientType: "PC",
  },
  onSuccess: (_res, parsed) => {
    parsed.records.forEach((e) => {
      e.pageShow = e.pageShow === "OPEN" || e.pageShow === true;
    });
  },
});

// formRef：模板 ref 改名避免与顶层变量互相覆盖
const formRef = ref(null);

function newTemplate() {
  formRef.value.validate((valid) => {
    if (valid) {
      const payload = formData.value;
      payload.pageShow = payload.status ? "OPEN" : "CLOSE";
      delete payload.status;
      payload.pageType = searchForm.pageType;
      payload.pageClientType = "PC";
      if (payload.id) {
        API_floor.updateHome(payload.id, payload).then(() => {
          Message.success("编辑模板成功");
          showModal.value = false;
          getDataList();
        });
      } else {
        API_floor.setHomeSetup(payload).then(() => {
          Message.success("新建模板成功");
          showModal.value = false;
          getDataList();
        });
      }
    } else {
      loading.value = false;
    }
  });
}

function handleTabChange(type) {
  searchForm.pageNumber = 1;
  searchForm.pageType = type;
  getDataList();
}

const addHref = computed(
  () =>
    router.resolve({
      name: "renovation",
      query: { pageType: searchForm.pageType },
    }).href
);

function decorateHref(val) {
  const data = { id: val.id, pageShow: val.pageShow, pageType: searchForm.pageType };
  return router.resolve({
    name: "renovation",
    query: data,
  }).href;
}


function Template(item) {
  item.status = item.pageShow;
  formData.value = { ...item };
  showModal.value = true;
}


function beforeRelease(row) {
  if (row.pageShow) {
    Message.warning(
      total.value === 1
        ? "当前为唯一页面，无法关闭"
        : "请直接开启其他页面，当前页面会自动关闭"
    );
    return false;
  }
  return new Promise((resolve, reject) => {
    API_floor.releasePageHome(row.id).then((res) => {
      if (res && res.success) {
        Message.success("发布模板成功");
        resolve(true);
        getDataList();
      } else {
        reject(new Error("release failed"));
      }
    }).catch(() => {
      reject(new Error("release failed"));
    });
  });
}
function confirmDel(id) {
  Modal.confirm({
    title: "提示",
    content: "删除此模板？",
    onOk: () => delTemplate(id),
  });
}
function delTemplate(id) {
  API_floor.removePageHome(id).then((res) => {
    if (res.success) {
      Message.success("删除模板成功");
      getDataList();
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
