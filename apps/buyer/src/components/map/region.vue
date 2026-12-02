<template>
  <div>
    <el-cascader
      :data="data"
      :load-data="loadData"
      :model-value="addr"
      @update:model-value="updateAddr"
      @change="change"
      style="width: 300px"
    ></el-cascader>
  </div>
</template>
<script setup lang="ts">
import type { CascaderValue } from "element-plus";
import { ref, watch } from "vue";
import { getRegion } from "@/api/common.js";
import { asArray, asDict, asString } from "@/types/vo/common";
import type { VoRow } from "@/types/vo/common";

const props = defineProps<{ addressId?: string }>();

const emit = defineEmits(["selected"]);

const data = ref<VoRow[]>([]); // 地区数据（级联节点）
const addr = ref<CascaderValue>([]); // 已选路径（对齐 el-cascader modelValue）

/** el-cascader 清空时回传 null/undefined，统一收敛成空路径 */
function updateAddr(val: CascaderValue | null | undefined) {
  addr.value = val ?? [];
}

function change(val: unknown, selectedData?: VoRow[]) {
  // 选择地区
  /**
   * @returns [regionId,region]
   */
  const lastNode = selectedData?.[selectedData.length - 1];
  // el-cascader 把级联文案放在节点的 __label 上（可能是任意结构），先收成字符串再切分
  const label = asString(lastNode?.__label);
  const labels = label ? label.split("/") : [];
  emit("selected", [val, labels]);
}

/** el-cascader 懒加载节点：运行时是 CascaderNode，这里只声明本组件会读写的字段 */
interface RegionCascadeNode {
  value: string | number;
  label?: string;
  loading?: boolean;
  children: Array<Record<string, unknown>>;
}

function loadData(item: RegionCascadeNode, callback: () => void) {
  // 加载数据
  item.loading = true;
  getRegion(item.value).then((res) => {
    if (asArray(res.result).length <= 0) {
      item.loading = false;
    } else {
      asArray(res.result).forEach((raw) => {
        const child = asDict(raw);
        item.loading = false;

        let data = {
          value: child.id,
          label: child.name,
          loading: false,
          children: [],
        };

        if (child.level === "street" || item.label === "香港特别行政区") {
          item.children.push({
            value: child.id,
            label: child.name,
          });
        } else {
          item.children.push(data);
        }
      });
      callback();
    }
  });
}

async function init() {
  // 初始化地图数据
  let res = await getRegion(0);
  const arr: VoRow[] = [];
  asArray(res.result).forEach((raw) => {
    const item = asDict(raw);
    // 台湾省做处理
    const obj: VoRow = {
      value: item.id,
      label: item.name,
    };
    if (item.name !== "台湾省") {
      obj.loading = false;
      obj.children = [];
    }
    arr.push(obj);
  });
  data.value = arr;
  console.warn("init");
}

async function reviewData() {
  // 数据回显
  const addrArr = (props.addressId ?? "").split(",").filter(Boolean);
  const length = addrArr.length;
  let res = await getRegion(0);
  const arr0: VoRow[] = [];
  let arr1: VoRow[] = [];
  let arr2: VoRow[] = [];
  // 第一级数据
  asArray(res.result).forEach((raw) => {
    const item = asDict(raw);
    // 台湾省做处理
    const obj: VoRow = {
      value: item.id,
      label: item.name,
    };
    if (item.name !== "台湾省") {
      obj.loading = false;
      obj.children = [];
    }
    arr0.push(obj);
  });
  // 根据选择的数据来加载数据列表
  if (length > 0) {
    const regionRes = await getRegion(addrArr[0]);
    const children = handleData(asArray(regionRes.result));
    arr0.forEach((e) => {
      if (e.value === addrArr[0]) {
        e.children = arr1 = children;
      }
    });
  }
  if (length > 1) {
    const regionRes = await getRegion(addrArr[1]);
    const children = handleData(asArray(regionRes.result));
    arr1.forEach((e) => {
      if (e.value === addrArr[1]) {
        e.children = arr2 = children;
      }
    });
  }
  if (length > 2) {
    const regionRes = await getRegion(addrArr[2]);
    const children = handleData(asArray(regionRes.result));
    arr2.forEach((e) => {
      if (e.value === addrArr[2]) {
        e.children = children;
      }
    });
  }
  data.value = arr0;
  addr.value = addrArr;
}

function handleData(list: VoRow[]) {
  // 处理接口数据
  const item: VoRow[] = [];
  (list || []).forEach((child) => {
    const obj = {
      value: child.id,
      label: child.name,
      loading: false,
      children: [] as VoRow[],
    };

    if (child.level === "street") {
      item.push({
        value: child.id,
        label: child.name,
      });
    } else {
      item.push(obj);
    }
  });
  return item;
}

watch(
  () => props.addressId,
  (v) => {
    if (v) {
      reviewData();
    } else {
      init();
    }
  },
  { immediate: true },
);
</script>
<style scoped lang="scss"></style>
