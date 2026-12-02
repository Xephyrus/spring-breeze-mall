<template>
  <div class="ctrl-row">
    <div class="ctrl-label">{{ label }}</div>
    <div class="ctrl-body">
      <el-color-picker
        :model-value="modelValue"
        @update:model-value="(val: string | null) => onInput(val)"
      />
      <el-input
        :model-value="modelValue"
        class="ctrl-color-input"
        placeholder="#FFFFFF"
        @update:model-value="(val: string | null) => onInput(val)"
      />
      <el-button link type="primary" @click="onReset">重置</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
defineOptions({ name: "ColorField" });

const props = defineProps({
  modelValue: { type: String, default: "" },
  defaultValue: { type: String, default: "" },
  label: { type: String, default: "" },
});

const emit = defineEmits(["update:modelValue"]);

function onInput(val?: string | number | null): void {
  emit("update:modelValue", val);
}

function onReset() {
  emit("update:modelValue", props.defaultValue);
}
</script>

<style scoped lang="scss">
@import "@spring-breeze/shared/styles/decorate/field-common.scss";
</style>
