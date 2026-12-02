<template>
  <div class="search">
    <el-card>
      <el-form
        ref="searchFormRef"
        :model="searchForm"
        inline
        label-width="80px"
        @keyup.enter="handleSearch"
      >
        <el-form-item label="工单编号" prop="workOrderSn">
          <el-input v-model="searchForm.workOrderSn" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="订单编号" prop="orderSn">
          <el-input v-model="searchForm.orderSn" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="预约类型" prop="serviceMode">
          <el-select v-model="searchForm.serviceMode" clearable style="width: 160px">
            <el-option label="到店" value="IN_STORE" />
            <el-option label="上门" value="ON_SITE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="mt_10">
      <el-tabs v-model="statusTab" @tab-click="onTabClick">
        <el-tab-pane
          v-for="item in statusTabs"
          :key="item.value"
          :label="tabLabel(item)"
          :name="item.value"
        />
      </el-tabs>
      <el-table v-loading="loading" :data="data" border class="mt_10" style="width: 100%">
        <el-table-column prop="workOrderSn" label="工单编号" min-width="180" />
        <el-table-column prop="orderSn" label="订单编号" min-width="180" />
        <el-table-column label="预约类型" width="100" align="center">
          <template #default="{ row }">{{ serviceModeText(row.serviceMode) }}</template>
        </el-table-column>
        <el-table-column prop="appointmentTime" label="预约时间" min-width="170" />
        <el-table-column prop="staffName" label="服务人员" min-width="110" />
        <el-table-column label="服务状态" width="110" align="center">
          <template #default="{ row }">{{ statusText(row.serviceStatus) }}</template>
        </el-table-column>
        <el-table-column align="right" label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.serviceStatus === 'PENDING_CLAIM'"
              link
              type="primary"
              @click="handleClaim(row)"
            >
              领取
            </el-button>
            <el-button
              v-if="row.serviceStatus === 'IN_SERVICE' && row.serviceMode === 'IN_STORE'"
              link
              type="primary"
              @click="handleEnd(row)"
            >
              结束服务
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="mt_10" style="display: flex; justify-content: flex-end">
        <TablePager
          v-model:page="searchForm.pageNumber"
          v-model:size="searchForm.pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRoute } from "vue-router";
import { useTable } from "@/utils/use-table";
import {
  getWorkOrderPage,
  getWorkOrderStatusCounts,
  claimWorkOrder,
  endWorkOrderService,
} from "@/api/appointment";
import { SERVICE_MODE_LABEL, WORK_ORDER_STATUS_LABEL } from "@/constants/appointment";
import { Message } from "@/utils/message";

defineOptions({ name: "appointmentWorkOrderList" });

const route = useRoute();

const searchFormRef = ref(null);

const statusTab = ref<string | number>("ALL");

const statusCounts = ref<Record<string, number>>({});

const statusTabs = ref<Array<{ value: string; label: string }>>([
  { value: "ALL", label: "全部" },
  { value: "PENDING_CLAIM", label: "待领取" },
  { value: "WAIT_VERIFY", label: "待核销" },
  { value: "IN_SERVICE", label: "服务中" },
  { value: "SERVICE_ENDED", label: "服务结束" },
  { value: "REFUNDED", label: "已退款" },
]);

const {
  loading,
  data,
  total,
  searchForm,
  getDataList: loadData,
  handleSearch,
  resetSearch,
} = useTable(getWorkOrderPage, {
  pageSize: 20,
  immediate: false,
  form: {
    serviceStatus: "",
    workOrderSn: "",
    orderSn: "",
    serviceMode: "",
  },
  onSuccess: () => {
    loadCounts();
  },
});

/** 路由 query 统一成字符串 */
function queryValue(raw: unknown): string {
  return Array.isArray(raw) ? String(raw[0] ?? "") : String(raw ?? "");
}

onMounted(() => {
  const tab = queryValue(route.query.tab);
  if (tab) {
    statusTab.value = tab;
    searchForm.serviceStatus = tab === "ALL" ? "" : tab;
  }
  loadCounts();
  loadData();
});

function serviceModeText(v?: string | null): string {
  if (!v) return "—";
  return (SERVICE_MODE_LABEL as Record<string, string>)[v] || v;
}

function statusText(v?: string | null): string {
  if (!v) return "—";
  return (WORK_ORDER_STATUS_LABEL as Record<string, string>)[v] || v;
}

function tabLabel(item: { label?: string; value?: string }): string {
  const label = item.label ?? "";
  const count = item.value ? statusCounts.value[item.value] : undefined;
  return count != null ? `${label}(${count})` : label;
}

function onTabClick(tab: { paneName?: string | number }): void {
  const paneName = String(tab.paneName ?? "ALL");
  statusTab.value = paneName;
  searchForm.serviceStatus = paneName === "ALL" ? "" : paneName;
  handleSearch();
}

function handleReset(): void {
  statusTab.value = "ALL";
  resetSearch();
}

function loadCounts(): void {
  getWorkOrderStatusCounts()
    .then((res) => {
      if (res.success && res.result) {
        statusCounts.value = (res.result ?? {}) as unknown as Record<string, number>;
      }
    })
    .catch(() => {});
}

function handleClaim(row: Record<string, unknown>): void {
  claimWorkOrder(String(row.id ?? "")).then((res) => {
    if (res.success) {
      Message.success("领取成功");
      loadData();
    }
  });
}

function handleEnd(row: Record<string, unknown>): void {
  endWorkOrderService(String(row.id ?? "")).then((res) => {
    if (res.success) {
      Message.success("已结束服务");
      loadData();
    }
  });
}
</script>
