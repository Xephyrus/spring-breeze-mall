<template>
  <div class="search">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ pageTitle }}</span>
          <el-button @click="goBack">返回列表</el-button>
        </div>
      </template>

      <template v-if="!readonly">
        <el-form label-width="100px">
          <el-form-item label="采购单" required>
            <el-select
              v-model="form.procurementOrderId"
              filterable
              placeholder="请选择待入库采购单"
              style="width: 400px"
              @change="onOrderChange"
            >
              <el-option
                v-for="item in orderOptions"
                :key="item.id"
                :label="`${item.orderSn}（${procurementStatusText(item.status)}）`"
                :value="item.id ?? item.orderSn ?? ''"
              />
            </el-select>
            <el-button class="ml_10" @click="loadPendingOrders">刷新</el-button>
          </el-form-item>
          <el-form-item label="入库凭证">
            <upload-pic-thumb v-model="form.certificateImages" :limit="5" />
          </el-form-item>
        </el-form>

        <el-table :data="items" border class="item-table" style="width: 100%">
          <el-table-column
            prop="goodsName"
            label="商品名称"
            class-name="goods-name-col"
            width="200"
          >
            <template #default="{ row }">{{ row.goodsName }}</template>
          </el-table-column>
          <el-table-column prop="skuId" label="SKU ID" class-name="sku-id-col" width="200">
            <template #default="{ row }">{{ row.skuId }}</template>
          </el-table-column>
          <el-table-column label="采购数量" width="90" align="center">
            <template #default="{ row }">{{ row.quantity }}</template>
          </el-table-column>
          <el-table-column label="已入库" width="80" align="center">
            <template #default="{ row }">{{ row.receivedQuantity || 0 }}</template>
          </el-table-column>
          <el-table-column label="剩余可入" width="90" align="center">
            <template #default="{ row }">{{ remainQty(row) }}</template>
          </el-table-column>
          <el-table-column label="本次入库" width="110" align="center">
            <template #default="{ row }">
              <el-input
                v-model="row.inboundQuantity"
                class="cell-input"
                @blur="onInboundQtyBlur(row)"
              />
            </template>
          </el-table-column>
        </el-table>

        <div class="footer-actions mt_20">
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
            确认入库
          </el-button>
        </div>
      </template>

      <template v-else>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="入库单号">{{ detail.inboundSn }}</el-descriptions-item>
          <el-descriptions-item label="采购单ID">
            {{ detail.procurementOrderId }}
          </el-descriptions-item>
          <el-descriptions-item label="本次入库数量">
            {{ totalInboundQuantity }}
          </el-descriptions-item>
          <el-descriptions-item label="入库成本">
            ￥{{ formatMoney(detail.totalCost) }}
          </el-descriptions-item>
          <el-descriptions-item label="操作人">{{ detail.operatorName }}</el-descriptions-item>
          <el-descriptions-item label="入库时间">{{ detail.inboundTime }}</el-descriptions-item>
        </el-descriptions>
        <el-form label-width="100px" class="mt_10">
          <el-form-item label="入库凭证">
            <upload-pic-thumb
              v-if="certificateImageList.length"
              v-model="certificateImageList"
              :limit="5"
              :disable="true"
              :remove="false"
              :is-view="true"
            />
            <span v-else class="empty-text">暂无凭证</span>
          </el-form-item>
        </el-form>
        <el-table :data="inboundItems" border class="mt_10 item-table" style="width: 100%">
          <el-table-column
            prop="goodsName"
            label="商品名称"
            class-name="goods-name-col"
            width="200"
          >
            <template #default="{ row }">{{ row.goodsName }}</template>
          </el-table-column>
          <el-table-column prop="skuId" label="SKU ID" class-name="sku-id-col" width="200">
            <template #default="{ row }">{{ row.skuId }}</template>
          </el-table-column>
          <el-table-column prop="inboundQuantity" label="本次入库" width="90" align="center" />
        </el-table>
      </template>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { useRoute } from "vue-router";
import uploadPicThumb from "@/views/my-components/breeze/upload-pic-thumb.vue";
import {
  getProcurementOrderPage,
  getProcurementOrderDetail,
  createProcurementInbound,
  getProcurementInboundDetail,
  getProcurementInboundItems,
} from "@/api/procurement";
import { procurementStatusText, formatMoney } from "@/constants/procurement";
import { Message } from "@/utils/message";
import { customRouterPush } from "@/utils/filters";

defineOptions({ name: "procurement-inbound-operation" });

const route = useRoute();

const readonly = ref(false);

const submitLoading = ref(false);
/** 可入库的采购单 */
interface PurchaseOrderOption {
  id?: string | number;
  orderSn?: string;
  status?: string;
  [key: string]: unknown;
}

/** 采购单明细行（入库时逐行填数量） */
interface InboundItemRow {
  id?: string | number;
  procurementOrderItemId?: string | number;
  goodsId?: string | number;
  skuId?: string | number;
  goodsName?: string;
  quantity?: number;
  receivedQuantity?: number;
  inboundQuantity?: number;
  [key: string]: unknown;
}

/** 入库单详情 */
interface InboundDetail {
  id?: string | number;
  inboundSn?: string;
  procurementOrderId?: string | number;
  totalCost?: number | string;
  operatorName?: string;
  inboundTime?: string;
  certificateImages?: string | string[];
  [key: string]: unknown;
}

const form = reactive<{
  procurementOrderId: string;
  certificateImages: string[];
}>({
  procurementOrderId: "",
  certificateImages: [],
});

const orderOptions = ref<PurchaseOrderOption[]>([]);

const items = ref<InboundItemRow[]>([]);

const detail = ref<InboundDetail>({});

const inboundItems = ref<InboundItemRow[]>([]);

const certificateImageList = ref<string[]>([]);

const pageTitle = computed(() => (readonly.value ? "入库单详情" : "新建入库单"));

const totalInboundQuantity = computed(() =>
  (inboundItems.value || []).reduce((sum, item) => sum + (Number(item.inboundQuantity) || 0), 0),
);

onMounted(() => {
  readonly.value = route.query.readonly === "1";
  const id = queryValue(route.query.id);
  const orderId = queryValue(route.query.procurementOrderId);
  if (id) {
    loadInboundDetail(id);
  } else {
    loadPendingOrders();
    if (orderId) {
      form.procurementOrderId = orderId;
      onOrderChange(orderId);
    }
  }
});

/** 路由 query 统一成字符串（可能是数组） */
function queryValue(raw: unknown): string {
  return Array.isArray(raw) ? String(raw[0] ?? "") : String(raw ?? "");
}

function remainQty(row: InboundItemRow): number {
  return (row.quantity || 0) - (row.receivedQuantity || 0);
}

function onInboundQtyBlur(row: InboundItemRow): void {
  const max = remainQty(row);
  const val = parseInt(String(row.inboundQuantity ?? ""), 10);
  if (Number.isNaN(val) || val < 0) {
    row.inboundQuantity = 0;
  } else if (val > max) {
    row.inboundQuantity = max;
  } else {
    row.inboundQuantity = val;
  }
}

function loadPendingOrders() {
  getProcurementOrderPage({
    pageNumber: 1,
    pageSize: 100,
    status: "",
  }).then((res) => {
    if (res.success) {
      const page = res.result as unknown as { records?: PurchaseOrderOption[] } | undefined;
      orderOptions.value = (page?.records ?? []).filter((order) =>
        ["PENDING_INBOUND", "PARTIAL_INBOUND"].includes(String(order.status ?? "")),
      );
    }
  });
}

function onOrderChange(orderId: string | number): void {
  if (!orderId) {
    items.value = [];
    return;
  }
  getProcurementOrderDetail(orderId).then((res) => {
    if (res.success && res.result) {
      const detailData = res.result as unknown as { items?: InboundItemRow[] };
      items.value = (detailData.items ?? [])
        .filter((item) => remainQty(item) > 0)
        .map((item) => ({
          ...item,
          procurementOrderItemId: item.id,
          inboundQuantity: remainQty(item),
        }));
    }
  });
}

function loadInboundDetail(id: string | number): void {
  getProcurementInboundDetail(id).then((res) => {
    if (res.success) {
      detail.value = (res.result ?? {}) as unknown as InboundDetail;
      certificateImageList.value = parseCertificateImages(detail.value.certificateImages);
    }
  });
  getProcurementInboundItems(id).then((res) => {
    if (res.success) {
      inboundItems.value = (res.result ?? []) as unknown as InboundItemRow[];
    }
  });
}

function parseCertificateImages(val?: string | string[] | null): string[] {
  if (!val) return [];
  if (Array.isArray(val)) return val.filter(Boolean);
  return String(val)
    .split(",")
    .map((s) => s.trim())
    .filter(Boolean);
}

function handleSubmit(): void {
  if (!form.procurementOrderId) {
    Message.warning("请选择采购单");
    return;
  }
  const validItems = items.value.filter((item) => Number(item.inboundQuantity ?? 0) > 0);
  if (!validItems.length) {
    Message.warning("请填写本次入库数量");
    return;
  }
  submitLoading.value = true;
  createProcurementInbound({
    procurementOrderId: form.procurementOrderId,
    certificateImages: Array.isArray(form.certificateImages)
      ? form.certificateImages.join(",")
      : form.certificateImages || "",
    items: validItems.map((item) => ({
      procurementOrderItemId: item.procurementOrderItemId || item.id,
      goodsId: item.goodsId,
      skuId: item.skuId,
      goodsName: item.goodsName,
      inboundQuantity: item.inboundQuantity,
    })),
  })
    .then((res) => {
      if (res.success) {
        Message.success("入库成功");
        goBack();
      }
    })
    .finally(() => {
      submitLoading.value = false;
    });
}

function goBack() {
  customRouterPush({ name: "procurement-inbound-list" });
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.ml_10 {
  margin-left: 10px;
}
.footer-actions {
  margin-top: 20px;
}
.item-table :deep(.cell-input) {
  width: 100%;
}
.item-table :deep(.cell-input .el-input__wrapper) {
  padding-left: 8px;
  padding-right: 8px;
}
.item-table :deep(.sku-id-col .cell) {
  white-space: normal;
  word-break: break-all;
  line-height: 1.4;
}
.item-table :deep(.goods-name-col .cell) {
  white-space: normal;
  word-break: break-all;
  line-height: 1.4;
}
.empty-text {
  color: #909399;
}
</style>
