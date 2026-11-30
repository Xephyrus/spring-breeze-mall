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
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column prop="name" label="页面名称" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row">{{ row.name || "暂无模板昵称" }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
        <el-table-column prop="updateTime" label="修改时间" width="180" align="center" />
        <el-table-column label="状态" width="120" align="center">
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
        <el-table-column label="操作" width="150" align="right" fixed="right">
          <template #default="{ row }">
            <template v-if="row">
              <a class="link-text" :href="editHref(row)" target="_blank">修改</a>
              <span class="op-split">|</span>
              <a class="link-text" @click="confirmDel(row)">删除</a>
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
          @current-change="loadList"
          @size-change="changePageSize"
        />
      </div>
    </el-card>
  </div>
</template>
<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { Message, Modal } from "@/utils/message";
import * as API_Other from "@/api/other";
import { useTable } from "@/utils/use-table";

const router = useRouter();

const pageTypes = ref([
  { type: "INDEX", title: "首页" },
  { type: "SPECIAL", title: "专题" },
]);

const {
  loading,
  data: list,
  total,
  searchForm,
  getDataList: loadList,
} = useTable(API_Other.getHomeList, {
  pageSize: 20,
  sort: "createTime",
  order: "desc",
  immediate: false,
  form: {
    pageType: "INDEX",
    pageClientType: "H5",
  },
  resolve: (res) => {
    if (!res?.result) return null;
    (res.result.records || []).forEach((item) => {
      item.pageShow = item.pageShow === "OPEN" || item.pageShow === true;
    });
    return {
      records: res.result.records || [],
      total: res.result.total ?? 0,
    };
  },
});

onMounted(() => {
  loadList();
});

function handleTabChange(val) {
  if (val === "ALERT") {
    router.push({
      path: "/floor-list/main",
      query: { pagetype: val },
    });
    return;
  }
  if (val === "OPEN_SCREEN_ANIMATION") {
    router.push({
      path: "/floor-list/main",
      query: { pagetype: val },
    });
    return;
  }
  searchForm.pageNumber = 1;
  searchForm.pageType = val;
  loadList();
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
    API_Other.releasePageHome(row.id).then((res) => {
      if (res && res.success) {
        Message.success("发布成功");
        resolve(true);
        loadList();
      } else {
        reject(new Error("release failed"));
      }
    }).catch(() => {
      reject(new Error("release failed"));
    });
  });
}

const addHref = computed(
  () =>
    router.resolve({
      path: "/floor-list/main",
      query: { pagetype: searchForm.pageType, mode: "add" },
    }).href
);

function editHref(val) {
  const { href } = router.resolve({
    path: "/floor-list/main",
    query: {
      id: val.id,
      name: val.name,
      type: val.pageShow,
      pagetype: searchForm.pageType,
    },
  });
  return href;
}

function changePageSize() {
  searchForm.pageNumber = 1;
  loadList();
}

function confirmDel(row) {
  Modal.confirm({
    title: "提示",
    content: "删除此模板？",
    onOk: () => handleDel(row),
  });
}

function handleDel(val) {
  loading.value = true;
  API_Other.removePageHome(val.id).then((res) => {
    loading.value = false;
    if (res.result) {
      loadList();
      Message.success("删除成功");
    }
  });
}
</script>
<style scoped lang="scss">
.page-type-tabs {
  margin-bottom: 16px;
}
.add-page-btn {
  text-decoration: none;
}
</style>
