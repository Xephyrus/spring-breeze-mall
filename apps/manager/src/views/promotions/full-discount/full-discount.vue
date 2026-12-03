<!--
  管理端-满额活动列表页（支持满减活动 FULL_MINUS、满折活动 FULL_RATE、满赠活动 FULL_GIFT、多件优惠 FULL_COUNT_MINUS）
  @author Bulbasaur
  @since 2026-11-09
-->
<template>
  <div class="search full-cut">
    <el-card>
      <el-form
        ref="searchFormRef"
        :model="searchForm"
        inline
        label-width="70px"
        class="search-form"
        @keyup.enter="handleSearch"
      >
        <el-form-item label="活动名称" prop="promotionName">
          <el-input
            v-model="searchForm.promotionName"
            placeholder="请输入活动名称"
            clearable
          />
        </el-form-item>
        <el-form-item label="活动状态" prop="promotionStatus">
          <el-select
            v-model="searchForm.promotionStatus"
            placeholder="请选择"
            clearable
          >
            <el-option label="未开始" value="NEW" />
            <el-option label="已开始/上架" value="START" />
            <el-option label="已结束/下架" value="END" />
            <el-option label="紧急关闭/作废" value="CLOSE" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动时间">
          <el-date-picker
            v-model="selectDate"
            type="daterange"
            clearable
            start-placeholder="开始日期"
            end-placeholder="结束日期"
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
        ref="tableRef"
        v-loading="loading"
        border
        :data="data"
        class="mt_10"
        style="width: 100%"
      >
        <el-table-column
          prop="promotionName"
          label="活动名称"
          min-width="140"
          show-overflow-tooltip
        />
        <el-table-column prop="storeName" label="店铺名称" min-width="120" show-overflow-tooltip />
        <el-table-column label="优惠规则" min-width="240" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row">{{ formatRowRules(row) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="170" />
        <el-table-column prop="endTime" label="结束时间" width="170" />
        <el-table-column label="活动类型" width="90">
          <template #default="{ row }">
            <el-tag v-if="row" size="small" effect="plain" :type="activityTagType(row)">
              {{ activityTypeText(row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="活动状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row" :type="promotionStatusTagType(row.promotionStatus)">
              {{ promotionStatusText(row.promotionStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="140" fixed="right">
          <template #default="{ row }">
            <template v-if="row">
              <a class="link-text" @click="view(row)">查看</a>
              <template v-if="row.promotionStatus === 'NEW' || row.promotionStatus === 'START'">
                <span class="op-split">|</span>
                <a class="link-text" @click="openOrClose(row)">关闭</a>
              </template>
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
import { computed, onMounted, reactive, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { getFullDiscountList, updateFullDiscount } from "@/api/promotion";
import { ElMessage } from "element-plus";
import type { FormInstance, TableInstance } from "element-plus";
import { Modal } from "@/utils/message";

type PromotionStatus = "NEW" | "START" | "END" | "CLOSE" | string;

type FullDiscountRow = {
  id?: string | number;
  activityType?: string;
  fullRateFlag?: boolean;
  fullMinusFlag?: boolean;
  giftFlag?: boolean;
  title?: string;
  rulesJson?: string;
  fullMoney?: number;
  fullRate?: number;
  fullMinus?: number;
  promotionStatus?: PromotionStatus;
  promotionName?: string;
};

type FullDiscountSearchForm = {
  pageNumber: number;
  pageSize: number;
  sort: string;
  order: string;
  promotionName: string;
  promotionStatus: string;
  startTime?: number | null;
  endTime?: number | null;
};

type RuleItem = {
  fullMinus?: number | string;
  fullNum?: number | string;
  fullMoney?: number | string;
  fullRate?: number | string;
  giftItems?: unknown[];
};

function asRow(row: unknown): FullDiscountRow {
  return row as FullDiscountRow;
}

const props = defineProps({
  /**
   * 固定活动子类型（FULL_MINUS-满减，FULL_RATE-满折，FULL_GIFT-满赠，FULL_COUNT_MINUS-满件减钱）
   */
  defaultActivityType: {
    type: String,
    default: "",
  },
});

const route = useRoute();

const router = useRouter();

const currentActivityType = computed(() => {
  if (props.defaultActivityType) {
    return props.defaultActivityType;
  }
  const routePath = String(route.path || "");
  const routeName = String(route.name || "");
  if (routePath.includes("single-reduction") || routeName.includes("single-reduction"))
    return "SINGLE_REDUCTION";
  if (routePath.includes("full-count-minus") || routeName.includes("full-count-minus"))
    return "FULL_COUNT_MINUS";
  if (routePath.includes("full-rate") || routeName.includes("full-rate")) {
    return "FULL_RATE";
  }
  if (routePath.includes("full-gift") || routeName.includes("full-gift")) {
    return "FULL_GIFT";
  }
  return "FULL_MINUS";
});

const searchFormRef = ref<FormInstance | null>(null);

const tableRef = ref<TableInstance | null>(null);

const selectDate = ref<Date[]>([]);

const total = ref(0);

const loading = ref(false);

let queryVersion = 0;

const searchForm = reactive<FullDiscountSearchForm>({
  pageNumber: 1,
  pageSize: 20,
  sort: "createTime",
  order: "desc",
  promotionName: "",
  promotionStatus: "",
  startTime: null,
  endTime: null,
});

const data = ref<FullDiscountRow[]>([]);

watch(currentActivityType, () => {
  searchForm.pageNumber = 1;
  getDataList();
});

function resolveRowType(row: FullDiscountRow) {
  if (row?.activityType) return row.activityType;
  if (row?.fullRateFlag) return "FULL_RATE";
  if (!row?.fullMinusFlag && row?.giftFlag) return "FULL_GIFT";
  return "FULL_MINUS";
}

function activityTypeText(row: unknown) {
  const type = resolveRowType(asRow(row));
  if (type === "SINGLE_REDUCTION") return "单品立减";
  if (type === "FULL_COUNT_MINUS") return "多件优惠";
  if (type === "FULL_RATE") return "满折";
  if (type === "FULL_GIFT") return "满赠";
  return "满减";
}

function activityTagType(row: unknown): "warning" | "success" | "danger" {
  const type = resolveRowType(asRow(row));
  if (type === "FULL_RATE") return "warning";
  if (type === "FULL_GIFT") return "success";
  return "danger";
}

function formatRowRules(row: unknown) {
  const r = asRow(row);
  if (r?.title) return r.title;
  if (r?.rulesJson) {
    try {
      const rules = JSON.parse(r.rulesJson) as RuleItem[];
      if (Array.isArray(rules) && rules.length) {
        const type = resolveRowType(r);
        return rules
          .map((rule) => {
            if (type === "SINGLE_REDUCTION") return `每件立减${rule.fullMinus}元`;
            if (type === "FULL_COUNT_MINUS") return `满${rule.fullNum}件减${rule.fullMinus}元`;
            if (type === "FULL_RATE") return `满${rule.fullMoney}元打${rule.fullRate}折`;
            if (type === "FULL_GIFT") {
              const count = Array.isArray(rule.giftItems) ? rule.giftItems.length : 1;
              return `满${rule.fullMoney}元赠${count}种商品`;
            }
            return `满${rule.fullMoney}元减${rule.fullMinus}元`;
          })
          .join("；");
      }
    } catch {
      // ignore
    }
  }
  if (r?.fullMoney != null) {
    if (r.fullRateFlag) return `满${r.fullMoney}元打${r.fullRate}折`;
    if (r.giftFlag) return `满${r.fullMoney}元享赠品`;
    return `满${r.fullMoney}元减${r.fullMinus}元`;
  }
  return "-";
}

function promotionStatusText(status: PromotionStatus | undefined) {
  const map: Record<string, string> = {
    NEW: "未开始",
    START: "已开始",
    END: "已结束",
    CLOSE: "已关闭",
  };
  return map[status ?? ""] || "未知";
}

function promotionStatusTagType(
  status: PromotionStatus | undefined,
): "info" | "success" | "danger" | "warning" {
  const map: Record<string, "info" | "success" | "danger"> = {
    NEW: "info",
    START: "success",
    END: "danger",
    CLOSE: "danger",
  };
  return map[status ?? ""] || "danger";
}

function init() {
  getDataList();
}

function openOrClose(row: unknown) {
  const r = asRow(row);
  if (r.promotionStatus === "NEW" || r.promotionStatus === "START") {
    Modal.confirm({
      title: "提示",
      content: "确认关闭此活动吗？需要一定时间才能生效，请耐心等待",
      onOk: () => {
        updateFullDiscount(r.id!, "CLOSE").then((res) => {
          Modal.remove();
          if (res.success) {
            ElMessage.success("关闭成功");
            getDataList();
          }
        });
      },
    });
  }
}

function changePage() {
  getDataList();
}

function changePageSize() {
  searchForm.pageNumber = 1;
  getDataList();
}

function handleSearch() {
  searchForm.pageNumber = 1;
  searchForm.pageSize = 20;
  getDataList();
}

function handleReset() {
  searchForm.promotionName = "";
  searchForm.promotionStatus = "";
  selectDate.value = [];
  searchForm.startTime = null;
  searchForm.endTime = null;
  handleSearch();
}

function getDataList() {
  const version = ++queryVersion;
  loading.value = true;
  if (selectDate.value && selectDate.value[0] && selectDate.value[1]) {
    searchForm.startTime = selectDate.value[0].getTime();
    searchForm.endTime = selectDate.value[1].getTime();
  } else {
    searchForm.startTime = null;
    searchForm.endTime = null;
  }
  const query = {
    ...searchForm,
    activityType: currentActivityType.value,
  };
  getFullDiscountList(query)
    .then((res) => {
      if (version !== queryVersion) return;
      if (res.success) {
        data.value = res.result?.records || [];
        total.value = res.result?.total || 0;
      }
    })
    .catch(() => {
      if (version === queryVersion) ElMessage.error("活动列表加载失败，请点击搜索重试");
    })
    .finally(() => {
      if (version === queryVersion) loading.value = false;
    });
}

function view(row: unknown) {
  const r = asRow(row);
  router.push({
    name: "full-discount-detail",
    query: { id: String(r.id ?? ""), activityType: resolveRowType(r) },
  });
}

onMounted(() => {
  init();
});
</script>

<style lang="scss" scoped>
.link-text {
  color: #409eff;
  cursor: pointer;
  text-decoration: none;
}

.op-split {
  margin: 0 8px;
  color: #dcdfe6;
}

.mt_10 {
  margin-top: 10px;
}
</style>
