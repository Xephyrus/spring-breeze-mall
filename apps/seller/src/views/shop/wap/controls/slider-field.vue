<template>
  <div class="ctrl-row">
    <div class="ctrl-label">{{ label }}</div>
    <div class="ctrl-body">
      <el-slider
        class="ctrl-slider"
        :model-value="modelValue"
        :min="min"
        :max="max"
        @update:model-value="(val: number | number[]) => onInput(Array.isArray(val) ? val[0] : val)"
      />
      <el-input-number
        class="ctrl-number"
        :model-value="modelValue"
        :min="min"
        :max="max"
        @update:model-value="(val: number | undefined) => onInput(val)"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
defineOptions({ name: "SliderField" });

defineProps({
  modelValue: { type: Number, default: 0 },
  min: { type: Number, default: 0 },
  max: { type: Number, default: 100 },
  label: { type: String, default: "" },
});

const emit = defineEmits(["update:modelValue"]);

function onInput(val?: string | number): void {
  emit("update:modelValue", val);
}
</script>

<style scoped lang="scss">
@import "@spring-breeze/shared/styles/decorate/field-common.scss";

.ctrl-body {
  flex-wrap: nowrap;
}

.ctrl-slider {
  flex: 1;
  min-width: 0;
}

.ctrl-number {
  width: 130px;
  flex-shrink: 0;
}
</style>
