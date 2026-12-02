<template>
  <div class="map">

    <div class="address">{{ addrContent.address }}</div>
    <div id="map-container"></div>

    <div class="search-con">
      <el-input placeholder="输入关键字搜索" id="input-map" v-model="mapSearch" />
      <ul>
        <li v-for="(tip, index) in tips" :key="index" @click="selectAddr(tip.location)">
          <p>{{ tip.name }}</p>
          <p>{{ asString(tip.district) + asString(tip.address) }}</p>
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
import { Message } from "@/utils/message";
import AMapLoader from "@amap/amap-jsapi-loader";
import { handleRegion } from "@/api/address.js";
import config from "@/config/index";
import { asArray, asDict, asNumber, asString, asVo } from "@/types/vo/common";

defineOptions({ name: "map" });

const emit = defineEmits(["getAddress"]);

const showMap = ref(false); // 地图显隐
const mapSearch = ref(""); // 地图搜索

/** 高德经纬度（SDK 回传 lng/lat） */
interface AMapLngLat {
  lng?: unknown;
  lat?: unknown;
}

/** 高德 Autocomplete 下发的一条搜索提示 */
interface AMapSearchTip {
  name?: string;
  district?: string;
  address?: string;
  location?: AMapLngLat;
}

/** 逆地理编码结果中的行政区信息 */
interface AMapAddressComponent {
  citycode?: string;
  township?: string;
}

/** PositionPicker 成功回调回传的地址结构（只声明本页读取的字段） */
interface AMapAddrContent {
  address?: string;
  regeocode?: {
    addressComponent?: AMapAddressComponent;
  };
  addr?: string;
  addrId?: unknown;
}

/** 高德 Map 实例（SDK 由 loader 动态注入，仅声明实际用到的能力） */
interface AMapMapInstance {
  addControl(control: unknown): void;
}

/** 高德 Autocomplete 实例：search 回调契约按 JSAPI 文档声明 */
interface AMapAutoCompleteInstance {
  search(
    keyword: string,
    callback: (status: string, result: { info?: string; tips?: unknown }) => void
  ): void;
}

/** AMapUI PositionPicker；env.d.ts 只声明了无参 start，实际支持传入拖拽选点坐标 */
type AMapPositionPicker = InstanceType<typeof AMapUI.PositionPicker> & {
  start(position?: number[]): void;
};

/** 高德 JSAPI 命名空间（由 loader 动态注入，只声明本页用到的构造器） */
interface AMapNamespace {
  Map: new (container: string, options: { zoom: number }) => AMapMapInstance;
  ToolBar: new () => unknown;
  Autocomplete: new (options?: { city?: string }) => AMapAutoCompleteInstance;
  PlaceSearch: new () => unknown;
  Geocoder: new (options?: { city?: string }) => unknown;
}

let map: AMapMapInstance | null = null; // 初始化地图
let autoComplete: AMapAutoCompleteInstance | null = null; // 初始化搜索方法
let geocoder: unknown = null; // 初始化地理、坐标转化（SDK 实例，本页仅创建不读取）
let positionPicker: AMapPositionPicker | null = null; // 地图拖拽选点
const tips = ref<AMapSearchTip[]>([]); //搜索关键字列表
const addrContent = ref<AMapAddrContent>({}); // 回显地址信息
const loading = ref(false); // 加载状态

watch(mapSearch, function (val) {
  searchOfMap(val);
});

function ok() {

  if (addrContent.value && addrContent.value.regeocode) {
    const component = addrContent.value.regeocode.addressComponent;
    const params = {
      cityCode: component?.citycode,
      townName: component?.township,
    };
    handleRegion(params).then((res) => {
      if (res.success) {
        addrContent.value.addr = String(asDict(res.result).name ?? "").replace(/,/g, " ");
        addrContent.value.addrId = asDict(res.result).id;
        loading.value = false;

        emit("getAddress", addrContent.value);
      }
    });
  } else {
    Message.error('未获取到坐标信息！请查看高德API配置是否正确')
  }

}

function init() {
  AMapLoader.load({
    key: config.aMapKey, // 申请好的Web端开发者Key，首次调用 load 时必填
    version: "", // 指定要加载的 JSAPI 的版本，缺省时默认为 1.4.15
    plugins: [
      "AMap.ToolBar",
      "AMap.Autocomplete",
      "AMap.PlaceSearch",
      "AMap.Geolocation",
      "AMap.Geocoder",
    ], // 需要使用的的插件列表，如比例尺'AMap.Scale'等
    AMapUI: {
      // 是否加载 AMapUI，缺省不加载
      version: "1.1", // AMapUI 缺省 1.1
      plugins: ["misc/PositionPicker"], // 需要加载的 AMapUI ui插件
    },
  })
    .then((AMap: AMapNamespace) => {
      const mapInstance: AMapMapInstance = new AMap.Map("map-container", {
        zoom: 12,
      });
      map = mapInstance;
      mapInstance.addControl(new AMap.ToolBar());
      mapInstance.addControl(new AMap.Autocomplete());
      mapInstance.addControl(new AMap.PlaceSearch());
      mapInstance.addControl(new AMap.Geocoder());

      // 实例化Autocomplete
      let autoOptions = {
        city: "全国",
      };
      autoComplete = new AMap.Autocomplete(autoOptions); // 搜索
      geocoder = new AMap.Geocoder(autoOptions);

      positionPicker = new AMapUI.PositionPicker({
        // 拖拽选点
        mode: "dragMap",
        map: mapInstance,
      });
      positionPicker.start();
      /**
       *
       * 所有回显数据，都在positionResult里面
       * 需要字段可以查找
       *
       */
      positionPicker.on("success", function (positionResult: unknown) {
        addrContent.value = asVo<AMapAddrContent>(positionResult);
      });
    })
    .catch((e: unknown) => {
      console.warn('地图组件加载失败', e);
    });
}

function searchOfMap(val: string) {
  // 地图搜索
  autoComplete?.search(val, function (status, result) {
    // 搜索成功时，result即是对应的匹配数据
    if (status == "complete" && result.info == "OK") {
      tips.value = asArray<AMapSearchTip>(result.tips);
    } else {
      tips.value = [];
    }
  });
}

function selectAddr(location?: unknown) {
  // 选择坐标：SDK 下发的 location 为 { lng, lat }，逐项收窄后再交给 PositionPicker
  const loc = asDict(location);
  const lng = asNumber(loc.lng, NaN);
  const lat = asNumber(loc.lat, NaN);
  if (!Number.isFinite(lng) || !Number.isFinite(lat)) {
    Message.warning("请选择正确点位");
    return false;
  }
  positionPicker?.start([lng, lat]);
}

onMounted(() => {
  init();
});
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
  // color: $theme_color;
  font-weight: bold;
}

.footer {
  text-align: right;
  margin: 10px 0;
}
</style>
