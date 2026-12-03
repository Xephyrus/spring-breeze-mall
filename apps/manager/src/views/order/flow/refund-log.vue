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
        <el-form-item label="订单号" prop="orderSn">
          <el-input
            v-model="searchForm.orderSn"
            placeholder="订单/交易号"
            clearable
          />
        </el-form-item>
        <el-form-item label="退款状态">
          <el-select
            v-model="searchForm.isRefund"
            placeholder="请选择"
            clearable
          >
            <el-option label="未退款" value="false" />
            <el-option label="已退款" value="true" />
          </el-select>
        </el-form-item>
        <el-form-item label="退款时间">
          <el-date-picker
            v-model="selectDate"
            type="daterange"
            clearable
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            @update:model-value="selectDateRange"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="search-btn" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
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
        <el-table-column
          prop="afterSaleNo"
          label="售后单号"
          min-width="150"
          show-overflow-tooltip
        />
        <el-table-column prop="orderSn" label="订单号" min-width="150" show-overflow-tooltip />
        <el-table-column
          prop="paymentReceivableNo"
          label="第三方付款流水"
          min-width="150"
          show-overflow-tooltip
        />
        <el-table-column
          prop="receivableNo"
          label="第三方退款流水"
          min-width="130"
          show-overflow-tooltip
        />
        <el-table-column label="退款金额" min-width="120">
          <template #default="{ row }">
            <span v-if="row" :style="{ color: $mainColor }">
              {{ unitPrice(row.totalAmount, "￥") }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" min-width="120" show-overflow-tooltip />
        <el-table-column label="退款状态" width="200" align="center">
          <template #default="{ row }">
            <template v-if="row">
              <el-tag v-if="row.isRefund" type="success">已退款</el-tag>
              <div v-else>
                <el-tag v-if="!row.errorMessage" type="danger">未退款</el-tag>
                <el-tooltip v-else placement="left">
                  <template #content>
                    <div v-if="row.paymentName == 'WECHAT'" style="white-space: normal">
                      {{ row.errorMessage ? JSON.parse(row.errorMessage).message : "" }}
                    </div>
                    <div v-if="row.paymentName == 'ALIPAY'" style="white-space: normal">
                      {{ row.errorMessage || "" }}
                    </div>
                  </template>
                  <el-tag type="danger">未退款</el-tag>
                </el-tooltip>
              </div>
            </template>
          </template>
        </el-table-column>
      </el-table>
      <div class="mt_10 page-row">
        <TablePager
          v-model:page="searchForm.pageNumber"
          v-model:size="searchForm.pageSize"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="[20, 50, 100]"
          @current-change="changePage"
          @size-change="changePageSize"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import type { FormRefLike } from "@/types/el-refs";
import { onMounted, ref } from "vue";
import { useTable } from "@/utils/use-table";
import * as API_Order from "@/api/order";
import { unitPrice } from "@/utils/filters";

defineOptions({ name: "refundLog" });

const searchFormRef = ref<FormRefLike | null>(null);

const selectDate = ref<string[] | null>(null);
const { loading, data, total, searchForm, getDataList, resetSearch } = useTable(
  API_Order.refundLog,
  {
    pageSize: 20,
    immediate: false,
    form: {
      sort: "createTime",
      order: "desc",
      startDate: "",
      endDate: "",
      orderSn: "",
      isRefund: "",
    },
  },
);

function init() {
  getDataList();
}

function changePage(v: number) {
  searchForm.pageNumber = v;
  getDataList();
}

function changePageSize(v: number) {
  searchForm.pageNumber = 1;
  searchForm.pageSize = v;
  getDataList();
}

function handleSearch() {
  searchForm.pageNumber = 1;
  searchForm.pageSize = 20;
  getDataList();
}

function handleReset() {
  selectDate.value = null;
  resetSearch();
}

function selectDateRange(v: [string, string] | []) {
  if (v && v[0] && v[1]) {
    searchForm.startDate = v[0];
    searchForm.endDate = v[1];
  } else {
    searchForm.startDate = "";
    searchForm.endDate = "";
  }
}

onMounted(() => {
  init();
});
</script>
