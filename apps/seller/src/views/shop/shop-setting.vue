<template>
  <div class="search">
    <el-card style="margin-left: 10px">
      <el-tabs v-model="type">
        <el-tab-pane label="基本信息" name="INFO">
          <el-form ref="formRef" :model="form" label-width="100px" :rules="formValidate">
            <el-form-item label="店铺名称">
              <el-input v-model="storeName" disabled clearable style="width: 20%" />
            </el-form-item>
            <el-form-item label="店铺地址" prop="storeAddressPath">
              <span>{{ form.storeAddressPath }}</span>
              <el-button style="margin-left: 10px" @click="handleChangeAddress('storeAddress')">
                选择
              </el-button>
            </el-form-item>
            <el-form-item label="详细地址" prop="shopAddressDetail">
              <el-input
                v-model="form.storeAddressDetail"
                clearable
                style="width: 20%"
                maxlength="50"
              />
            </el-form-item>
            <el-form-item label="店铺LOGO">
              <upload-pic-thumb v-model="form.storeLogo" :multiple="false"></upload-pic-thumb>
            </el-form-item>
            <el-form-item label="店铺简介" prop="content" class="wangEditor">
              <el-input
                type="textarea"
                :rows="8"
                v-model="form.storeDesc"
                style="width: 30%"
              ></el-input>
            </el-form-item>
            <el-form-item label="店铺楼层" prop="content" class="wangEditor">
              <el-switch
                :model-value="form.pageShow"
                @update:model-value="(v) => (form.pageShow = Boolean(v))"
                @change="pageShow"
              />
              <span class="desc">店铺楼层装修是否开启，开启后移动端PC端将会自动展示装修的内容</span>
            </el-form-item>
            <el-form-item label="开启自提" prop="content" class="wangEditor">
              <el-switch
                :model-value="form.selfPickFlag"
                @update:model-value="(v) => (form.selfPickFlag = Boolean(v))"
                @change="changeSelfPickFlag"
              />
              <span class="desc">店铺是否开启自提功能</span>
            </el-form-item>
            <el-form-item>
              <el-button
                @click="handleSubmit"
                :loading="submitLoading"
                type="primary"
                style="margin-right: 5px"
              >
                修改
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <multipleMap ref="mapRef" @callback="callbackAddress" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import * as API_Shop from "@/api/shops";
import { validateMobile } from "@spring-breeze/shared";
import uploadPicThumb from "@/views/my-components/breeze/upload-pic-thumb.vue";
import multipleMap from "@/views/my-components/map/multiple-map.vue";
import Cookies from "js-cookie";
import util from "@/libs/util.js";
import { Message } from "@/utils/message";

import { COOKIE_KEYS } from "@/constants/storage-keys";
defineOptions({ name: "shop-setting" });

const currentKey = ref(""); // 存储当前点击地址的key
const type = ref<string | number>("INFO");

const storeName = ref(""); // 店铺名称

/** 店铺信息表单 */
interface ShopInfoForm {
  storeName?: string;
  storeLogo?: string;
  storeAddressPath: string; // 店铺地址中文
  storeCenter: string; // 经度 + 纬度
  longitude: string; // 经度
  latitude: string; // 纬度
  storeAddressDetail: string; // 详细地址
  storeAddressIdPath: string; // 地址
  storeDesc: string; // 店铺描述
  pageShow: boolean;
  selfPickFlag: boolean;
  [key: string]: unknown;
}

const form = ref<ShopInfoForm>({
  storeName: "",
  storeLogo: "",
  storeAddressPath: "", // 店铺地址中文
  storeCenter: "", // 经度 + 纬度
  longitude: "", // 经度
  latitude: "", // 纬度
  storeAddressDetail: "", // 详细地址
  storeAddressIdPath: "", // 地址
  storeDesc: "", // 店铺描述
  pageShow: false,
  selfPickFlag: false,
});

// 表单验证规则
const formValidate = {
  addressName: [
    {
      required: true,
      message: "请输入地址名称",
      trigger: "blur",
    },
  ],
  longitude: [
    {
      required: true,
      message: "请输入地址经度",
      trigger: "blur",
    },
  ],
  latitude: [
    {
      required: true,
      message: "请输入地址纬度",
      trigger: "blur",
    },
  ],
  mobile: [
    {
      required: true,
      message: "请输入地址纬度",
      trigger: "blur",
    },
    {
      validator: validateMobile,
      trigger: "blur",
    },
  ],
  storeAddressDetail: [
    {
      required: true,
      message: "请输入详细地址",
      trigger: "blur",
    },
  ],
};

const submitLoading = ref(false);

/** Element Plus 表单实例 */
interface FormInstanceLike {
  validate: (callback: (valid: boolean) => void) => void;
  resetFields?: () => void;
}

/** 行政区/地图选择器实例 */
interface MapPickerInstance {
  open: () => void;
}

/** 地址选择结果 */
interface AddressPicked {
  type: string;
  data?: unknown;
  [key: string]: unknown;
}

const formRef = ref<FormInstanceLike | null>(null);

const mapRef = ref<MapPickerInstance | null>(null);

// 回调地址
function callbackAddress(val: AddressPicked): void {
  const list = (Array.isArray(val.data) ? val.data : []) as Array<{
    name?: string;
    id?: string | number;
    center?: string;
  }>;
  const picked = (Array.isArray(val.data) ? {} : (val.data ?? {})) as {
    addr?: string;
    address?: string;
    addrId?: string | number;
    position?: { lng?: number; lat?: number };
  };
  if (val.type === "select") {
    const paths = list.map((item) => item.name ?? "").join(",");
    const ids = list.map((item) => item.id ?? "").join(",");

    if (currentKey.value === "storeAddress") {
      form.value.storeAddressPath = paths;
      form.value.storeAddressIdPath = ids;
      form.value.storeCenter = list[list.length - 1]?.center ?? "";
    }
  } else {
    if (currentKey.value === "storeAddress" || currentKey.value === "storeAddressstoreAddress") {
      form.value.storeAddressPath = String(picked.addr ?? "");
      form.value.storeAddressIdPath = String(picked.addrId ?? "");
      form.value.storeCenter = `${picked.position?.lng ?? ""},${picked.position?.lat ?? ""}`;
    }
  }
}

// 修改地址
function handleChangeAddress(key: string): void {
  currentKey.value = key;
  mapRef.value?.open();
}

// 初始化数据
function init() {
  getShopInfo();
}

// 获取店铺信息
function getShopInfo(): void {
  API_Shop.getShopInfo().then((res) => {
    if (res.success && res.result) {
      const detail = res.result as unknown as ShopInfoForm;
      form.value = { ...form.value, ...detail };
      storeName.value = String(detail.storeName ?? "");
      form.value.storeCenter = String(detail.storeCenter ?? "");
      Cookies.set(
        COOKIE_KEYS.userInfoSeller,
        JSON.stringify(util.pickSellerProfile(res.result as Partial<Record<string, unknown>>)),
      );
    }
  });
}

function pageShow(val: string | number | boolean): void {
  form.value.pageShow = Boolean(val);
}

function changeSelfPickFlag(item: string | number | boolean): void {
  if (item) {
    form.value.selfPickFlag = Boolean(item);
  }
}

// 提交保存
function handleSubmit(): void {
  const elForm = formRef.value;
  if (!elForm) return;
  elForm.validate((valid: boolean) => {
    if (valid) {
      submitLoading.value = true;
      API_Shop.saveShopInfo(form.value).then((res) => {
        submitLoading.value = false;
        if (res.success) {
          Message.success("修改成功");
          getShopInfo();
        }
      });
    }
  });
}

onMounted(() => {
  init();
});
</script>
<style scoped lang="scss">
.desc {
  margin-left: 10px;
  color: #999;
}
</style>
