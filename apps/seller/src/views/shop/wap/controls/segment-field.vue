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
defineOptions({ name: "SegmentField" })

interface SegmentOption {
  label?: string;
  value?: string | number;
  [key: string]: unknown;
}

defineProps<{
  modelValue?: string;
  options?: SegmentOption[];
  label?: string;
}>()

const emit = defineEmits(["update:modelValue"])

function onInput(val?: string | number | boolean): void {
  emit("update:modelValue", val)
}
</script>

<style scoped lang="scss">
@import "@spring-breeze/shared/styles/decorate/field-common.scss";
</style>
