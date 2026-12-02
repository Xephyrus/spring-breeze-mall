<template>
  <div>
    <el-cascader
      :model-value="selectDep"
      @update:model-value="(v) => (selectDep = Array.isArray(v) ? v : [])"
      :options="department"
      :props="cascaderProps"
      filterable
      clearable
      placeholder="请选择"
      style="width: 100%"
      @change="handleChangeDep"
    />
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { initDepartment } from "@/api/index";

defineOptions({ name: "departmentChoose" });

const emit = defineEmits(["on-change"]);

const selectDep = ref<Array<string | number>>([]);

/** 部门节点（initDepartment / searchDepartment 返回的树） */
interface DepartmentNode {
  id?: string | number;
  title?: string;
  value?: string | number;
  label?: string;
  status?: number;
  disabled?: boolean;
  children?: DepartmentNode[];
  [key: string]: unknown;
}

const department = ref<DepartmentNode[]>([]);

const cascaderProps = ref({
  value: "value",
  label: "label",
  children: "children",
  checkStrictly: true,
  emitPath: true,
});

function initDepartmentData() {
  initDepartment({}).then((res) => {
    if (res.success) {
      const arr = Array.isArray(res.result) ? res.result : [];
      filterData(arr);
      department.value = arr;
    }
  });
}

function handleChangeDep(value?: unknown): void {
  const path = Array.isArray(value) ? value : [];
  const departmentId = path.length ? path[path.length - 1] : "";
  emit("on-change", departmentId ?? "");
}

function clearSelect() {
  selectDep.value = [];
}

function filterData(data: DepartmentNode[]): void {
  data.forEach((node) => {
    node.value = node.id;
    node.label = node.title;
    if (node.children) {
      filterData(node.children);
    }
  });
}

initDepartmentData();

// 供父组件通过 ref 清空选择/读取选中项（当前引用方 clerkManage 未使用，作为公共组件 API 保留）
defineExpose({ clearSelect, selectDep });
</script>
