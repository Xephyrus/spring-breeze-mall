<template>
  <div>
    <div class="breadcrumb">
      <span
        v-for="(item, index) in dateList"
        :key="index"
        :class="{ active: item.selected }"
        @click="clickBreadcrumb(item)"
      >
        {{ item.title }}
      </span>
      <div class="date-picker">
        <el-select
          v-model="month"
          placeholder="年月查询"
          clearable
          style="width: 200px; margin-left: 10px"
          @change="changeSelect"
        >
          <el-option
            v-for="(item, i) in dates"
            :key="i"
            :label="item.year + '年' + item.month + '月'"
            :value="item.year + '-' + item.month"
          />
        </el-select>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";

/** 年月下拉项 */
interface DateOption {
  year: number;
  month: number;
}

/** 当前选中的查询方式（emit 给父组件） */
interface SelectedWay {
  title?: string;
  selected?: boolean;
  searchType?: string;
  year?: number;
  month?: string;
}

// 店铺筛选已移除（后端无店铺列表接口），closeShop 仅保留以兼容现有调用方
defineProps(["closeShop"]);

const emit = defineEmits(["selected"]);

const month = ref("");

const selectedWay = ref<SelectedWay>({
  title: "过去7天",
  selected: true,
  searchType: "LAST_SEVEN",
});

const dates = ref<DateOption[]>([]);

const DEFAULT_DATE_WAYS: SelectedWay[] = [
  { title: "今天", selected: false, searchType: "TODAY" },
  { title: "昨天", selected: false, searchType: "YESTERDAY" },
  { title: "过去7天", selected: true, searchType: "LAST_SEVEN" },
  { title: "过去30天", selected: false, searchType: "LAST_THIRTY" },
];

const dateList = ref<SelectedWay[]>(DEFAULT_DATE_WAYS.map((item) => ({ ...item })));

const originDateList = ref<SelectedWay[]>(DEFAULT_DATE_WAYS.map((item) => ({ ...item })));

function getFiveYears(): void {
  const getYear = new Date().getFullYear();
  const lastFiveYear = getYear - 5;
  const maxMonth = new Date().getMonth() + 1;
  const dateArr: DateOption[] = [];
  for (let year = lastFiveYear; year <= getYear; year++) {
    for (let month = 1; month <= 12; month++) {
      if (year === getYear && month > maxMonth) {
        continue;
      }
      dateArr.push({ year, month });
    }
  }
  dates.value = dateArr.reverse();
}

function changeSelect(e?: string): void {
  month.value = e ?? "";
  if (month.value) {
    dateList.value.forEach((res) => {
      res.selected = false;
    });
    const parts = String(month.value).split("-");
    selectedWay.value = {
      ...selectedWay.value,
      year: Number(parts[0]),
      month: parts[1],
      searchType: "",
    };
    emit("selected", selectedWay.value);
  } else {
    const current =
      dateList.value.find((item) => item.selected) ||
      dateList.value.find((item) => item.title === selectedWay.value.title) ||
      dateList.value.find((item) => item.searchType === "LAST_SEVEN");
    clickBreadcrumb(current);
  }
}

function clickBreadcrumb(item?: SelectedWay): void {
  if (!item) return;
  let currentIndex = 0;
  dateList.value.forEach((res, index) => {
    res.selected = false;
    if (res.title === item.title) {
      currentIndex = index;
    }
  });
  item.selected = true;
  month.value = "";
  if (item.searchType === "") {
    const origin = originDateList.value[currentIndex];
    item.searchType = origin?.searchType || "LAST_SEVEN";
  }
  selectedWay.value = item;
  selectedWay.value.year = new Date().getFullYear();
  selectedWay.value.month = "";
  emit("selected", selectedWay.value);
}

onMounted(() => {
  getFiveYears();
});
</script>

<style lang="scss" scoped>
.breadcrumb {
  display: flex;
  align-items: center;

  > span {
    margin-right: 15px;
    cursor: pointer;
  }
}

.active {
  color: var(--el-color-primary);
  position: relative;
}

.active:before {
  content: "";
  position: absolute;
  bottom: -10px;
  left: 0;
  width: 100%;
  height: 3px;
  background: var(--el-color-primary);
}
</style>
