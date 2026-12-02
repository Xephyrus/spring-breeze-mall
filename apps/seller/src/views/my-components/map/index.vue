<template>
  <div class="map">
    <div class="address">{{ addrContent.address }}</div>
    <div id="map-container"></div>

    <div class="search-con">
      <el-input id="input-map" v-model="mapSearch" placeholder="输入关键字搜索" clearable />
      <ul>
        <li v-for="(tip, index) in tips" :key="index" @click="selectAddr(tip.location)">
          <p>{{ tip.name }}</p>
          <p>{{ (tip.district ?? "") + (tip.address ?? "") }}</p>
        </li>
      </ul>
    </div>
    <div class="footer">
      <el-button type="primary" :loading="loading" @click="ok">确定</el-button>
    </div>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref, watch } from "vue";
import AMapLoader from "@amap/amap-jsapi-loader";
import { getRegion } from "@/api/common";
import config from "@/config/index";
import { Message } from "@/utils/message";

defineOptions({ name: "map" });

const emit = defineEmits(["getAddress"]);

/** 搜索联想项（高德 Autocomplete 返回） */
interface MapTip {
  name?: string;
  district?: string;
  address?: string;
  location?: { lng?: number; lat?: number };
  [key: string]: unknown;
}

/** 高德 SDK 的构造函数（new 出来是各插件实例，这里只关心可 new） */
type Constructable = new (first?: unknown, second?: unknown) => unknown;

/** 逆地理编码结果（PositionPicker 选中后的结构） */
interface AddressContent {
  address?: string;
  addr?: string;
  addrId?: string | number;
  regeocode?: {
    addressComponent?: {
      citycode?: string;
      township?: string;
      [key: string]: unknown;
    };
    [key: string]: unknown;
  };
  [key: string]: unknown;
}

/** 高德 SDK 实例（只用到页面上这几个方法） */
interface AMapMapInstance {
  addControl: (control: unknown) => void;
  [key: string]: unknown;
}

interface PositionPickerInstance {
  start: (position?: Array<number>) => void;
  on: (event: string, handler: (result: unknown) => void) => void;
}

interface AutoCompleteInstance {
  search: (
    keyword: string,
    callback: (status: string, result: { info?: string; tips?: MapTip[] }) => void,
  ) => void;
}

const mapSearch = ref("");

const map = ref<AMapMapInstance | null>(null);

const autoComplete = ref<AutoCompleteInstance | null>(null);

const geocoder = ref<unknown>(null);

const positionPicker = ref<PositionPickerInstance | null>(null);

const tips = ref<MapTip[]>([]);

const addrContent = ref<AddressContent>({});

const loading = ref(false);

watch(mapSearch, (val) => {
  searchOfMap(val);
});

function ok(): void {
  const content = addrContent.value;
  if (content?.regeocode?.addressComponent) {
    const params = {
      cityCode: content.regeocode.addressComponent.citycode ?? "",
      townName: content.regeocode.addressComponent.township ?? "",
    };
    getRegion(params).then((res) => {
      if (res.success) {
        const region = (res.result ?? {}) as { name?: string; id?: string | number };
        content.addr = String(region.name ?? "").replace(/,/g, " ");
        content.addrId = region.id;
        loading.value = false;
        emit("getAddress", content);
      }
    });
  } else {
    Message.error("未获取到坐标信息！请查看高德API配置是否正确");
  }
}

function init(): void {
  AMapLoader.load({
    key: config.aMapKey,
    version: "",
    plugins: [
      "AMap.ToolBar",
      "AMap.Autocomplete",
      "AMap.PlaceSearch",
      "AMap.Geolocation",
      "AMap.Geocoder",
    ],
    AMapUI: {
      version: "1.1",
      plugins: ["misc/PositionPicker"],
    },
  })
    .then((AMap: Record<string, Constructable>) => {
      const mapInstance = new AMap.Map("map-container", {
        zoom: 12,
      }) as AMapMapInstance;
      map.value = mapInstance;
      mapInstance.addControl(new AMap.ToolBar());
      mapInstance.addControl(new AMap.Autocomplete());
      mapInstance.addControl(new AMap.PlaceSearch());
      mapInstance.addControl(new AMap.Geocoder());

      const autoOptions = {
        city: "全国",
      };
      autoComplete.value = new AMap.Autocomplete(autoOptions) as AutoCompleteInstance;
      geocoder.value = new AMap.Geocoder(autoOptions);

      // AMapUI 由 SDK 的 loader 注入到全局，类型库里没有声明
      const amapUI = (window as unknown as { AMapUI?: Record<string, Constructable> })
        .AMapUI;
      if (!amapUI) return;
      const picker = new amapUI.PositionPicker({
        mode: "dragMap",
        map: mapInstance,
      }) as PositionPickerInstance;
      positionPicker.value = picker;
      picker.start();
      picker.on("success", (positionResult) => {
        addrContent.value = positionResult as AddressContent;
      });
    })
    .catch(() => {});
}

function searchOfMap(val: string): void {
  autoComplete.value?.search(val, (status, result) => {
    if (status === "complete" && result.info === "OK") {
      tips.value = result.tips ?? [];
    } else {
      tips.value = [];
    }
  });
}

function selectAddr(location?: MapTip["location"]): boolean | void {
  if (!location) {
    Message.warning("请选择正确点位");
    return false;
  }
  const lnglat = [Number(location.lng ?? 0), Number(location.lat ?? 0)];
  positionPicker.value?.start(lnglat);
}

onMounted(() => {
  init();
});

// 唯一引用方 multiple-map.vue 通过 ref 引用本组件但从不访问任何成员（仅监听 getAddress 事件），无需暴露成员
</script>
<style lang="scss" scoped>
#map-container {
  width: 500px;
  height: 400px;
}

.search-con {
  position: absolute;
  right: 20px;
  top: 64px;
  width: 260px;

  ul {
    width: 260px;
    height: 360px;
    overflow: scroll;

    li {
      padding: 5px;

      p:nth-child(2) {
        color: #999;
        font-size: 12px;
      }

      &:hover {
        background-color: #eee;
        cursor: pointer;
      }
    }
  }
}

.address {
  margin-bottom: 10px;
  font-weight: bold;
}

.footer {
  text-align: right;
  margin: 10px 0;
}
</style>
