<template>
  <div class="self-address">
    <el-card>
      <el-button type="primary" @click="add">添加</el-button>
      <el-table
        ref="table"
        v-loading="loading"
        border
        :data="data"
        style="width: 100%; margin-top: 10px"
      >
        <el-table-column prop="addressName" label="自提点名称" min-width="120" />
        <el-table-column prop="address" label="详细地址" min-width="280" />
        <el-table-column prop="createTime" label="创建时间" min-width="120" sortable />
        <el-table-column prop="updateTime" label="修改时间" min-width="120" sortable />
        <el-table-column label="操作" width="200" align="right">
          <template #default="{ row }">
            <a class="link-text" @click="edit(row)">修改</a>
            <span class="op-split">|</span>
            <a class="link-text" @click="deleteSubmit(row)">删除</a>
          </template>
        </el-table-column>
      </el-table>
      <div class="mt_10" style="display: flex; justify-content: flex-end">
        <el-pagination
          v-model:current-page="searchForm.pageNumber"
          v-model:page-size="searchForm.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          size="small"
          @current-change="changePage"
          @size-change="changePageSize"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="modalVisible"
      :title="modalTitle"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" label-width="100px" :rules="formValidate">
        <el-form-item label="名称" prop="addressName">
          <el-input v-model="form.addressName" clearable style="width: 90%" />
        </el-form-item>
        <el-form-item label="详细地址" prop="address">
          <span>{{ form.address || "暂无地址" }}</span>
          <el-button style="margin-left: 10px" @click="openMapPicker">选择地址</el-button>
        </el-form-item>
        <el-form-item label="联系电话" prop="mobile">
          <el-input v-model="form.mobile" clearable style="width: 90%" maxlength="11" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="modalVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
    <multipleMap ref="map" @callback="getAddress" />
  </div>
</template>

<script setup lang="ts">
import { nextTick, onMounted, reactive, ref } from "vue";
import * as API_Shop from "@/api/shops";
import { validateMobile } from "@spring-breeze/shared";
import { Message, Modal } from "@/utils/message";
import multipleMap from "@/views/my-components/map/multiple-map.vue";

defineOptions({ name: "shop-address" });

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

const loading = ref(true);

const modalType = ref(0);

const modalVisible = ref(false);

const modalTitle = ref("");

const searchForm = reactive({
  pageNumber: 1,
  pageSize: 10,
});
/** 自提地址表单 */
interface PickupAddressForm {
  id?: string | number;
  addressName: string;
  center: string;
  address: string;
  mobile: string;
  longitude?: string;
  latitude?: string;
  [key: string]: unknown;
}

const form = ref<PickupAddressForm>({
  id: "",
  addressName: "",
  center: "",
  address: "",
  mobile: "",
  longitude: "",
  latitude: "",
});

const formValidate = {
  addressName: [{ required: true, message: "请输入地址名称", trigger: "blur" }],
  longitude: [{ required: true, message: "请输入地址经度", trigger: "blur" }],
  latitude: [{ required: true, message: "请输入地址纬度", trigger: "blur" }],
  mobile: [
    { required: true, message: "请输入联系电话号", trigger: "blur" },
    { validator: validateMobile, trigger: "blur" },
  ],
  address: [{ required: true, message: " ", trigger: "blur" }],
};

const submitLoading = ref(false);

const data = ref<Array<Record<string, unknown>>>([]);

const total = ref(0);

/** 打开地图选点弹窗 */
function openMapPicker(): void {
  mapRef.value?.open();
}

function init(): void {
  getDataList();
}

function changePage(v: number): void {
  searchForm.pageNumber = v;
  getDataList();
}

function changePageSize(v: number): void {
  searchForm.pageSize = v;
  getDataList();
}

function getAddress(val: AddressPicked): void {
  const data = val.data as
    | Array<{ name?: string; center?: string }>
    | { addr?: string; address?: string; position?: { lng?: number; lat?: number } };
  if (val.type === "select") {
    const list = Array.isArray(data) ? data : [];
    form.value.address = list.map((item) => item.name ?? "").join(",");
    form.value.center = list[list.length - 1]?.center ?? "";
  } else {
    const picked = Array.isArray(data) ? {} : data;
    form.value.address = picked.addr ?? picked.address ?? "";
    form.value.center = `${picked.position?.lng ?? ""},${picked.position?.lat ?? ""}`;
  }
}

function getDataList(): void {
  loading.value = true;
  API_Shop.getShopAddress(searchForm).then((res) => {
    loading.value = false;
    if (res.success) {
      const page = res.result as unknown as
        | { records?: Array<Record<string, unknown>>; total?: number }
        | undefined;
      data.value = (page?.records ?? []) as unknown as Array<Record<string, unknown>>;
      total.value = page?.total ?? 0;
    }
  });
}

function resetForm(): void {
  form.value = {
    addressName: "",
    center: "",
    address: "",
    mobile: "",
  };
}

function add(): void {
  modalType.value = 0;
  modalTitle.value = "添加自提地址";
  resetForm();
  modalVisible.value = true;
  nextTick(() => {
    formRef.value?.resetFields?.();
  });
}

function edit(v: Record<string, unknown>): void {
  modalType.value = 1;
  modalVisible.value = true;
  modalTitle.value = "修改自提地址";
  form.value.id = (v.id ?? "") as string | number;
  form.value.address = String(v.address ?? "");
  form.value.addressName = String(v.addressName ?? "");
  form.value.mobile = String(v.mobile ?? "");
  form.value.center = String(v.center ?? "");
  form.value.longitude = String(v.center ?? "").split(",")[0];
  form.value.latitude = String(v.center ?? "").split(",")[1];
}

function handleSubmit(): void {
  const elForm = formRef.value;
  if (!elForm) return;
  elForm.validate((valid: boolean) => {
    if (valid) {
      submitLoading.value = true;
      if (modalType.value === 0) {
        const params = { ...form.value };
        params.id = undefined;
        API_Shop.addShopAddress(params).then((res) => {
          submitLoading.value = false;
          if (res.success) {
            Message.success("添加成功");
            getDataList();
            modalVisible.value = false;
          }
        });
      } else {
        API_Shop.editShopAddress(form.value.id ?? "", form.value).then((res) => {
          submitLoading.value = false;
          if (res.success) {
            Message.success("修改成功");
            getDataList();
            modalVisible.value = false;
          }
        });
      }
    }
  });
}

function deleteSubmit(v: Record<string, unknown>): void {
  Modal.confirm({
    title: "确认删除",
    content: "确认删除自提地址么？",
    loading: true,
    onOk: () => {
      API_Shop.deleteShopAddress(String(v.id ?? "")).then((res) => {
        Modal.remove();
        if (res.success) {
          Message.success("此自自提地址已删除");
          init();
        }
      });
    },
  });
}

onMounted(() => {
  init();
});
</script>
<style scoped>
.link-text {
  color: #2d8cf0;
  cursor: pointer;
  text-decoration: none;
}
.op-split {
  margin: 0 8px;
  color: #dcdee2;
}
</style>
