<template>
  <el-dialog width="800" v-model="enableMap">
    <el-radio-group v-if="aMapSwitch" @change="changeMap" v-model="mapDefault">
      <el-radio label="select">地区选择</el-radio>
      <el-radio label="map">高德地图</el-radio>
    </el-radio-group>
    <div>
      <div v-if="mapDefault === 'select'">
        <div class="selector">
          <div
            class="selector-item"
            v-for="(plant, plantIndex) in Object.keys(data)"
            :key="plantIndex"
          >
            <div
              :class="{ active: chiosend[plantIndex].id == item.id }"
              v-for="(item, index) in data[plant]"
              :key="index"
              :title="item.name"
              @click="
                init(
                  item,
                  plantIndex != Object.keys(data).length - 1
                    ? Object.keys(data)[plantIndex + 1]
                    : 0,
                  plantIndex,
                )
              "
              class="map-item"
            >
              {{ item.name }}
            </div>
          </div>
        </div>
        <div class="footer">
          <el-button type="primary" @click="finished">确定</el-button>
        </div>
      </div>
      <mapping v-if="mapDefault === 'map'" ref="map" @getAddress="getAddress" />
    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { Message } from "@/utils/message";
import config from "@/config/index";
const aMapSwitch = config.aMapSwitch;
import mapping from "@/components/map/index.vue";
import * as API_Setup from "@/api/common.js";
import { asArray } from "@/types/vo/common";
import type { RegionNode, VoRow } from "@/types/vo/common";

const emit = defineEmits(["callback"]);

const enableMap = ref(false);

const mapDefault = ref<string | number | boolean | undefined>("select");

const data = reactive<Record<string, RegionNode[]>>({
  province: [], //省
  city: [], //市
  area: [], //区
  street: [], //街道
});

const chiosend = ref<VoRow[]>([]);

onMounted(() => {
  chiosend.value = [{}, {}, {}, {}];
});

function open() {
  enableMap.value = true;
  init({ id: 0 }, "province", 0);
}

defineExpose({ open });

function changeMap(val: unknown) {
  mapDefault.value = val == null ? "" : String(val);
}

function init(val: RegionNode | VoRow, level: string | number = "province", index = 0) {
  if (level === 0) {
    // 说明选择到了街道，将街道id存入数组
    chiosend.value.splice(3, 1, val);
  } else {
    API_Setup.getRegion(val.id ?? 0).then((res) => {
      if (asArray(res.result).length && val.id !== 0) {
        chiosend.value[index] = val;
      } else if (!asArray(res.result).length) {
        chiosend.value[index] = val;
      }
      data[level as string] = asArray(res.result);
      if (level == "city") {
        data.area = [];
        data.street = [];
        chiosend.value.splice(1, 3, {}, {}, {});
      }
      if (level == "area") {
        data.street = [];
        chiosend.value.splice(2, 2, {}, {});
      }
      if (level == "street") {
        chiosend.value.splice(3, 1, {});
      }
    });
  }
}

function getAddress(center: VoRow | string) {
  emit("callback", {
    type: mapDefault.value,
    data: center,
  });
  enableMap.value = false;
}

// 选择完成
function finished() {
  if (!chiosend.value[0]) {
    Message.error("请选择地址");
    return;
  }
  const params = chiosend.value.filter((item) => item && item.id != null && item.id !== "");
  enableMap.value = false;
  emit("callback", {
    type: mapDefault.value,
    data: params,
  });
}
</script>

<style lang="scss" scoped>
.selector {
  height: 400px;
  padding: 10px 0;
  display: flex;
}

.selector-item {
  width: 100%;
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
}

.map-item {
  width: 100%;
  padding: 10px;
  border-bottom: 1px solid #eee;
  cursor: pointer;
  box-sizing: border-box;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;

  &:hover {
    background: #eee;
  }
}

.active {
  background: #eee;
}

.footer {
  text-align: right;
  margin: 10px 0;
}
</style>
