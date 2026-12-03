<template>
  <div class="search">
    <el-card>
      <el-form inline>
        <el-form-item label="日期范围">
          <el-date-picker v-model="dateRange" type="daterange" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button @click="handleExport">导出</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card class="mt_10">
      <el-table v-loading="loading" border :data="data">
        <el-table-column prop="period" label="日期" width="120" />
        <el-table-column prop="paymentName" label="支付方式" width="140">
          <template #default="{ row }">
            {{ formatPaymentName(row.paymentName) }}
          </template>
        </el-table-column>
        <el-table-column prop="payCount" label="支付笔数" width="100" />
        <el-table-column prop="payAmount" label="支付金额" width="120" />
        <el-table-column prop="refundCount" label="退款笔数" width="100" />
        <el-table-column prop="refundAmount" label="退款金额" width="120" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import * as API_Finance from "@/api/finance";
import { downloadBlob } from "@/utils/download-blob";

defineOptions({ name: "finance-payment-method" });

type PaymentRow = {
  period?: string;
  paymentName?: string;
  payCount?: number | string;
  payAmount?: number | string;
  refundCount?: number | string;
  refundAmount?: number | string;
};

const loading = ref(false);

const dateRange = ref<string[]>([]);

const data = ref<PaymentRow[]>([]);

const paymentNameMap: Record<string, string> = {
  WECHAT: "微信支付",
  ALIPAY: "支付宝",
  WALLET: "余额支付",
  BANK_TRANSFER: "线下转账",
};

function formatPaymentName(name: string | undefined) {
  return paymentNameMap[name ?? ""] || name || "-";
}

onMounted(() => {
  loadData();
});

function buildParams() {
  const p: Record<string, string> = {};
  if (dateRange.value?.length === 2) {
    p.startDate = dateRange.value[0];
    p.endDate = dateRange.value[1];
  }
  return p;
}

function loadData() {
  loading.value = true;
  API_Finance.getPaymentMethodReport(buildParams()).then((res) => {
    loading.value = false;
    if (res.success) data.value = res.result || [];
  });
}

function handleReset() {
  dateRange.value = [];
  loadData();
}

function handleExport() {
  API_Finance.exportPaymentMethodReport(buildParams()).then((res) => {
    downloadBlob(res as unknown as Blob, "支付方式汇总.xlsx");
  });
}
</script>
