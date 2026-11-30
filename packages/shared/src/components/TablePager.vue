<template>
  <!-- 统一分页条：manager / seller 列表页共用 -->
  <el-pagination
    v-model:current-page="page"
    v-model:page-size="size"
    :class="className"
    :page-sizes="pageSizes"
    :total="total"
    :layout="layout"
    :size="small ? 'small' : 'default'"
    @current-change="onCurrentChange"
    @size-change="onSizeChange"
  />
</template>

<script setup lang="ts">
/**
 * 列表页统一分页条（原 manager / seller 各一份，现抽到 shared）。
 *
 * 约定：`size-change` 时是否重置到第 1 页由调用方决定。
 */
defineOptions({ name: "TablePager" });

const page = defineModel<number>("page", { required: true });
const size = defineModel<number>("size", { required: true });

withDefaults(
  defineProps<{
    total?: number;
    pageSizes?: number[];
    layout?: string;
    small?: boolean;
    className?: string;
  }>(),
  {
    total: 0,
    pageSizes: () => [20, 50, 100],
    layout: "total, sizes, prev, pager, next, jumper",
    small: true,
    className: "",
  }
);

const emit = defineEmits<{
  (e: "current-change", value: number): void;
  (e: "size-change", value: number): void;
}>();

function onCurrentChange(value: number) {
  emit("current-change", value);
}

function onSizeChange(value: number) {
  emit("size-change", value);
}
</script>
