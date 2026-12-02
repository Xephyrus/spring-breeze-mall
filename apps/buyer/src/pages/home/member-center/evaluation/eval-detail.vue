<template>
  <div class="add-eval">
    <UserCenterLayout>
      <div class="order-card status-card" v-if="orderGoods.goodsName || orderGoods.content">
        <div class="status-head">
          <div class="status-main">
            <el-tag :type="gradeTagType" effect="dark">{{ gradeText }}</el-tag>
            <p class="status-sn">评价时间：{{ orderGoods.createTime }}</p>
          </div>
        </div>
        <div class="goods-row" v-if="orderGoods.goodsName">
          <img
            :src="orderGoods.goodsImage"
            loading="lazy"
            decoding="async"
            alt=""
            @click="goGoodsDetail(orderGoods.skuId, orderGoods.goodsId)"
            @error="hideBrokenImage"
          />
          <div class="goods-name" @click="goGoodsDetail(orderGoods.skuId, orderGoods.goodsId)">
            {{ orderGoods.goodsName }}
          </div>
        </div>
      </div>

      <div class="order-card">
        <h3>物流服务评价</h3>
        <div class="rate-list">
          <div class="rate-row">
            <span>物流评价</span>
            <el-rate
              disabled
              :model-value="Number(orderGoods.deliveryScore) || 0"
              :colors="rateThemeColors"
              class="theme-rate"
            />
          </div>
          <div class="rate-row">
            <span>服务评价</span>
            <el-rate
              disabled
              :model-value="Number(orderGoods.serviceScore) || 0"
              :colors="rateThemeColors"
              class="theme-rate"
            />
          </div>
          <div class="rate-row">
            <span>描述评价</span>
            <el-rate
              disabled
              :model-value="Number(orderGoods.descriptionScore) || 0"
              :colors="rateThemeColors"
              class="theme-rate"
            />
          </div>
        </div>
      </div>

      <div class="order-card">
        <h3>评价内容</h3>
        <p class="eval-text">{{ orderGoods.content || "暂无评价内容" }}</p>
        <div class="image-list" v-if="imageList.length">
          <img
            v-for="(img, index) in imageList"
            :key="index"
            :src="img"
            loading="lazy"
            decoding="async"
            alt=""
            @click="handleView(img)"
          />
        </div>
      </div>

      <div class="order-card" v-if="orderGoods.reply || orderGoods.replyImage">
        <h3>商家回复</h3>
        <p class="eval-text" v-if="orderGoods.reply">{{ orderGoods.reply }}</p>
        <div class="image-list" v-if="replyImageList.length">
          <img
            v-for="(img, index) in replyImageList"
            :key="index"
            :src="img"
            loading="lazy"
            decoding="async"
            alt=""
            @click="handleView(img)"
          />
        </div>
      </div>

      <el-dialog title="查看图片" v-model="visible" width="640px">
        <img
          :src="previewImage"
          loading="lazy"
          decoding="async"
          v-if="visible"
          class="preview-img"
          alt=""
        />
      </el-dialog>
    </UserCenterLayout>
  </div>
</template>
<script setup lang="ts">
import type { Id, OrderItem, OrderRow } from "@/types/vo/common";
import { asString, asVo } from "@/types/vo/common";
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { evaluationDetail } from "@/api/member.js";

/** 评价详情（接口按订单商品直出评分、图片与商家回复） */
interface EvalDetailRow extends OrderItem {
  grade?: string;
  content?: string;
  goodsImage?: string;
  images?: string;
  reply?: string;
  replyImage?: string;
  createTime?: string;
  deliveryScore?: number | string;
  serviceScore?: number | string;
  descriptionScore?: number | string;
}

const route = useRoute();

const router = useRouter();

const order = ref<OrderRow>({}); // 订单详情
const orderGoods = ref<EvalDetailRow>({}); // 订单商品 / 评价详情
const visible = ref(false); // 图片预览
const previewImage = ref(""); // 预览图片链接
const loading = ref(false); // 加载状态
// el-rate SVG 通过 colors 写入 fill-color，跟随平台主题色
const rateThemeColors = ref<string[]>([
  "var(--theme-color)",
  "var(--theme-color)",
  "var(--theme-color)",
]);

/** 图片字段是逗号分隔字符串，拆成数组供模板遍历 */
const imageList = computed(() =>
  orderGoods.value.images ? orderGoods.value.images.split(",").filter(Boolean) : [],
);

const replyImageList = computed(() =>
  orderGoods.value.replyImage ? orderGoods.value.replyImage.split(",").filter(Boolean) : [],
);

/** el-tag 的 type 只接受固定的语义色 */
type TagType = "success" | "warning" | "info";

const gradeText = computed(() => {
  const map: Record<string, string> = { GOOD: "好评", MODERATE: "中评", WORSE: "差评" };
  return map[asString(orderGoods.value.grade)] || "评价详情";
});

const gradeTagType = computed<TagType>(() => {
  const map: Record<string, TagType> = { GOOD: "success", MODERATE: "warning", WORSE: "info" };
  return map[asString(orderGoods.value.grade)] || "info";
});

function getDetail() {
  // 获取评价详情
  evaluationDetail(String(route.query.id ?? "")).then((res) => {
    if (res.success) orderGoods.value = asVo<EvalDetailRow>(res.result);
  });
}

function hideBrokenImage(event: Event) {
  // 商品图加载失败时隐藏
  const target = event.target;
  if (target instanceof HTMLElement) target.style.visibility = "hidden";
}

function goGoodsDetail(skuId?: Id, goodsId?: Id) {
  // 跳转商品详情
  let routerUrl = router.resolve({
    path: "/goods-detail",
    query: { skuId, goodsId },
  });
  window.open(routerUrl.href, "_blank");
}

function handleView(name: string) {
  // 预览图片
  previewImage.value = name;
  visible.value = true;
}

onMounted(() => {
  getDetail();
});
</script>
<style lang="scss" scoped>
.add-eval {
  color: #333;
}

.order-card {
  margin-top: 16px;
  padding: 16px 20px;
  border: 1px solid #eee;
  border-radius: 8px;
  background: #fff;

  h3 {
    margin: 0 0 12px;
    font-size: 16px;
    font-weight: 600;
    color: #333;
    line-height: 24px;
  }
}

.status-card {
  margin-top: 0;
}

.status-sn {
  margin: 6px 0 0;
  color: #171a26;
  font-size: 14px;
  line-height: 22px;

  span {
    margin-left: 16px;
  }
}

.goods-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 16px;
  padding: 12px;
  background: #fafafa;
  border-radius: 8px;

  img {
    width: 64px;
    height: 64px;
    object-fit: cover;
    border: 1px solid #f0f0f0;
    background: #f5f5f5;
    flex-shrink: 0;
    cursor: pointer;
  }
}

.goods-name {
  color: #333;
  font-size: 16px;
  line-height: 22px;
  word-break: break-all;
  cursor: pointer;

  &:hover {
    color: $theme_color;
  }
}

.rate-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 32px;
}

.rate-row {
  display: flex;
  align-items: center;
  min-width: 180px;
  color: #171a26;
  font-size: 14px;
  line-height: 22px;

  span {
    width: 72px;
    flex-shrink: 0;
  }
}

.rate-row :deep(.theme-rate.el-rate) {
  --el-rate-fill-color: #{$theme_color};
  --el-rate-disabled-fill-color: #{$theme_color};
  height: 22px;
}

:deep(.theme-rate .el-rate__icon.is-active) {
  color: $theme_color !important;
}

.eval-text {
  margin: 0;
  color: #171a26;
  font-size: 14px;
  line-height: 22px;
  white-space: pre-wrap;
  word-break: break-all;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 12px;

  img {
    width: 88px;
    height: 88px;
    object-fit: cover;
    border: 1px solid #f0f0f0;
    border-radius: 6px;
    cursor: pointer;
  }
}

.preview-img {
  display: block;
  width: 100%;
}
</style>
