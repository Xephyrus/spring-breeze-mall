<template>
  <div class="point-mall">
    <TopBar></TopBar>
    <SearchHeader></SearchHeader>
    <div class="mall-container">
      <div class="mall-header">
        <el-tabs v-model="mallTab" class="mall-tabs">
          <el-tab-pane label="积分商品" name="goods" />
          <el-tab-pane label="积分兑券" name="coupons" />
        </el-tabs>
        <el-select
          v-if="mallTab === 'goods'"
          v-model="cateId"
          size="small"
          class="cate-select-con"
          placeholder="全部分类"
          @change="selectCate"
        >
          <el-option
            v-for="cate in cateList"
            :key="cate.id"
            :label="cate.name"
            :value="cate.id ?? ''"
          />
        </el-select>
      </div>
      <PointsCouponMall v-if="mallTab === 'coupons'" />
      <div v-show="mallTab === 'goods'">
        <!-- 列表 -->
        <div class="goods-list">
          <empty v-if="goodsList.length === 0" />
          <div
            v-else
            class="goods-show-info"
            v-for="(item, index) in goodsList"
            :key="index"
            @click="goGoodsDetail(item.id)"
          >
            <div class="goods-show-img">
              <img :src="itemThumbnail(item)" loading="lazy" decoding="async" />
            </div>
            <div class="goods-show-price">
              <span>
                <span class="seckill-price text-danger">{{ item.points }}积分</span>
              </span>
            </div>
            <div class="goods-show-detail">
              <span>{{ itemGoodsName(item) }}</span>
            </div>
            <div class="goods-show-num">
              已有
              <span>{{ item.commentNum || 0 }}</span>
              人评价
            </div>
            <div class="goods-show-seller">
              <span>{{ item.storeName }}</span>
            </div>
          </div>
        </div>
        <div v-if="total > 0" class="page-size">
          <el-pagination
            v-model:current-page="params.pageNumber"
            v-model:page-size="params.pageSize"
            :total="total"
            @current-change="changePageNum"
            @size-change="changePageSize"
            layout="total, sizes, prev, pager, next"
          ></el-pagination>
        </div>
      </div>
    </div>
    <BaseFooter></BaseFooter>
  </div>
</template>
<script setup lang="ts">
import { asPage } from "@/types/vo/common";
import type { CategoryNode, PageQuery, PointGoodsRow } from "@/types/vo/common";
import { onMounted, reactive, ref } from "vue";
import TopBar from "@/components/index-decorate/components/top-bar.vue";
import SearchHeader from "@/components/index-decorate/components/search-header.vue";
import { useRoute, useRouter } from "vue-router";
import { pointGoods, pointGoodsCategory } from "@/api/promotion.js";
import PointsCouponMall from "./points-coupon-mall.vue";

const mallTab = ref<string | number>("goods");

const route = useRoute();

const router = useRouter();

const goodsList = ref<PointGoodsRow[]>([]); // 积分商品列表
const cateList = ref<CategoryNode[]>([
  {
    // 商品分类
    name: "全部分类",
    id: 0,
  },
]); // 积分分类列表
// 商品列表请求参数
const params = reactive<PageQuery>({
  pageNumber: 1,
  pageSize: 20,
  pointsGoodsCategoryId: "",
});

const total = ref(0); // 商品总数
const cateId = ref(""); // 店铺分类id

onMounted(() => {
  params.pointsGoodsCategoryId = String(route.query.categoryId ?? "");
  cateId.value = String(route.query.categoryId ?? "");
  getList();
  getCate();
});

/** 列表 API 返回 PointsGoods（thumbnail/goodsName 在顶层）；详情 API 才有 goodsSku */
function itemThumbnail(item: PointGoodsRow) {
  return item?.goodsSku?.thumbnail || item?.thumbnail || "";
}

function itemGoodsName(item: PointGoodsRow) {
  return item?.goodsSku?.goodsName || item?.goodsName || "";
}

// 获取列表
function getList() {
  pointGoods(params).then((res) => {
    if (res.success) {
      const page = asPage<PointGoodsRow>(res.result);
      goodsList.value = page.records || [];
      total.value = page.total || 0;
    }
  });
}

// 获取分类
function getCate() {
  pointGoodsCategory(params).then((res) => {
    if (res.success) {
      cateList.value.push(...(asPage<CategoryNode>(res.result).records || []));
    }
  });
}

// 选择商品分类
function selectCate(val: unknown) {
  const nextCateId =
    typeof val === "string" || typeof val === "number" ? (val === 0 ? "" : val) : "";
  params.pageNumber = 1;
  params.pointsGoodsCategoryId = nextCateId;
  getList();
  router.push({ query: nextCateId ? { categoryId: nextCateId } : {} });
}

// 跳转商品详情
function goGoodsDetail(id: PointGoodsRow["id"]) {
  router.push({ path: "/point-goods-detail", query: { id } });
  // let routerUrl = router.resolve({
  //   path: '/point-goods-detail',
  //   query: {id}
  // })
  // window.open(routerUrl.href, '_blank')
}

// 修改页码
function changePageNum(val: number) {
  params.pageNumber = val;
  getList();
}

// 修改页数
function changePageSize(val: number) {
  params.pageNumber = 1;
  params.pageSize = val;
  getList();
}
</script>
<style lang="scss" scoped>
.mall-container {
  max-width: 1200px;
  margin: 16px auto 24px;
  background: #fff;
  border-radius: 10px;
  padding: 12px 24px 24px;
  box-sizing: border-box;
}
.mall-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  border-bottom: 1px solid #e4e7ed;
  margin-bottom: 16px;
}
.mall-tabs {
  flex: 1;
}
.mall-tabs :deep(.el-tabs__header) {
  margin-bottom: 0;
}
.mall-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}
@import "@/styles/goods-list.scss";
.goods-list,
.page-size {
  width: 100%;
}
.seckill-price {
  font-size: 18px;
}
.point-mall {
  position: relative;
}
.category {
  width: 1200px;
  margin: 0 auto;
  display: flex;
  height: 30px;
  line-height: 30px;
  background-color: #005aa0;
  color: #fff;
  li {
    margin: 0 10px;
    &:hover {
      cursor: pointer;
      color: $theme_color;
    }
  }

  .selected-cate {
    color: $theme_color;
  }
}
.page-size {
  width: 1200px;
  margin: 10px auto;
  display: flex;
  justify-content: flex-end;
}
.promotion-decorate::before,
.promotion-decorate::after {
  background-image: url("/src/assets/images/sprite@2x.png");
}
.cate-select-con {
  width: 150px;
  flex-shrink: 0;
}
</style>
