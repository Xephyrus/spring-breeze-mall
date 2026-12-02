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
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table
        ref="table"
        v-loading="loading"
        border
        :data="data"
        class="mt_10"
        style="width: 100%"
      >
        <el-table-column prop="sn" label="账单号" min-width="250" show-overflow-tooltip />
        <el-table-column prop="createTime" label="生成时间" min-width="120" />
        <el-table-column label="结算时间段" width="200">
          <template #default="{ row }">
            <span v-if="row">{{ row.startTime }}~{{ row.endTime }}</span>
          </template>
        </el-table-column>
        <el-table-column label="结算金额" min-width="100">
          <template #default="{ row }">
            <priceColorScheme v-if="row" :value="row.billPrice" :color="mainColor" />
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row" :type="billStatusTagType(row.billStatus)">
              {{ billStatusText(row.billStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="right" fixed="right">
          <template #default="{ row }">
            <a v-if="row" class="link-text" @click="detail(row)">查看</a>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt_10" style="display: flex; justify-content: flex-end">
        <el-pagination
          v-model:current-page="searchForm.pageNumber"
          v-model:page-size="searchForm.pageSize"
          :page-sizes="[20, 50, 100]"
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
import { onMounted, ref } from "vue";
import { onBeforeRouteLeave, useRouter } from "vue-router";
import * as API_Shop from "@/api/shops";

import config from "@/config";

const mainColor = config.mainColor;
defineOptions({ name: "account-statement-bill" });

const router = useRouter();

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
  pageSize: 20,
  sort: "createTime",
  order: "desc",
  startDate: "",
  endDate: "",
});

const data = ref<BillRow[]>([]);

const total = ref(0);

// searchFormRef：模板 ref 改名避免与顶层变量互相覆盖
const searchFormRef = ref(null);

onMounted(() => {
  init();
});

onBeforeRouteLeave((_to, from) => {
  from.meta.keepAlive = false;
});

function billStatusText(v?: string | null): string {
  const map: Record<string, string> = { OUT: "已出账", CHECK: "已对账", COMPLETE: "已付款" };
  if (!v) return "已付款";
  return map[v] || "已付款";
}

function billStatusTagType(
  v?: string | null,
): "primary" | "success" | "warning" | "info" | "danger" {
  const map: Record<string, "primary" | "success" | "warning" | "info" | "danger"> = {
    OUT: "primary",
    CHECK: "warning",
    COMPLETE: "success",
  };
  if (!v) return "success";
  return map[v] || "success";
}

function init(): void {
  getDataList();
}

function changePage(v: number): void {
  searchForm.value.pageNumber = v;
  getDataList();
}

function changePageSize(v: number): void {
  searchForm.value.pageNumber = 1;
  searchForm.value.pageSize = v;
  getDataList();
}

function handleSearch(): void {
  searchForm.value.pageNumber = 1;
  getDataList();
}

function handleReset(): void {
  searchForm.value = {
    pageNumber: 1,
    pageSize: 20,
    sort: "createTime",
    order: "desc",
    startDate: "",
    endDate: "",
  };
  getDataList();
}

function getDataList(): void {
  loading.value = true;
  searchForm.value.billStatus = "OUT";
  API_Shop.getBillPage(searchForm.value).then((res) => {
    loading.value = false;
    if (res.success) {
      const page = res.result as unknown as
        | { records?: BillRow[]; total?: number }
        | undefined;
      data.value = page?.records ?? [];
      total.value = page?.total ?? 0;
    }
  });
}

function detail(v: BillRow): void {
  router.push({
    name: "bill-detail",
    query: { id: String(v.id ?? "") },
  });
}
</script>
<style lang="scss" scoped>
@import "@spring-breeze/shared/styles/list-search.scss";
.link-text {
  color: #2d8cf0;
  cursor: pointer;
  text-decoration: none;
}
</style>
