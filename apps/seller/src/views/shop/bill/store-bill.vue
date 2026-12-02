<template>
  <div class="search">
    <el-card>
      <el-form
        ref="searchFormRef"
        :model="searchForm"
        inline
        label-width="70px"
        class="search-form"
        @keyup.enter="handleSearch"
      >
        <el-form-item label="开始时间" prop="startDate">
          <el-date-picker
            v-model="searchForm.startDate"
            type="date"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择"
            clearable
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endDate">
          <el-date-picker
            v-model="searchForm.endDate"
            type="date"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择"
            clearable
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="search-btn" @click="handleSearch">搜索</el-button>
          <el-button class="search-btn" @click="handleReset">重置</el-button>
          <el-button class="search-btn" @click="handleExport">导出列表</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <div class="bill-tab">
        <el-tabs v-model="currentStatus" @tab-click="onStatusTabClick">
          <el-tab-pane
            v-for="(item, index) in billStatusTabs"
            :key="index"
            :label="item.title"
            :name="item.value"
          />
        </el-tabs>
      </div>

      <el-table
        v-loading="loading"
        border
        :data="data"
        ref="table"
        class="mt_10"
        style="width: 100%"
      >
        <el-table-column prop="sn" label="账单号" min-width="250" show-overflow-tooltip />
        <el-table-column prop="createTime" label="生成时间" min-width="120" />
        <el-table-column label="结算时间段" width="200" show-overflow-tooltip>
          <template #default="{ row }">{{ row.startTime }}~{{ row.endTime }}</template>
        </el-table-column>
        <el-table-column label="结算金额" min-width="100">
          <template #default="{ row }">
            <priceColorScheme :value="row.billPrice" :color="mainColor" />
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.billStatus === 'OUT'" type="primary">已出账</el-tag>
            <el-tag v-else-if="row.billStatus === 'CHECK'" type="info">已对账</el-tag>
            <el-tag v-else type="success">已付款</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="right" fixed="right" width="100">
          <template #default="{ row }">
            <a class="link-text" @click="detail(row)">查看</a>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt_10" style="display: flex; justify-content: flex-end">
        <el-pagination
          v-model:current-page="searchForm.pageNumber"
          v-model:page-size="searchForm.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          size="small"
          @current-change="changePage"
          @size-change="changePageSize"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { onBeforeRouteLeave, useRoute } from "vue-router";
import * as API_Shop from "@/api/shops";
import * as API_Finance from "@/api/finance";
import { downloadBlob } from "@/utils/download-blob";
import { customRouterPush } from "@/utils/filters";

import config from "@/config";

const mainColor = config.mainColor;
defineOptions({ name: "store-bill" });

const route = useRoute();

const searchFormRef = ref(null);

/** 账单行 */
interface BillRow {
  id?: string | number;
  billSn?: string;
  billStatus?: string;
  storeName?: string;
  billPrice?: number | string;
  createTime?: string;
  [key: string]: unknown;
}

/** 账单查询表单 */
interface BillQuery {
  pageNumber: number;
  pageSize: number;
  sort: string;
  order: string;
  startDate: string | Date;
  endDate: string | Date;
  billStatus?: string;
  [key: string]: unknown;
}

const loading = ref(true);

const searchForm = ref<BillQuery>({
  pageNumber: 1,
  pageSize: 10,
  sort: "createTime",
  order: "desc",
  startDate: "",
  endDate: "",
});

const data = ref<BillRow[]>([]);

const total = ref(0);

const currentStatus = ref<string | number>("ALL");

const billStatusTabs = computed(() => {
  return [
    { title: "全部", value: "ALL" },
    { title: "已出账", value: "OUT" },
    { title: "已对账", value: "CHECK" },
    { title: "已完成", value: "COMPLETE" },
  ];
});

function onStatusTabClick(tab: { paneName?: string | number }): void {
  billStatusClick(String(tab.paneName ?? "ALL"));
}

function billStatusClick(name?: string | null): void {
  if (name === "ALL" || !name) {
    searchForm.value.billStatus = undefined;
    currentStatus.value = "ALL";
  } else {
    searchForm.value.billStatus = name;
    currentStatus.value = name;
  }
  searchForm.value.pageNumber = 1;
  getDataList();
}

function init(): void {
  getDataList();
}

function changePage(): void {
  getDataList();
}

function changePageSize(): void {
  searchForm.value.pageNumber = 1;
  getDataList();
}

function handleSearch(): void {
  searchForm.value.pageNumber = 1;
  searchForm.value.pageSize = 10;
  getDataList();
}

function handleReset(): void {
  const { billStatus } = searchForm.value;
  searchForm.value = {
    pageNumber: 1,
    pageSize: 10,
    sort: "createTime",
    order: "desc",
    startDate: "",
    endDate: "",
  };
  if (currentStatus.value !== "ALL") {
    searchForm.value.billStatus = billStatus;
  }
  getDataList();
}

function getDataList(): void {
  loading.value = true;
  API_Shop.getBillPage(searchForm.value).then((res) => {
    loading.value = false;
    if (res.success) {
      const page = res.result as unknown as { records?: BillRow[]; total?: number } | undefined;
      data.value = page?.records ?? [];
      total.value = page?.total ?? 0;
    }
  });
}

function detail(v: BillRow): void {
  customRouterPush({
    name: "bill-detail",
    query: { id: String(v.id ?? "") },
  });
}

function handleExport(): void {
  const params = { ...searchForm.value };
  API_Finance.exportBillList(params).then((blob) => {
    downloadBlob(blob, "结算单列表.xlsx");
  });
}

onMounted(() => {
  const raw = route.query.billStatus;
  const billStatus = Array.isArray(raw) ? String(raw[0] ?? "") : String(raw ?? "");
  if (billStatus) {
    currentStatus.value = billStatus;
    searchForm.value.billStatus = billStatus;
  }
  init();
});

onBeforeRouteLeave((_to, from) => {
  from.meta.keepAlive = false;
});
</script>

<style lang="scss" scoped>
@import "@spring-breeze/shared/styles/list-search.scss";
.search > .el-card + .el-card {
  margin-top: 16px;
}
.bill-tab {
  :deep(.el-tabs__item) {
    font-size: 14px;
  }
}
.link-text {
  color: #409eff;
  cursor: pointer;
  text-decoration: none;
}
</style>
