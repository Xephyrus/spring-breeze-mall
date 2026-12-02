<template>
  <div class="goods-detail-page">
    <TopBar></TopBar>
    <SearchHeader></SearchHeader>
    <div class="shop-item-path">
      <div class="shop-nav-container">
        <el-breadcrumb>
          <el-breadcrumb-item to="/">首页</el-breadcrumb-item>
          <el-breadcrumb-item
            v-for="(item, index) in categoryBar"
            :to="goGoodsList(index)"
            :key="index"
          >
            {{ item.name }}
          </el-breadcrumb-item>
        </el-breadcrumb>
      </div>
    </div>

    <!-- 商品信息展示 -->
    <ShowGoods @handleClickSku="targetClickSku" v-if="goodsMsg.data" :detail="goodsMsg"></ShowGoods>
    <!-- 商品详细展示 -->
    <ShowGoodsDetail v-if="goodsMsg.data" :detail="goodsMsg"></ShowGoodsDetail>

    <empty _Title="当前商品已下架" v-if="takeDownSale">
      <div class="sale-btn">
        <el-button size="small" class="mr_10" @click="target('/')">返回首页</el-button>
        <el-button size="small" @click="target('goodsList')">返回商品列表</el-button>
      </div>
    </empty>
    <el-skeleton size="large" fix v-if="isLoading"></el-skeleton>
    <BaseFooter></BaseFooter>
  </div>
</template>

<script setup lang="ts">
defineOptions({ name: "goods-detail" });
import { ref, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { Message } from "@/utils/message";
import storage from "@/plugins/storage.js";
import TopBar from "@/components/index-decorate/components/top-bar.vue";
import SearchHeader from "@/components/index-decorate/components/search-header.vue";
import ShowGoods from "@/components/goods-detail/show-goods.vue";
import empty from "@/components/empty/main.vue";
import ShowGoodsDetail from "@/components/goods-detail/show-goods-detail.vue";
import { goodsSkuDetail } from "@/api/goods";
import { getGoodsDistribution } from "@/api/member";
import { asVo } from "@/types/vo/common";
import type { CategoryNode, GoodsSku } from "@/types/vo/common";
import type { Query } from "@/types/api";

const route = useRoute();

const router = useRouter();

const goodsMsg = ref<GoodsSku>({}); // 商品信息（含 data 包装）
const isLoading = ref(false); // 加载状态
const categoryBar = ref<CategoryNode[]>([]); // 分类
const takeDownSale = ref(false); // 是否下架

// 跳转首页或商品页面
function target(url: string) {
  router.push({ path: url });
}

// 点击规格
function targetClickSku(val: Query) {
  getGoodsDetail(val);
}

// 获取商品详情
function getGoodsDetail(val?: Query) {
  isLoading.value = true;
  const params: Query = val || route.query;

  // 分销员id（URL 优先，其次取本地缓存）
  const distributionId = params.distributionId
    ? params.distributionId
    : storage.getItem("distributionId");
  // 如果有分销信息
  if (distributionId) {
    // 先存储
    storage.setItem("distributionId", String(distributionId));
    // 绑定分销关系（getGoodsDistribution 的入参是路径里的分销 id）
    getGoodsDistribution(String(distributionId)).then((res) => {
      // 绑定成功，则清除关系
      if (res.success) {
        storage.removeItem("distributionId");
      }
    });
  }

  goodsSkuDetail(params)
    .then((res) => {
      isLoading.value = false;
      if (res.success) {
        const detail = asVo<GoodsSku>(res.result);
        const cateName = detail.categoryName;
        const cateId = String(detail.data?.categoryPath ?? "").split(",");
        const cateArr: CategoryNode[] = [];
        cateId.forEach((e, index) => {
          // 插入分类id和name
          cateArr.push({
            id: e,
            name: cateName ? cateName[index] : "",
          });
        });
        categoryBar.value = cateArr;
        // 详情模板统一从 data 读取，接口未带介绍时补空串，避免模板取空
        if (detail.data && !detail.data.intro) {
          detail.data.intro = "";
        }
        goodsMsg.value = detail;
      } else {
        Message.error(res.message);
        isLoading.value = false;
      }
    })
    .catch((e) => {
      isLoading.value = false;
      if (e.code === 11001) {
        takeDownSale.value = true;
      }
    });
}

function goGoodsList(currIndex: number) {
  // 跳转商品列表
  // 面包屑前缀类目 id 拼成列表查询的 categoryId（与原有拼接结果保持一致）
  const arr: string[] = [];
  categoryBar.value.forEach((e, index) => {
    if (index <= currIndex) {
      arr.push(String(e.id ?? ""));
    }
  });
  return {
    path: "/goods-list",
    query: { categoryId: arr.toString() },
  };
}

// 初始化（原 created 钩子逻辑）
getGoodsDetail();

onMounted(() => {
  window.scrollTo(0, 0);
});
</script>
<style scoped lang="scss">
.goods-detail-page {
  background: #f5f5f5;
}

.shop-item-path {
  height: 44px;
  background: transparent;
  color: #666;
}

.shop-nav-container {
  width: 1200px;
  height: 100%;
  margin: 0 auto;
  position: relative;
  display: flex;
  align-items: center;

  :deep(.el-breadcrumb) {
    line-height: 1;
    font-size: 14px;
  }

  :deep(.el-breadcrumb__inner) {
    color: #666;
    font-weight: 400;
  }

  :deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
    color: #171a26;
  }
}
.sale-btn {
  margin: 10px 0;
}
</style>
