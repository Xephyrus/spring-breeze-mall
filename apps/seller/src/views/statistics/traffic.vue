<template>
  <div class="wrapper">
    <el-affix :offset="100">
      <el-card class="card fixed-bottom">
        <affixTime :closeShop="true" @selected="clickBreadcrumb" />
      </el-card>
    </el-affix>
    <el-card class="card">
      <div>
        <h4>流量概况</h4>
      </div>
      <div class="box">
        <div class="box-item">
          <div>访客数UV</div>
          <div>{{ uvs || 0 }}</div>
        </div>
        <div class="box-item">
          <div>浏览量PV</div>
          <div>{{ pvs || 0 }}</div>
        </div>
      </div>
    </el-card>

    <el-card class="card">
      <div>
        <h4>流量趋势</h4>
        <div id="orderChart"></div>
      </div>
    </el-card>

    <el-card class="card">
      <div>
        <h4>会员流量报表</h4>
        <el-table class="table" stripe :data="data" style="width: 100%">
          <el-table-column prop="date" label="日期" min-width="120" />
          <el-table-column prop="pvNum" label="浏览量" min-width="120" />
          <el-table-column prop="uvNum" label="访客数" min-width="120" />
        </el-table>
      </div>
    </el-card>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref, watch } from "vue";
import affixTime from "@/views/lili-components/affix-time.vue";
import * as API_Member from "@/api/member";
import type { Chart } from "@antv/g2";
import type { ChartPoint, ReportQuery, TrafficRow } from "@/types/report";

const uvs = ref(0);

const pvs = ref(0);
// G2 图表实例（首次拿到数据后才创建）
const orderChart = ref<Chart | null>(null);

const params = ref({
  searchType: "LAST_SEVEN",
  year: "",
  month: "",
});

const data = ref<TrafficRow[]>([]);

watch(
  params,
  () => {
    uvs.value = 0;
    pvs.value = 0;
    init();
  },
  { deep: true }
);

function initChart() {
  const uv: ChartPoint[] = [];
  const pv: ChartPoint[] = [];

  data.value.forEach((item) => {
    uv.push({
      date: item.date,
      uvNum: item.uvNum,
      title: "访客数UV",
      pv: item.uvNum,
    });
    pv.push({
      date: item.date,
      pvNum: item.pvNum,
      pv: item.pvNum,
      title: "浏览量PV",
    });
  });

  const chartData = [...uv, ...pv];

  const chart = orderChart.value;
  if (!chart) return;
  chart.data(chartData);
  chart.scale({
    activeQuantity: {
      range: [0, 1],
      nice: true,
    },
  });
  chart.tooltip({
    showCrosshairs: true,
    shared: true,
  });

  chart
    .line()
    .position("date*pv")
    .color("title")
    .label("pv")
    .shape("smooth");

  chart
    .point()
    .position("date*pv")
    .color("title")
    .label("pv")
    .shape("circle")
    .style({
      stroke: "#fff",
      lineWidth: 1,
    });
  chart.area().position("date*pv").color("title").shape("smooth");

  chart.render();
}

function clickBreadcrumb(item: ReportQuery): void {
  params.value = { ...params.value, ...item };
  params.value = JSON.parse(JSON.stringify(item));
}

function init() {
  orderChart.value?.clear();
  API_Member.getStatisticsList(params.value).then(async (res) => {
    const result = res.result as unknown;
    if (Array.isArray(result)) {
      const rows = result as TrafficRow[];
      data.value = rows;
      rows.forEach((item) => {
        uvs.value += item.uvNum ?? 0;
        pvs.value += item.pvNum ?? 0;
      });

      if (!orderChart.value) {
        const { Chart } = await import("@antv/g2");
        orderChart.value = new Chart({
          container: "orderChart",
          autoFit: true,
          height: 500,
          padding: [70, 70, 70, 70],
        });
      }
      initChart();
    }
  });
}

onMounted(() => {
  init();
});
</script>
<style scoped lang="scss">
.table {
  margin-top: 10px;
}
.box-item {
  display: flex;
  flex-direction: column;
  width: 25%;
  font-weight: bold;
  justify-content: center;
  > div {
    margin: 4px;
  }
}
.box {
  background: rgb(250, 250, 250);
  padding: 10px;
  margin-top: 10px;
  display: flex;
}
.card {
  margin-bottom: 10px;
}
</style>
