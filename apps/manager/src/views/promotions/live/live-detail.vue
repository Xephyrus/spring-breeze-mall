<template>
  <div>
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>视频号直播间详情</span>
          <el-button @click="handleBack">返回列表</el-button>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="直播标题">{{ detail.name || "-" }}</el-descriptions-item>
        <el-descriptions-item label="直播状态">
          <el-tag :type="statusTagType">{{ statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="主播昵称">{{ detail.anchorName || "-" }}</el-descriptions-item>
        <el-descriptions-item label="主播微信号">
          {{ detail.anchorWechat || "-" }}
        </el-descriptions-item>
        <el-descriptions-item label="直播开始时间">
          {{ formatTime(detail.startTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="直播结束时间">
          {{ formatTime(detail.endTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="视频号房间号">
          {{ detail.roomId ?? "-" }}
        </el-descriptions-item>
        <el-descriptions-item label="商品数量">
          {{ detail.roomGoodsNum ?? commodityList.length }}
        </el-descriptions-item>
        <el-descriptions-item label="是否推荐">
          <el-tag :type="detail.recommend ? 'success' : 'info'">
            {{ detail.recommend ? "是" : "否" }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatTime(detail.createTime) }}
        </el-descriptions-item>
      </el-descriptions>

      <div class="images">
        <div v-for="item in images" :key="item.label" class="image-item">
          <div class="image-label">{{ item.label }}</div>
          <el-image
            v-if="item.src"
            :src="item.src"
            fit="contain"
            style="width: 160px; height: 160px"
            @click="preview(item.src)"
          />
          <div v-else class="image-empty">未设置</div>
        </div>
      </div>

      <el-divider content-position="left">直播商品（{{ commodityList.length }}）</el-divider>
      <el-table :data="commodityList" border style="width: 100%">
        <el-table-column label="商品" min-width="240">
          <template #default="{ row }">
            <div class="goods-cell">
              <el-image :src="row.goodsImage" fit="contain" style="width: 48px; height: 48px" />
              <span>{{ row.name || "-" }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="价格" min-width="180">
          <template #default="{ row }">
            <!-- priceType：1 单价格；2 价格区间；3 划线价 -->
            <template v-if="row.priceType === 2">
              {{ unitPrice(row.price, "￥") }} 至 {{ unitPrice(row.price2, "￥") }}
            </template>
            <template v-else-if="row.priceType === 3">
              {{ unitPrice(row.price, "￥") }}
              <span class="original-price">{{ unitPrice(row.price2, "￥") }}</span>
            </template>
            <template v-else>{{ unitPrice(row.price, "￥") }}</template>
          </template>
        </el-table-column>
        <el-table-column prop="skuId" label="SKU ID" min-width="200" />
      </el-table>
      <el-empty v-if="!commodityList.length" description="该直播间没有关联商品" />
    </el-card>

    <el-dialog v-model="imageVisible" title="查看图片" width="600px">
      <img v-if="imageVisible" alt="预览图片" :src="imageSrc" style="width: 100%" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
/**
 * 视频号直播间详情（`/broadcast/studio/{studioId}`）。
 *
 * 与「直播管理」（`views/live/*`，对应 `/live/room/**`）是两套功能：
 * 这里是微信视频号的 studio，字段（主播昵称/微信号、分享卡片、视频号房间号）来自 `StudioVO`。
 *
 * 原实现的问题：字段全手写、类型宽松，模板里访问了 `Commodity` 上并不存在的 `thumbnail` / `quantity`，
 * 「库存」列永远空白；还有一个点了没反应的「保存」按钮（`createLives()` 是空函数）。
 * 本次按契约重写为只读详情页。
 */
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { getLiveInfo } from "@/api/promotion";
import { unitPrice } from "@/utils/filters";
import type { components } from "@spring-breeze/shared/contracts/manager";

type StudioVO = components["schemas"]["StudioVO"];
type Commodity = components["schemas"]["Commodity"];

const route = useRoute();
const router = useRouter();

const loading = ref(false);
const detail = ref<StudioVO>({});
const commodityList = computed<Commodity[]>(() => detail.value.commodityList ?? []);

const statusText = computed(() => {
  if (detail.value.status === "NEW") return "未开始";
  if (detail.value.status === "START") return "直播中";
  if (detail.value.status) return "已结束";
  return "-";
});

const statusTagType = computed(() => {
  if (detail.value.status === "NEW") return "primary";
  if (detail.value.status === "START") return "success";
  return "warning";
});

const images = computed(() => [
  { label: "分享卡片封面", src: detail.value.feedsImg },
  { label: "直播间背景图", src: detail.value.coverImg },
  { label: "直播间分享图", src: detail.value.shareImg },
]);

/** 时间可能是秒级时间戳（数字或数字字符串），也可能是 ISO 串 */
function formatTime(value?: string | number): string {
  if (value === undefined || value === null || value === "") return "-";
  const text = String(value);
  if (/^\d+$/.test(text)) {
    const seconds = text.length >= 13 ? Number(text) / 1000 : Number(text);
    return new Date(seconds * 1000).toLocaleString("zh-CN", { hour12: false });
  }
  const parsed = new Date(text);
  return Number.isNaN(parsed.getTime()) ? text : parsed.toLocaleString("zh-CN", { hour12: false });
}

const imageVisible = ref(false);
const imageSrc = ref("");

function preview(src: string) {
  imageSrc.value = src;
  imageVisible.value = true;
}

// 该页面没有配套的列表页（`promotions/live/live.vue` 未注册路由），所以用浏览历史回退
function handleBack() {
  router.back();
}

onMounted(() => {
  const studioId = route.query.id;
  if (!studioId) {
    ElMessage.error("缺少直播间ID");
    return;
  }
  loading.value = true;
  getLiveInfo(studioId as string).then((res) => {
    loading.value = false;
    if (res.success && res.result) {
      detail.value = res.result;
    }
  });
});
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.images {
  display: flex;
  gap: 24px;
  margin-top: 20px;
}

.image-label {
  margin-bottom: 8px;
  color: #606266;
}

.image-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 160px;
  height: 160px;
  color: #c0c4cc;
  border: 1px dashed #dcdfe6;
}

.goods-cell {
  display: flex;
  gap: 8px;
  align-items: center;
}

.original-price {
  margin-left: 8px;
  color: #909399;
  text-decoration: line-through;
}
</style>
