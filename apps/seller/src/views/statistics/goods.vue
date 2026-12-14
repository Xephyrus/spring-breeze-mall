<template>
  <div>
    <el-affix :offset="100">
      <el-card class="card fixed-bottom">
        <affixTime :closeShop="true" @selected="clickBreadcrumb" />
      </el-card>
    </el-affix>
    <el-card class="card">
      <el-tabs
        :model-value="params.type"
        @update:model-value="(v) => (params.type = v == null ? '' : String(v))"
        @tab-click="handleClickType"
      >
        <el-tab-pane label="热门商品订单数量" name="NUM">
          <el-table :data="data" stripe style="width: 100%">
            <el-table-column prop="goodsName" label="商品名称" min-width="160" />
            <el-table-column prop="num" label="销售数量" min-width="120" />
            <el-table-column label="销售金额" min-width="120">
              <template #default="{ row }">
                <priceColorScheme v-if="row" :value="row.price" :color="mainColor" />
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="热门商品订单金额" name="PRICE">
          <el-table :data="data" stripe style="width: 100%">
            <el-table-column prop="goodsName" label="商品名称" min-width="160" />
            <el-table-column prop="num" label="销售数量" min-width="120" />
            <el-table-column label="销售金额" min-width="120">
              <template #default="{ row }">
                <priceColorScheme v-if="row" :value="row.price" :color="mainColor" />
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from "vue";
import * as API_Goods from "@/api/goods";
import affixTime from "@/views/breeze-components/affix-time.vue";

import config from "@/config";

const mainColor = config.mainColor;

const params = ref({
  searchType: "LAST_SEVEN",
  year: "",
  month: "",
  shopId: "",
  type: "NUM",
});
/** 热销商品统计行 */
interface GoodsStatRow {
  goodsName?: string;
  num?: number;
  price?: number | string;
  [key: string]: unknown;
}

const data = ref<GoodsStatRow[]>([]);

onMounted(() => {
  getData();
});

function handleClickType(tab: { paneName?: string | number }): void {
  params.value.type = String(tab.paneName ?? "");
  getData();
}

function clickBreadcrumb(item: Record<string, string>): void {
  const type = params.value.type;
  params.value = { ...params.value, ...item };
  params.value.type = type;
  getData();
}

function getData() {
  Promise.all([API_Goods.goodsStatistics(params.value)]).then((res) => {
    const result = res[0]?.result as unknown;
    if (Array.isArray(result)) {
      data.value = result as GoodsStatRow[];
    }
  });
}
</script>
<style scoped lang="scss">
.page-col {
  text-align: right;
  margin: 10px 0;
}

.order-col {
  display: flex;

  > div {
    margin-right: 8px;
    padding: 16px;
    font-size: 15px;
  }
}

.order-list {
  display: flex;
}

.tips {
  margin: 0 8px;
}

.card {
  margin-bottom: 10px;
}
</style>
