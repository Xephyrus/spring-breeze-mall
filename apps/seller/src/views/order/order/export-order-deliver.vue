<template>
  <el-card>
    <div class="step-list">
      <div
        v-for="(item, index) in stepList"
        :key="index"
        class="step-item"
        :class="{ active: item.checked }"
        @click="handleCheckStep(item)"
      >
        <img class="img" :src="item.img" alt="" />
        <div>
          <h2>{{ item.title }}</h2>
        </div>
      </div>
    </div>

    <div v-for="(item, index) in stepList" :key="'step-' + index">
      <div v-if="item.checked && index === 0" class="tpl">
        <el-button @click="downLoad">下载导入模板</el-button>
      </div>
      <div v-if="item.checked && index === 1" class="tpl">
        <el-upload
          drag
          name="files"
          style="width: 50%; height: 400px"
          accept="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet, application/vnd.ms-excel"
          :action="action"
          :headers="accessToken"
          :before-upload="handleUpload"
          :show-file-list="false"
        >
          <el-icon :size="102" style="color: #3399ff"><UploadFilled /></el-icon>
          <h2>选择或拖拽文件上传</h2>
        </el-upload>
      </div>
      <div v-if="item.checked && index === 2" class="tpl success">
        <h1>发货完成</h1>
        <div>
          <el-button class="btn" @click="close">关闭页面</el-button>
          <el-button class="btn" type="primary" @click="navigationToGoodsOrder">商品订单</el-button>
        </div>
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { UploadFilled } from "@element-plus/icons-vue";
import { downLoadDeliverExcel, uploadDeliverExcel } from "@/api/order";
import { baseUrl } from "@/libs/axios.js";
import { getStore } from "@spring-breeze/shared";
import { useAppStore } from "@/stores/app";
import downloadImg from "@/assets/download.png";
import uploadImg from "@/assets/upload.png";
import successImg from "@/assets/success.png";

import { STORAGE_KEYS } from "@/constants/storage-keys";

const appStore = useAppStore();

const router = useRouter();

/** 步骤项 */
interface StepItem {
  img: string;
  title: string;
  checked: boolean;
}

const file = ref<File | string>("");

const action = baseUrl + "/order/order/batchDeliver";

const accessToken = ref<{ accessToken?: unknown }>({});

const stepList = ref<StepItem[]>([
  {
    img: downloadImg,
    title: "1.下载批量发货导入模板",
    checked: true,
  },
  {
    img: uploadImg,
    title: "2.上传数据",
    checked: false,
  },
  {
    img: successImg,
    title: "3.完成",
    checked: false,
  },
]);

onMounted(() => {
  accessToken.value.accessToken = getStore(STORAGE_KEYS.accessToken);
});

function handleCheckStep(val: StepItem): void {
  if (val.title.search("3") === -1) {
    stepList.value.forEach((item) => {
      item.checked = false;
    });
    val.checked = true;
  }
}

function handleUpload(uploadFile: File): boolean {
  file.value = uploadFile;
  void upload();
  return false;
}

function navigationToGoodsOrder() {
  router.push({ path: "/order/order-list" });
}

function close() {
  appStore.removeTag("export-order-deliver");
  localStorage.storeOpenedList = JSON.stringify(appStore.storeOpenedList);
  router.go(-1);
}

async function upload(): Promise<void> {
  const fd = new FormData();
  fd.append("files", file.value as Blob);
  const res = await uploadDeliverExcel(fd as unknown as Record<string, unknown>);
  if (res.success) {
    stepList.value.forEach((item) => {
      item.checked = false;
    });
    stepList.value[2].checked = true;
  }
}

function downLoad(): void {
  downLoadDeliverExcel({})
    .then((res) => {
      const blob = new Blob([res as unknown as BlobPart], {
        type: "application/vnd.ms-excel;charset=utf-8",
      });
      if ("download" in document.createElement("a")) {
        const link = document.createElement("a");
        link.download = "批量发货导入模板.xls";
        link.style.display = "none";
        link.href = URL.createObjectURL(blob);
        document.body.appendChild(link);
        link.click();
        URL.revokeObjectURL(link.href);
        document.body.removeChild(link);
      } else {
        // 旧版 IE/Edge 专有 API，标准库里没有声明
        (
          navigator as unknown as {
            msSaveBlob?: (blob: Blob, name: string) => void;
          }
        ).msSaveBlob?.(blob, "批量发货导入模板.xls");
      }
    })
    .catch(() => {});
}
</script>

<style lang="scss" scoped>
.step-list {
  width: 80%;
  min-width: 500px;
  max-width: 1160px;
  margin: 0 auto;
  display: flex;
  padding: 40px;
  justify-content: space-between;
}
h2 {
  text-align: center;
  margin: 10px 0;
}
.tpl {
  margin: 50px 0;
  display: flex;
  justify-content: center;
}
.active {
  background: #efefef;
  border-radius: 0.8em;
}
.step-item {
  width: 100%;
  padding: 0 20px;
  display: flex;
  align-items: center;
  flex-direction: column;
  justify-content: center;
  transition: 0.35s;
  cursor: pointer;
}
img {
  width: 100px;
  height: 100px;
}
.success {
  align-items: center;
  flex-direction: column;
  > h1 {
    font-size: 28px;
    margin: 10px;
  }
  :deep(.btn) {
    margin: 10px;
  }
}
</style>
