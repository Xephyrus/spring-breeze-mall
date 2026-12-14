<!--
  ~ 商家端出库单详情/新建/编辑页面
  ~ @author Bulbasaur
  ~ @since 2026-11-12
  -->
<template>
  <div class="search stock-outbound-operation">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ pageTitle }}</span>
          <el-button @click="goBack">返回列表</el-button>
        </div>
      </template>

      <!-- 详情只读展示 -->
      <template v-if="readonly">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="出库单号">
            {{ detail.outboundSn || "-" }}
          </el-descriptions-item>
          <el-descriptions-item label="单据状态">
            <el-tag :type="statusTag(detail.status)">{{ statusText(detail.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="出库原因">
            {{ detail.reasonName || "-" }}
          </el-descriptions-item>
          <el-descriptions-item label="出库总数量">
            {{ detail.totalQuantity ?? "-" }}
          </el-descriptions-item>
          <el-descriptions-item label="制单人">{{ detail.createBy || "-" }}</el-descriptions-item>
          <el-descriptions-item label="制单时间">
            {{ detail.createTime || "-" }}
          </el-descriptions-item>
          <el-descriptions-item label="审核人">{{ detail.auditBy || "-" }}</el-descriptions-item>
          <el-descriptions-item label="审核时间">
            {{ detail.auditTime || "-" }}
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.auditRemark" label="审核备注" :span="2">
            <span :class="detail.status === 'REJECTED' ? 'text-danger' : ''">
              {{ detail.auditRemark }}
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">
            {{ detail.remark || "-" }}
          </el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">出库商品明细</el-divider>

        <el-table :data="items" border class="mt_10 item-table" style="width: 100%">
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column
            prop="goodsName"
            label="商品名称"
            min-width="200"
            show-overflow-tooltip
          />
          <el-table-column prop="skuId" label="SKU ID" class-name="sku-id-col" width="200" />
          <el-table-column prop="specs" label="规格" width="180" show-overflow-tooltip>
            <template #default="{ row }">{{ formatGoodsSpecs(row.specs) }}</template>
          </el-table-column>
          <el-table-column prop="quantity" label="出库数量" width="120" align="center" />
        </el-table>
      </template>

      <!-- 新建/编辑表单 -->
      <template v-else>
        <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
          <el-form-item label="出库原因" prop="reasonId">
            <el-select
              v-model="form.reasonId"
              placeholder="请选择出库原因"
              class="reason-select"
              @change="handleReasonChange"
            >
              <el-option
                v-for="item in reasonOptions"
                :key="item.id"
                :label="item.reason"
                :value="item.id ?? item.reason ?? ''"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input
              v-model="form.remark"
              type="textarea"
              :rows="2"
              maxlength="200"
              show-word-limit
              placeholder="请输入出库单备注"
              style="max-width: 600px"
            />
          </el-form-item>
        </el-form>

        <div class="operation padding-row">
          <el-button type="primary" @click="openSkuPicker">添加商品</el-button>
        </div>

        <el-table
          :data="items"
          border
          class="mt_10 item-table"
          style="width: 100%"
          empty-text="请点击上方按钮添加出库商品"
        >
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column
            prop="goodsName"
            label="商品名称"
            min-width="200"
            show-overflow-tooltip
          />
          <el-table-column prop="skuId" label="SKU ID" class-name="sku-id-col" width="170" />
          <el-table-column prop="specs" label="规格" width="160" show-overflow-tooltip>
            <template #default="{ row }">{{ formatGoodsSpecs(row.specs) }}</template>
          </el-table-column>
          <el-table-column label="出库数量" width="150" align="center">
            <template #default="{ row }">
              <el-input-number
                v-model="row.quantity"
                :min="1"
                :max="999999"
                :step="1"
                step-strictly
                :controls="false"
                class="cell-input"
              />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80" align="center" fixed="right">
            <template #default="{ $index }">
              <el-button link type="danger" @click="removeItem($index)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="summary mt_10">
          <span>
            出库品种数：
            <b>{{ items.length }}</b>
          </span>
          <span>
            合计出库数量：
            <b>{{ totalQuantity }}</b>
          </span>
        </div>

        <div class="footer-actions mt_20">
          <el-button type="primary" :loading="submitLoading" @click="handleSave">保存</el-button>
          <el-button @click="goBack">取消</el-button>
        </div>
      </template>
    </el-card>

    <!-- 商品 SKU 选择弹窗 -->
    <breezeDialog ref="breezeDialogRef" @selectedGoodsData="onGoodsSelected" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { formatGoodsSpecs } from "@/utils/goods-specs";
import breezeDialog from "@/views/breeze-dialog/index.vue";
import {
  createStockOutbound,
  getStockOutboundDetail,
  getStockReasonList,
  updateStockOutbound,
} from "@/api/stock";

defineOptions({ name: "stock-outbound-operation" });

const route = useRoute();

const router = useRouter();

/** Element Plus 表单实例 */
interface FormInstanceLike {
  validate: (
    callback: (valid: boolean, fields?: Record<string, unknown>) => void,
  ) => Promise<boolean> | void;
}

/** breezeDialog 组件实例 */
interface BreezeDialogInstance {
  goodsData: unknown[];
  open: (type: string) => void;
}

/** 出库单商品行 */
interface OutboundItemRow {
  goodsId?: string | number;
  skuId?: string | number;
  goodsName?: string;
  specs?: string;
  quantity?: number;
  unit?: string;
  remark?: string;
  [key: string]: unknown;
}

/** 出库单详情 */
interface OutboundDetail {
  id?: string | number;
  outboundSn?: string;
  status?: string;
  reasonId?: string | number;
  reasonName?: string;
  totalQuantity?: number;
  createBy?: string;
  createTime?: string;
  auditBy?: string;
  auditTime?: string;
  auditRemark?: string;
  remark?: string;
  items?: OutboundItemRow[];
  [key: string]: unknown;
}

/** 出库原因选项 */
interface StockReasonOption {
  id?: string | number;
  reason?: string;
  [key: string]: unknown;
}

const readonly = ref(false);

const submitLoading = ref(false);

const formRef = ref<FormInstanceLike | null>(null);

const breezeDialogRef = ref<BreezeDialogInstance | null>(null);

const form = reactive<{
  id: string | number;
  reasonId: string | number;
  reasonName: string;
  remark: string;
}>({
  id: "",
  reasonId: "",
  reasonName: "",
  remark: "",
});

const formRules = {
  reasonId: [{ required: true, message: "请选择出库原因", trigger: "change" }],
};

const items = ref<OutboundItemRow[]>([]);

const detail = ref<OutboundDetail>({});

const reasonOptions = ref<StockReasonOption[]>([]);

const pageTitle = computed(() => {
  if (readonly.value) return "出库单详情";
  return form.id ? "编辑出库单" : "新建出库单";
});

const totalQuantity = computed(() =>
  items.value.reduce((sum, item) => sum + (Number(item.quantity) || 0), 0),
);

function statusText(status?: string | null): string {
  const map: Record<string, string> = {
    DRAFT: "草稿",
    AUDITING: "待审核",
    COMPLETED: "已完成",
    REJECTED: "已驳回",
    CANCELLED: "已作废",
  };
  if (!status) return "-";
  return map[status] || status;
}

function statusTag(status?: string | null): "info" | "warning" | "success" | "danger" {
  const map: Record<string, "info" | "warning" | "success" | "danger"> = {
    DRAFT: "info",
    AUDITING: "warning",
    COMPLETED: "success",
    REJECTED: "danger",
    CANCELLED: "info",
  };
  if (!status) return "info";
  return map[status] || "info";
}

onMounted(() => {
  readonly.value = route.query.readonly === "1";
  const id = queryId();
  loadReasons();
  if (id) {
    form.id = id;
    loadDetail(id);
  }
});

/** 路由 query 里的出库单 id（统一成字符串） */
function queryId(): string {
  const raw = route.query.id;
  return Array.isArray(raw) ? String(raw[0] ?? "") : String(raw ?? "");
}

function loadReasons(): void {
  getStockReasonList({ category: "OUTBOUND", pageNumber: 1, pageSize: 100 })
    .then((res) => {
      if (res.success) {
        const result = res.result as unknown;
        reasonOptions.value = ((Array.isArray(result)
          ? result
          : ((result as { records?: StockReasonOption[] })?.records ?? [])) ??
          []) as StockReasonOption[];
      }
    })
    .catch(() => {});
}

function handleReasonChange(val: string | number): void {
  const found = reasonOptions.value.find((item) => String(item.id) === String(val));
  form.reasonName = found?.reason ?? "";
}

function loadDetail(id: string | number): void {
  getStockOutboundDetail(id).then((res) => {
    if (res.success && res.result) {
      const vo = res.result as unknown as OutboundDetail;
      const outbound = (vo.outbound ?? vo) as OutboundDetail;
      detail.value = outbound;
      form.id = outbound.id ?? "";
      form.reasonId = outbound.reasonId ?? "";
      form.reasonName = outbound.reasonName ?? "";
      form.remark = outbound.remark ?? "";
      items.value = (vo.items ?? []).map((it) => ({
        goodsId: it.goodsId,
        skuId: it.skuId,
        goodsName: it.goodsName,
        specs: it.specs,
        quantity: it.quantity || 1,
        unit: it.unit,
        remark: it.remark,
      }));
    }
  });
}

function openSkuPicker(): void {
  const dialog = breezeDialogRef.value;
  if (!dialog) return;
  dialog.goodsData = items.value.map((item) => ({
    id: item.skuId,
    goodsId: item.goodsId,
    goodsName: item.goodsName,
  }));
  dialog.open("goods");
}

function onGoodsSelected(selected: Record<string, unknown>[]): void {
  const existingMap = new Map<string | number | undefined, OutboundItemRow>(
    items.value.map((item) => [item.skuId, item]),
  );
  items.value = selected.map((sku): OutboundItemRow => {
    const skuId = sku.id as string | number | undefined;
    const existed = existingMap.get(skuId);
    if (existed) return existed;
    return {
      goodsId: sku.goodsId as string | number | undefined,
      skuId,
      goodsName: sku.goodsName as string | undefined,
      specs: String(sku.specs ?? sku.simpleSpecs ?? ""),
      quantity: 1,
      unit: String(sku.goodsUnit ?? "件"),
      remark: "",
    };
  });
}

function removeItem(index: number): void {
  items.value.splice(index, 1);
}

/**
 * 仅保存出库单，不触发提交或库存扣减；保存后须在列表手动提交，审核通过才生效。
 * 保存失败时保留表单，避免用户误以为保存成功。
 */
async function handleSave(): Promise<void> {
  const elForm = formRef.value;
  if (!elForm || submitLoading.value) return;
  await elForm.validate(async (valid: boolean) => {
    if (!valid || submitLoading.value) return;
    if (!items.value.length) {
      ElMessage.warning("请添加至少一种出库商品");
      return;
    }
    for (const item of items.value) {
      if (!item.quantity || Number(item.quantity) <= 0) {
        ElMessage.warning(`商品【${item.goodsName}】的出库数量必须大于 0`);
        return;
      }
    }

    submitLoading.value = true;
    try {
      const payload = {
        reasonId: form.reasonId,
        reasonName: form.reasonName,
        remark: form.remark,
        items: items.value.map((it) => ({
          goodsId: it.goodsId,
          skuId: it.skuId,
          goodsName: it.goodsName,
          specs: it.specs,
          quantity: it.quantity,
          unit: it.unit,
          remark: it.remark,
        })),
      };

      const res = form.id
        ? await updateStockOutbound(form.id, payload)
        : await createStockOutbound(payload);
      if (!res.success) return;
      ElMessage.success("出库单保存成功，请在列表中提交审核");
      goBack();
    } catch {
      // 失败原因由请求拦截器提示，这里保留表单便于重试
    } finally {
      submitLoading.value = false;
    }
  });
}

function goBack() {
  router.push({ name: "stock-outbound-list" });
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.reason-select {
  width: 300px;
  max-width: 100%;
}
.summary {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 20px;
  padding: 12px 0;
  font-size: 14px;
}
.footer-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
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
.text-danger {
  color: #f56c6c;
}
</style>
