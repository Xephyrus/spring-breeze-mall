<template>
  <el-dialog
    v-model="flag"
    title="绘制热区"
    width="800px"
    top="8vh"
    :close-on-click-modal="false"
    append-to-body
    destroy-on-close
    @close="clickClose"
  >
    <template v-if="flag && hotzoneRes">
      <hotzone
        ref="hotzoneRef"
        :zonesInit="(hotzoneRes.zoneInfo ?? []) as never[]"
        :image="hotzoneRes.img ?? ''"
        @change="changeHotzone"
      />
    </template>
    <template #footer>
      <el-button @click="clickClose">取消</el-button>
      <el-button type="primary" @click="clickOK">确定</el-button>
    </template>
  </el-dialog>
</template>
<script setup lang="ts">
import { ref } from "vue";
import hotzone from "./components/hotzone.vue";

const emit = defineEmits(["changeZone", "closeFlag"]);

/** 热区配置数据 */
interface HotzoneConfig {
  zoneInfo?: unknown[];
  img?: string;
  [key: string]: unknown;
}

const flag = ref(false);

const hotzoneRes = ref<HotzoneConfig | null>(null);

// hotzoneRef：模板 ref 与组件 import 同名，改名避免互相覆盖
const hotzoneRef = ref(null);

const changeHotzone = (info: unknown[]): void => {
  if (hotzoneRes.value) {
    hotzoneRes.value.zoneInfo = info;
  }
  emit("changeZone", info);
};

const clickClose = (): void => {
  flag.value = false;
  hotzoneRes.value = null;
  emit("closeFlag", false);
};

const clickOK = (): void => {
  clickClose();
};

const open = (val?: HotzoneConfig | null): void => {
  hotzoneRes.value = val || null;
  if (hotzoneRes.value && !hotzoneRes.value.zoneInfo) {
    hotzoneRes.value.zoneInfo = [];
  }
  flag.value = true;
};

const close = (): void => {
  flag.value = false;
  hotzoneRes.value = null;
};

// decorate.vue 通过 hotzoneRef.value.open(val) 调用
defineExpose({ open, close });
</script>
<style scoped lang="scss">
:deep(.el-dialog__body) {
  overflow: hidden;
  height: 500px;
}
</style>
