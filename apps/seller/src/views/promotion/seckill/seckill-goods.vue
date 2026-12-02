<template>
  <div class="seckill-goods">
    <el-card>
      <h4>活动详情</h4>
      <el-descriptions v-if="data.length" border :column="3" class="activity-desc">
        <el-descriptions-item label="活动名称">{{ data[0].promotionName }}</el-descriptions-item>
        <el-descriptions-item label="活动开始时间">{{ data[0].startTime }}</el-descriptions-item>
        <el-descriptions-item label="报名截止时间">{{ unixDate(data[0].applyEndTime) }}</el-descriptions-item>
        <el-descriptions-item label="时间场次" :span="2">
          <el-tag v-for="item in unixHours(data[0].hours)" :key="item" class="hour-tag">{{ item }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="活动状态">
          <el-tag :type="seckillStatusTagType(data[0].promotionStatus)">
            {{ seckillStatusText(data[0].promotionStatus) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>

      <h4>活动商品</h4>

      <template v-if="!readonly">
        <div class="operation">
          <el-button type="primary" @click="openSkuList">选择商品</el-button>
          <span v-if="goodsList.length" class="current-slot-tip">
            当前场次：{{ goodsList[tabIndex]?.hour }}（选择商品将添加到该场次）
          </span>
        </div>
        <el-tabs v-model="tabCurrent" type="card" class="operation">
          <el-tab-pane
            v-for="(tab, tabIndex) in goodsList"
            :key="tabIndex"
            :name="String(tabIndex)"
          >
            <template #label>
              {{ tab.hour }}
              <span v-if="tab.list.length" class="tab-count">{{ tab.list.length }}</span>
            </template>
            <el-table
              v-loading="loading"
              border
              :data="tab.list"
              style="width: 100%"
            >
              <el-table-column label="商品名称" min-width="220">
                <template #default="{ row }">
                  <div v-if="row" class="goods-cell">
                    <img v-if="row.thumbnail" :src="row.thumbnail" class="goods-thumb" alt="" />
                    <span class="goods-name">{{ row.goodsName }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="SKU编码" min-width="140" show-overflow-tooltip>
                <template #default="{ row }">
                  {{ row?.sn || "-" }}
                </template>
              </el-table-column>
              <el-table-column label="规格" min-width="120" show-overflow-tooltip>
                <template #default="{ row }">
                  {{ row?.simpleSpecs || "-" }}
                </template>
              </el-table-column>
              <el-table-column label="商品价格" width="110" align="right">
                <template #default="{ row }">
                  <span v-if="row" :style="{ color: mainColor }">
                    {{ $filters.unitPrice(row.originalPrice, "￥") }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="库存" width="130">
                <template #default="{ row, $index }">
                  <el-input-number
                    v-if="row"
                    v-model="row.quantity"
                    :min="1"
                    :disabled="row.promotionApplyStatus === 'PASS'"
                    :controls="false"
                    size="small"
                    style="width: 100%"
                    @change="(val: number | undefined) => updateGoodsField($index, 'quantity', val ?? 0)"
                  />
                </template>
              </el-table-column>
              <el-table-column label="活动价格" width="140">
                <template #default="{ row, $index }">
                  <el-input-number
                    v-if="row"
                    v-model="row.price"
                    :min="promotionPriceMin(row.goodsType)"
                    :precision="2"
                    :disabled="row.promotionApplyStatus === 'PASS'"
                    :controls="false"
                    size="small"
                    style="width: 100%"
                    @change="(val: number | undefined) => updateGoodsField($index, 'price', val ?? 0)"
                  />
                </template>
              </el-table-column>
              <el-table-column label="操作" width="90" align="right">
                <template #default="{ row, $index }">
                  <a v-if="row" class="link-text" @click="delGoods($index, row)">删除</a>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </template>

      <template v-else>
        <el-table
          ref="table"
          v-loading="loading"
          border
          class="operation"
          :data="readonlyGoodsList"
          style="width: 100%"
        >
          <el-table-column label="商品名称" min-width="220">
            <template #default="{ row }">
              <div v-if="row" class="goods-cell">
                <img v-if="row.thumbnail" :src="row.thumbnail" class="goods-thumb" alt="" />
                <span class="goods-name">{{ row.goodsName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="SKU编码" min-width="140" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row?.sn || "-" }}
            </template>
          </el-table-column>
          <el-table-column label="规格" min-width="120" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row?.simpleSpecs || "-" }}
            </template>
          </el-table-column>
          <el-table-column label="商品价格" width="110" align="right">
            <template #default="{ row }">
              <span v-if="row" :style="{ color: mainColor }">
                {{ $filters.unitPrice(row.originalPrice, "￥") }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="库存" width="90" align="right">
            <template #default="{ row }">
              <span v-if="row">{{ row.quantity }}</span>
            </template>
          </el-table-column>
          <el-table-column label="活动价格" width="100" align="right">
            <template #default="{ row }">
              <span v-if="row" :style="{ color: mainColor }">
                {{ $filters.unitPrice(row.price, "￥") }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="活动场次" width="100">
            <template #default="{ row }">
              <el-tag v-if="row">{{ row.timeLine }}:00</el-tag>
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
      </template>

      <div class="foot-btn">
        <el-button @click="closeCurrentPage">返回</el-button>
        <el-button
          v-if="!readonly"
          type="primary"
          :loading="submitLoading"
          @click="save"
        >
          提交
        </el-button>
      </div>
    </el-card>

    <liliDialog ref="liliDialogRef" @selectedGoodsData="selectedGoodsData" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  seckillGoodsList,
  seckillDetail,
  setSeckillGoods,
  delSeckillGoods,
} from "@/api/promotion";
import liliDialog from "@/views/lili-dialog/index.vue";
import { promotionPriceMin } from "@/constants/goods-type";
import { Message, Modal } from "@/utils/message";
import { unixToDate } from "@/utils/filters";
import { useAppStore } from "@/stores/app";

import config from "@/config";

const mainColor = config.mainColor;

const route = useRoute();

const router = useRouter();

const appStore = useAppStore();

/** 秒杀活动详情 */
interface SeckillDetail {
  id?: string | number;
  seckillId?: string | number;
  promotionName?: string;
  promotionStatus?: string;
  startTime?: string;
  applyEndTime?: string;
  /** 逗号分隔的整点时段，如 "0,2,4" */
  hours?: string;
  [key: string]: unknown;
}

/** 秒杀商品行 */
interface SeckillGoodsRow {
  id?: string | number;
  skuId?: string | number;
  goodsId?: string | number;
  goodsName?: string;
  sn?: string;
  simpleSpecs?: string;
  thumbnail?: string;
  price?: number | string | null;
  originalPrice?: number | string | null;
  quantity?: number | string | null;
  seckillId?: string | number;
  storeId?: string | number;
  storeName?: string;
  goodsType?: string;
  timeLine?: string | number;
  promotionApplyStatus?: string;
  [key: string]: unknown;
}

/** 按时段分组：每个整点一个 tab */
interface SeckillSlot {
  hour: string;
  timeLine: string | number;
  list: SeckillGoodsRow[];
}

/** liliDialog 组件实例（只用到 goodsData / open） */
interface LiliDialogInstance {
  goodsData: unknown[];
  open: (type: string) => void;
}

const tabCurrent = ref<string | number>("0");

const promotionStatus = ref("");

const loading = ref(false);

const submitLoading = ref(false);

const searchForm = reactive<{
  pageNumber: number;
  pageSize: number;
  seckillId?: string;
}>({
  pageNumber: 1,
  pageSize: 20,
});

const total = ref(0);

const data = ref<SeckillDetail[]>([]);

const goodsList = ref<SeckillSlot[]>([]);

const readonlyGoodsList = ref<SeckillGoodsRow[]>([]);

// liliDialogRef：模板 ref 改名避免与 import 的组件同名互相覆盖
const liliDialogRef = ref<LiliDialogInstance | null>(null);

const readonly = computed(() => {
  return route.query.mode === "view" || promotionStatus.value !== "NEW";
});

const tabIndex = computed(() => {
  return Number(tabCurrent.value) || 0;
});

onMounted(() => {
  init();
});

function seckillStatusText(status?: string | null): string {
  const map: Record<string, string> = {
    NEW: "未开始",
    START: "已开始",
    END: "已结束",
    CLOSE: "已关闭",
  };
  if (!status) return "-";
  return map[status] || status;
}

function seckillStatusTagType(
  status?: string | null,
): "info" | "success" | "danger" | "warning" | "primary" {
  const map: Record<string, "info" | "success" | "danger"> = {
    NEW: "info",
    START: "success",
    END: "danger",
    CLOSE: "danger",
  };
  if (!status) return "danger";
  return map[status] || "danger";
}

function closeCurrentPage() {
  router.back();
}

function init() {
  getSeckillMsg();
}

function changePage() {
  getReadonlyGoodsList();
}

function changePageSize() {
  searchForm.pageNumber = 1;
  getReadonlyGoodsList();
}

function getSeckillMsg(): void {
  const seckillId = Array.isArray(route.query.id) ? route.query.id[0] : route.query.id;
  seckillDetail(String(seckillId ?? "")).then((res) => {
    if (res.success && res.result) {
      const detail = res.result as unknown as SeckillDetail;
      data.value = [detail];
      promotionStatus.value = String(detail.promotionStatus ?? "NEW");
      const tag = appStore.storeOpenedList.find((item) => item.name === "seckill-goods");
      if (tag && detail.promotionName) {
        tag.title = `${detail.promotionName}商品`;
        (localStorage as unknown as Record<string, string>).storeOpenedList = JSON.stringify(
          appStore.storeOpenedList,
        );
      }
      if (readonly.value) {
        getReadonlyGoodsList();
      } else {
        getManageGoodsList();
      }
    }
  });
}

function getManageGoodsList(): void {
  const hours = data.value[0]?.hours;
  if (!hours) return;
  loading.value = true;
  const hourValues = String(hours).split(",");
  const hourLabels = unixHours(String(hours));
  goodsList.value = hourLabels.map((hour, index) => ({
    hour,
    timeLine: hourValues[index],
    list: [] as SeckillGoodsRow[],
  }));

  seckillGoodsList({
    seckillId: String(route.query.id ?? ""),
    pageNumber: 1,
    pageSize: 1000,
  }).then((res) => {
    loading.value = false;
    const page = res.result as { records?: SeckillGoodsRow[]; total?: number } | undefined;
    if (res.success && page?.records?.length) {
      (page.records ?? []).forEach((item) => {
        const slot = goodsList.value.find(
          (g) => String(g.timeLine) === String(item.timeLine),
        );
        if (slot) {
          slot.list.push(item);
        }
      });
    }
  });
}

function getReadonlyGoodsList(): void {
  loading.value = true;
  searchForm.seckillId = String(route.query.id ?? "");
  seckillGoodsList(searchForm).then((res) => {
    loading.value = false;
    if (res.success && res.result) {
      const page = res.result as { records?: SeckillGoodsRow[]; total?: number };
      readonlyGoodsList.value = page.records ?? [];
      total.value = page.total ?? 0;
    }
  });
}

function openSkuList(): void {
  const dialog = liliDialogRef.value;
  if (!dialog) return;
  const existing = goodsList.value[tabIndex.value]?.list || [];
  dialog.goodsData = existing.map((item) => ({
    ...item,
    id: item.skuId || item.id,
  }));
  dialog.open("goods");
}

function selectedGoodsData(selected: SeckillGoodsRow[]): void {
  const slot = goodsList.value[tabIndex.value];
  const timeLine = slot?.timeLine;
  if (timeLine === undefined) {
    return;
  }
  const existingMap = new Map<string | number | undefined, SeckillGoodsRow>(
    (slot?.list ?? []).map((item) => [item.skuId, item]),
  );
  const list = selected.map((item): SeckillGoodsRow => {
    const existed = existingMap.get(item.id);
    if (existed) {
      return existed;
    }
    return {
      goodsName: item.goodsName,
      sn: item.sn,
      simpleSpecs: item.simpleSpecs,
      thumbnail: item.thumbnail,
      price: item.price,
      originalPrice: item.price,
      promotionApplyStatus: item.promotionApplyStatus || "",
      quantity: item.quantity,
      seckillId: String(route.query.id ?? ""),
      storeId: item.storeId,
      storeName: item.storeName,
      skuId: item.id,
      timeLine,
      goodsType: item.goodsType,
    };
  });
  if (slot) slot.list = list;
}

function updateGoodsField(
  index: number,
  field: string,
  value: unknown,
): void {
  const slot = goodsList.value[tabIndex.value];
  const row = slot?.list[index];
  if (row) {
    row[field] = value;
  }
}

function delGoods(index: number, row: SeckillGoodsRow): void {
  if (row.promotionApplyStatus === "PASS") {
    Modal.confirm({
      title: "确认删除",
      content: "您确认要删除该商品吗？删除后不可恢复",
      onOk: () => {
        delSeckillGoods({
          seckillId: row.seckillId,
          id: row.id,
        }).then((res) => {
          if (res.success) {
            goodsList.value[tabIndex.value]?.list.splice(index, 1);
            Message.success("删除成功");
          }
        });
      },
    });
    return;
  }
  goodsList.value[tabIndex.value]?.list.splice(index, 1);
  Message.success("删除成功");
}

function save(): void {
  const applyVos: SeckillGoodsRow[] = [];
  goodsList.value.forEach((slot) => {
    slot.list.forEach((item) => {
      applyVos.push(item);
    });
  });
  if (!applyVos.length) {
    Message.warning("请先选择活动商品");
    return;
  }
  submitLoading.value = true;
  setSeckillGoods({
    seckillId: String(route.query.id ?? ""),
    applyVos,
  })
    .then((res) => {
      if (res?.success) {
        Message.success("提交活动商品成功");
        closeCurrentPage();
      }
    })
    .catch(() => {})
    .finally(() => {
      submitLoading.value = false;
    });
}

function unixDate(time?: string | number | null): string {
  return unixToDate(new Date(time ?? 0).getTime() / 1000);
}

function unixHours(item?: string | null): string[] {
  if (!item) return [];
  return item.split(",").map((hour) => `${hour}:00`);
}
</script>

<style lang="scss" scoped>
h4 {
  margin: 20px 0;
  padding: 0 10px;
  font-weight: bold;
  color: #333;
  font-size: 14px;
  text-align: left;
  border-left: 3px solid red;
}

.activity-desc {
  margin: 10px 0;
}

.goods-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.goods-thumb {
  width: 40px;
  height: 40px;
  object-fit: cover;
  border-radius: 4px;
  flex-shrink: 0;
}

.goods-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.operation {
  margin: 16px 0 10px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.current-slot-tip {
  color: #909399;
  font-size: 12px;
}

.tab-count {
  display: inline-block;
  min-width: 18px;
  padding: 0 5px;
  margin-left: 4px;
  line-height: 18px;
  border-radius: 9px;
  background: #f0f2f5;
  color: #606266;
  font-size: 12px;
  text-align: center;
}

.hour-tag {
  margin-right: 4px;
  margin-bottom: 4px;
}

.link-text {
  color: #409eff;
  cursor: pointer;
  text-decoration: none;
}

.reason {
  display: block;
  margin-top: 4px;
  font-size: 12px;
}

.foot-btn {
  margin-top: 16px;
  display: flex;
  gap: 10px;
}

.mt_10 {
  margin-top: 10px;
}
</style>
