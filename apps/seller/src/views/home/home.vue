<template>
  <div>
    <el-dialog v-model="noticeFlage" :title="noticesDetail.title">
      <div
        v-if="noticesDetail"
        class="noticesDetail"
        v-html="$sanitizeHtml(noticesDetail.content)"
      ></div>
    </el-dialog>
    <div class="box flex">
      <div class="box-left">
        <div class="card shop flex">
          <div>
            <h4>
              Hi,
              <span style="margin-left: 5px">{{ userData.nickName }}</span>
            </h4>
            <img class="shop-logo" :src="userData.storeLogo || defaultLogo" alt="" />
          </div>
          <div class="shop-box">
            <div class="box-item">
              <div>店铺名称：{{ userData.storeName || "暂无" }}</div>
            </div>
            <div class="box-item">
              <div>店铺状态：{{ userData.storeDisable === "OPEN" ? "开启中" : "关闭" }}</div>
            </div>
            <div class="box-item" @click="im()">
              <el-button type="warning" :loading="load">点击登录客服</el-button>
            </div>
          </div>

          <div class="rate-box">
            <div>
              <el-progress
                type="circle"
                :width="120"
                :stroke-width="5"
                :percentage="scorePercent(userData.serviceScore)"
                color="#fecb89"
              >
                <template #default>
                  <p class="bold">{{ userData.serviceScore || 0 }}分</p>
                </template>
              </el-progress>
              <h5>服务得分</h5>
            </div>
            <div>
              <el-progress
                type="circle"
                :width="120"
                :stroke-width="5"
                :percentage="scorePercent(userData.deliveryScore)"
                color="#a7c5eb"
              >
                <template #default>
                  <p class="bold">{{ userData.deliveryScore || 0 }}分</p>
                </template>
              </el-progress>
              <h5>交货得分</h5>
            </div>
            <div>
              <el-progress
                type="circle"
                :width="120"
                :stroke-width="5"
                :percentage="scorePercent(userData.descriptionScore)"
                color="#848ccf"
              >
                <template #default>
                  <p class="bold">{{ userData.descriptionScore || 0 }}分</p>
                </template>
              </el-progress>
              <h5>评价得分</h5>
            </div>
          </div>
        </div>
        <div class="card">
          <h4>待办事项</h4>
          <div class="todo-group-list">
            <div class="todo-group">
              <div class="todo-item" @click="navigateTo('order-list', { orderStatus: 'UNPAID' })">
                <div class="todo-item-label">待付款订单</div>
                <span>{{ homeData.unPaidOrder || 0 }}</span>
              </div>
              <div
                class="todo-item"
                @click="navigateTo('order-list', { orderStatus: 'UNDELIVERED' })"
              >
                <div class="todo-item-label">待发货订单</div>
                <span>{{ homeData.unDeliveredOrder || 0 }}</span>
              </div>
              <div
                class="todo-item"
                @click="navigateTo('order-list', { orderStatus: 'DELIVERED' })"
              >
                <div class="todo-item-label">待收货订单</div>
                <span>{{ homeData.deliveredOrder || 0 }}</span>
              </div>
              <div class="todo-item" @click="navigateTo('order-list', { orderStatus: 'TAKE' })">
                <div class="todo-item-label">待核验订单</div>
                <span>{{ homeData.waitCheckOrder || 0 }}</span>
              </div>
            </div>
            <div class="todo-group">
              <div class="todo-item" @click="navigateAfterSale('APPLY')">
                <div class="todo-item-label">待审核退单</div>
                <span>{{ afterSaleNumData.applyNum || 0 }}</span>
              </div>
              <div class="todo-item" @click="navigateAfterSale('PASS')">
                <div class="todo-item-label">待填写物流退单</div>
                <span>{{ afterSaleNumData.passNum || 0 }}</span>
              </div>
              <div class="todo-item" @click="navigateAfterSale('BUYER_RETURN')">
                <div class="todo-item-label">待收货退单</div>
                <span>{{ afterSaleNumData.buyerReturnNum || 0 }}</span>
              </div>
              <div class="todo-item" @click="navigateAfterSale('WAIT_REFUND')">
                <div class="todo-item-label">待退款退单</div>
                <span>{{ afterSaleNumData.waitRefundNum || 0 }}</span>
              </div>
            </div>
            <div class="todo-group">
              <div class="todo-item" @click="navigateTo('alert-quantity-warn-list')">
                <div class="todo-item-label">库存预警商品</div>
                <span>{{ homeData.alertQuantityNum || 0 }}</span>
              </div>
              <div class="todo-item" @click="navigateToProcurementAudit()">
                <div class="todo-item-label">待审核采购单</div>
                <span>{{ procurementStatusCount.SUBMITTED || 0 }}</span>
              </div>
              <div class="todo-item" @click="navigateTo('goods', { goodsStatus: 'TOBEAUDITED' })">
                <div class="todo-item-label">待审核商品</div>
                <span>{{ homeData.waitAuth || 0 }}</span>
              </div>
              <div class="todo-item" @click="navigateTo('store-bill', { billStatus: 'OUT' })">
                <div class="todo-item-label">待结算账单</div>
                <span>{{ homeData.waitPayBill || 0 }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="card box-right">
        <h4>平台公告</h4>
        <div>
          <div class="notice-title" v-for="(item, index) in notices" :key="index">
            <a @click="clickLinkNotices(item)">{{ item.title }}</a>
          </div>
        </div>
      </div>
    </div>

    <div class="card">
      <h4>经营概览</h4>
      <div class="overview-list flex">
        <div class="overview-item" @click="navigateTo('order-statistics')">
          <div class="overview-label">今日销售额</div>
          <div class="overview-value">
            {{ $filters.unitPrice(overviewToday.paymentAmount || 0, "￥") }}
          </div>
          <div class="overview-sub">
            昨日 {{ $filters.unitPrice(overviewYesterday.paymentAmount || 0, "￥") }}
            <span
              :class="compareClass(overviewToday.paymentAmount, overviewYesterday.paymentAmount)"
            >
              {{ compareText(overviewToday.paymentAmount, overviewYesterday.paymentAmount) }}
            </span>
          </div>
        </div>
        <div class="overview-item" @click="navigateTo('order-list')">
          <div class="overview-label">今日订单量</div>
          <div class="overview-value">{{ overviewToday.orderNum || 0 }}</div>
          <div class="overview-sub">
            昨日 {{ overviewYesterday.orderNum || 0 }}
            <span :class="compareClass(overviewToday.orderNum, overviewYesterday.orderNum)">
              {{ compareText(overviewToday.orderNum, overviewYesterday.orderNum) }}
            </span>
          </div>
        </div>
        <div class="overview-item" @click="navigateTo('traffic-statistics')">
          <div class="overview-label">今日访客数</div>
          <div class="overview-value">{{ overviewToday.uvNum || 0 }}</div>
          <div class="overview-sub">
            昨日 {{ overviewYesterday.uvNum || 0 }}
            <span :class="compareClass(overviewToday.uvNum, overviewYesterday.uvNum)">
              {{ compareText(overviewToday.uvNum, overviewYesterday.uvNum) }}
            </span>
          </div>
        </div>
        <div class="overview-item" @click="navigateTo('goods')">
          <div class="overview-label">在售商品</div>
          <div class="overview-value">{{ homeData.goodsNum || 0 }}</div>
        </div>
        <div class="overview-item" @click="navigateTo('goods', { goodsStatus: 'TOBEAUDITED' })">
          <div class="overview-label">待审核商品</div>
          <div class="overview-value">{{ homeData.waitAuth || 0 }}</div>
        </div>
      </div>
    </div>

    <div class="card">
      <h4>商品销售排行 TOP10</h4>
      <div class="rank-tip">统计区间：近7天</div>
      <el-table stripe :data="topGoodsData" style="width: 100%">
        <el-table-column type="index" label="排名" width="80" align="center" />
        <el-table-column prop="goodsName" label="商品名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="goodsId" label="商品编码" min-width="160" show-overflow-tooltip />
        <el-table-column prop="orderNum" label="下单笔数" width="120" align="center" />
        <el-table-column label="下单金额" width="140" align="right">
          <template #default="{ row }">
            <span :style="{ color: mainColor }">
              {{ $filters.unitPrice(row.price || 0, "￥") }}
            </span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import defaultLogo from "@/assets/logo1.png";
import { getSellerHomeData, getHomeNotice } from "@/api/index";
import { getOrderOverView, goodsStatistics } from "@/api/goods";
import { getAfterSaleNumVO } from "@/api/order";
import { getProcurementOrderStatusCount } from "@/api/procurement";
import { getIMDetail } from "@/api/common";
import { seeArticle } from "@/api/pages";
import Cookies from "js-cookie";
import { userMsg } from "@/api/index";
import { Message } from "@/utils/message";
import { getStore } from "@spring-breeze/shared";

import { COOKIE_KEYS, STORAGE_KEYS } from "@/constants/storage-keys";
import config from "@/config";

const mainColor = config.mainColor;
defineOptions({ name: "home" });

const router = useRouter();

const HOME_ROUTE_TARGETS: Record<string, { name?: string; path?: string }> = {
  orderList: { name: "order-list", path: "/order/order-list" },
  returnMoneyOrder: { name: "return-money-order", path: "/order/return-money-order" },
  returnGoodsOrder: { name: "return-goods-order", path: "/order/return-goods-order" },
  memberComment: { name: "member-comment", path: "/order/member-comment" },
  goods: { name: "goods", path: "/goods" },
  alertQuantityWarnList: { name: "alert-quantity-warn-list", path: "/alert-quantity-warn-list" },
  orderStatistics: { name: "order-statistics", path: "/statistics/order-statistics" },
  trafficStatistics: { name: "traffic-statistics", path: "/statistics/traffic-statistics" },
  accountStatementBill: { name: "account-statement-bill", path: "/bill/account-statement-bill" },
  storeBill: { name: "store-bill", path: "/bill/store-bill" },
  procurementPurchaseOrderList: {
    name: "procurement-purchase-order-list",
    path: "/procurement/purchase-order/list",
  },
};

const AFTER_SALE_RETURN_GOODS_STATUSES: string[] = ["PASS", "BUYER_RETURN"];

/** 首页统计数据（订单概览 / 售后数 / 采购单状态数） */
interface HomeOverview {
  serviceScore?: number | string;
  deliveryScore?: number | string;
  descriptionScore?: number | string;
  unPaidOrder?: number;
  unDeliveredOrder?: number;
  deliveredOrder?: number;
  waitCheckOrder?: number;
  applyNum?: number;
  passNum?: number;
  buyerReturnNum?: number;
  waitRefundNum?: number;
  alertQuantityNum?: number;
  SUBMITTED?: number;
  waitAuth?: number;
  waitPayBill?: number;
  paymentAmount?: number | string;
  orderNum?: number;
  uvNum?: number;
  goodsNum?: number;
  [key: string]: unknown;
}

/** 店铺与账号信息（来自 cookie） */
interface HomeUserData {
  nickName?: string;
  storeLogo?: string;
  storeName?: string;
  storeDisable?: string;
  serviceScore?: number | string;
  deliveryScore?: number | string;
  descriptionScore?: number | string;
  [key: string]: unknown;
}

/** 文章详情 */
interface ArticleDetail {
  title?: string;
  content?: string;
  [key: string]: unknown;
}

/** 销量排行行 */
interface SalesRankRow {
  price?: number | string;
  goodsName?: string;
  [key: string]: unknown;
}

const noticeFlage = ref(false);

const homeData = ref<HomeOverview>({});

const overviewToday = ref<HomeOverview>({});

const overviewYesterday = ref<HomeOverview>({});

const topGoodsData = ref<SalesRankRow[]>([]);

const afterSaleNumData = ref<HomeOverview>({});

const procurementStatusCount = ref<HomeOverview>({});

const userData = ref<HomeUserData>({});

const notices = ref<ArticleDetail[]>([]);

const noticesDetail = ref<ArticleDetail>({
  title: "",
});

const IMLink = ref("");

const load = ref(false);

function navigateAfterSale(serviceStatus: string): void {
  const routeKey = AFTER_SALE_RETURN_GOODS_STATUSES.includes(serviceStatus)
    ? "return-goods-order"
    : "return-money-order";
  navigateTo(routeKey, { serviceStatus });
}

function navigateToProcurementAudit(): void {
  navigateTo("procurement-purchase-order-list", { status: "SUBMITTED" });
}

function navigateTo(key: string, query?: Record<string, string | number>): void {
  const target = HOME_ROUTE_TARGETS[key] || { name: key };
  const routeQuery = query as Record<string, string | number> | undefined;
  if (target.name && router.hasRoute(target.name)) {
    router.push({ name: target.name, query: routeQuery });
    return;
  }
  if (target.path) {
    const resolved = router.resolve({ path: target.path, query: routeQuery });
    if (resolved.matched.length > 0) {
      router.push({ path: target.path, query: routeQuery });
      return;
    }
  }
  Message.warning("暂无权限访问该页面");
}

function compareText(today?: number | string, yesterday?: number | string): string {
  const t = Number(today) || 0;
  const y = Number(yesterday) || 0;
  if (y === 0) {
    return t > 0 ? "↑ --" : "—";
  }
  const rate = (((t - y) / y) * 100).toFixed(1);
  if (t > y) return `↑ ${rate}%`;
  if (t < y) return `↓ ${Math.abs(Number(rate))}%`;
  return "—";
}

function compareClass(today?: number | string, yesterday?: number | string): string {
  const t = Number(today) || 0;
  const y = Number(yesterday) || 0;
  if (t > y) return "compare-up";
  if (t < y) return "compare-down";
  return "compare-flat";
}
// ElProgress 的 percentage 必须是 0-100 的数字，评分缺失/异常时兜底为 0
function scorePercent(score?: number | string): number {
  const n = Number(score) * 20;
  return Number.isFinite(n) ? Math.min(100, Math.max(0, n)) : 0;
}

async function init(): Promise<void> {
  const raw = Cookies.get(COOKIE_KEYS.userInfoSeller);
  userData.value = raw ? (JSON.parse(raw) as HomeUserData) : {};

  const res = await getHomeNotice({});
  if (res.success) {
    const page = res.result as unknown as { records?: ArticleDetail[] } | undefined;
    notices.value = page?.records ?? [];
  }
}

async function clickLinkNotices(val: ArticleDetail & { id?: string | number }): Promise<void> {
  const res = await seeArticle(String(val.id ?? ""));
  if (res.success) {
    noticesDetail.value = (res.result ?? {}) as unknown as ArticleDetail;
    noticeFlage.value = true;
  }
}

async function im(): Promise<void> {
  const accessToken = getStore(STORAGE_KEYS.accessToken);
  load.value = true;
  await getIMDetailMethods();
  const userInfo = await userMsg({});
  load.value = false;
  if (userInfo.success && IMLink.value) {
    window.open(`${IMLink.value}?token=` + accessToken);
  } else {
    Message.error("请登录后再联系客服");
  }
}

async function getIMDetailMethods(): Promise<void> {
  const res = await getIMDetail();
  if (res.success) {
    IMLink.value = String(res.result ?? "");
  }
}

async function getHomeData(): Promise<void> {
  const res = await getSellerHomeData({});
  if (res.success) {
    homeData.value = (res.result ?? {}) as unknown as HomeOverview;
  }
}

async function loadOverview(): Promise<void> {
  const year = new Date().getFullYear();
  const [todayRes, yesterdayRes] = await Promise.all([
    getOrderOverView({ searchType: "TODAY", year }),
    getOrderOverView({ searchType: "YESTERDAY", year }),
  ]);
  if (todayRes.success) {
    overviewToday.value = (todayRes.result ?? {}) as unknown as HomeOverview;
  }
  if (yesterdayRes.success) {
    overviewYesterday.value = (yesterdayRes.result ?? {}) as unknown as HomeOverview;
  }
}

async function loadSalesRank(): Promise<void> {
  const year = new Date().getFullYear();
  const res = await goodsStatistics({
    searchType: "LAST_SEVEN",
    year,
    type: "NUM",
  });
  if (res.success && res.result) {
    topGoodsData.value = (res.result as unknown as SalesRankRow[]).slice(0, 10);
  }
}

async function loadAfterSaleNum(): Promise<void> {
  const res = await getAfterSaleNumVO({});
  if (res.success) {
    afterSaleNumData.value = (res.result ?? {}) as unknown as HomeOverview;
  }
}

async function loadProcurementStatusCount() {
  const res = await getProcurementOrderStatusCount({});
  if (res.success) {
    procurementStatusCount.value = (res.result ?? {}) as unknown as HomeOverview;
  }
}

onMounted(() => {
  init();
  getHomeData();
  loadOverview();
  loadSalesRank();
  loadAfterSaleNum();
  loadProcurementStatusCount();
});
</script>

<style lang="scss" scoped>
@import "./home.scss";
.noticesDetail {
  font-size: 14px;
  line-height: 1.6;
  color: #333;

  :deep(img) {
    max-width: 100%;
    max-height: 200px;
  }
}
</style>
