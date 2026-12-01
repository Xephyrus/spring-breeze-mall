<template>
  <div class="ctrl-row">
    <div class="ctrl-label">{{ label }}</div>
    <div class="ctrl-body">
      <el-radio-group
        :model-value="modelValue"
        @update:model-value="onInput"
      >
        <el-radio-button
          v-for="opt in options"
          :key="opt.value"
          :value="opt.value"
          >{{ opt.label }}</el-radio-button
        >
      </el-radio-group>
    </div>
  </div>
</template>

<script setup lang="ts">
// @ts-nocheck -- 历史页面类型待补，见 apps/seller/README.md（迁移进度）
defineOptions({ name: "SegmentField" })

defineProps({
  modelValue: { type: String, default: "" },
  options: {
    type: Array,
    default: () => [],
  },
  label: { type: String, default: "" },
})

const emit = defineEmits(["update:modelValue"])

function onInput(val) {
  emit("update:modelValue", val)
}
</script>

<style scoped lang="scss">
@import "@spring-breeze/shared/styles/decorate/field-common.scss";
</style>
