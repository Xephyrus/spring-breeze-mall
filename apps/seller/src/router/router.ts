import Main from "@/views/main.vue";
import type { RouteRecordRaw } from "vue-router";
import type { MenuRoute } from "@/types/menu";
// 不作为Main组件的子页面展示的页面单独写，如下
export const loginRouter: MenuRoute = {
  path: "/login",
  name: "login",
  meta: {
    // 站点后缀由 util.title 在路由跳转时动态拼接（站点名取自接口下发缓存）
    title: "登录",
  },
  component: () => import("@/views/login.vue"),
};
export const forgetPasswordRouter: MenuRoute = {
  path: "/forget-password",
  name: "forget-password",
  component: () => import("@/views/forget-password.vue"),
};

// 移动端楼层装修编辑器：全屏独立页，不在 Main（左侧菜单）布局内
export const floorDecorationRouter: MenuRoute = {
  path: "/floor-list/main",
  name: "main",
  meta: {
    title: "移动装修",
  },
  component: () => import("@/views/shop/wap/main.vue"),
};

// PC端楼层装修编辑器：全屏独立页，不在 Main（左侧菜单）布局内
export const pcFloorDecorationRouter: MenuRoute = {
  path: "/pc-floor-list/main",
  name: "renovation",
  meta: {
    title: "PC装修",
  },
  component: () => import("@/views/shop/renovation.vue"),
};

// 作为Main组件的子页面展示但是不在左侧菜单显示的路由写在otherRouter里
export const otherRouter: MenuRoute = {
  path: "/",
  name: "other-router",
  redirect: "/home",
  component: Main,
  children: [
    {
      path: "home",
      title: "首页",
      name: "home-index",
      component: () => import("@/views/home/home.vue"),
    },
    {
      path: "change-password",
      title: "修改密码",
      name: "change-password",
      component: () => import("@/views/change-password/change-password.vue"),
    },
    {
      path: "message",
      title: "消息中心",
      name: "message-index",
      component: () => import("@/views/message/message.vue"),
    },
    {
      path: "goods-operation",
      title: "添加商品",
      name: "goods-operation",
      component: () => import("@/views/goods/goods-seller/goods-operation.vue"),
    },
    {
      path: "goods-scheduled-upper",
      title: "定时上架",
      name: "goods-scheduled-upper",
      component: () => import("@/views/goods/scheduled-upper/index.vue"),
    },
    {
      path: "goods-operation-edit",
      title: "编辑商品",
      name: "goods-operation-edit",
      component: () => import("@/views/goods/goods-seller/goods-operation.vue"),
    },
    {
      path: "goods-template-operation-edit",
      title: "编辑模版",
      name: "goods-template-operation-edit",
      component: () => import("@/views/goods/goods-seller/goods-operation.vue"),
    },
    {
      path: "goods-draft-operation-edit",
      title: "编辑草稿",
      name: "goods-draft-operation-edit",
      component: () => import("@/views/goods/goods-seller/goods-operation.vue"),
    },
    /** 卡密商品（E_COUPON）卡池管理；query: skuId（必填）, goodsId, goodsName */
    {
      path: "card-key-pool",
      title: "卡池管理",
      name: "card-key-pool",
      component: () => import("@/views/goods/card-key/card-key-pool.vue"),
    },
    /** 预约服务 · 到店/上门设置、服务人员、工单、月历（菜单由后端配置，路由在此注册） */
    {
      path: "appointment/in-store-settings",
      title: "到店服务",
      name: "appointment-in-store-settings",
      component: () => import("@/views/appointment/in-store-settings.vue"),
    },
    {
      path: "appointment/on-site-settings",
      title: "上门服务",
      name: "appointment-on-site-settings",
      component: () => import("@/views/appointment/on-site-settings.vue"),
    },
    {
      path: "appointment/service-staff",
      title: "服务人员管理",
      name: "appointment-service-staff",
      component: () => import("@/views/appointment/service-staff-list.vue"),
    },
    {
      path: "appointment/work-orders",
      title: "工单管理",
      name: "appointment-work-orders",
      component: () => import("@/views/appointment/work-order-list.vue"),
    },
    {
      path: "appointment/service-calendar",
      title: "服务月历",
      name: "appointment-service-calendar",
      component: () => import("@/views/appointment/service-calendar.vue"),
    },
    {
      path: "appointment/system-forms",
      title: "系统表单",
      name: "appointment-system-forms",
      component: () => import("@/views/appointment/system-form-list.vue"),
    },
    {
      path: "appointment/system-forms/designer",
      title: "表单设计器",
      name: "appointment-system-form-designer",
      component: () => import("@/views/appointment/system-form-designer.vue"),
    },
    {
      path: "add-coupon",
      title: "店铺优惠券",
      name: "add-coupon",
      component: () => import("@/views/promotion/coupon/coupon-publish.vue"),
    },
    {
      path: "add-live",
      title: "创建直播",
      name: "add-live",
      component: () => import("@/views/promotion/live/add-live.vue"),
    },
    {
      path: "bill-detail",
      title: "结算单详情",
      name: "bill-detail",
      component: () => import("@/views/shop/bill/bill-detail.vue"),
    },
    {
      path: "seckill-goods",
      title: "限时抢购商品",
      name: "seckill-goods",
      component: () => import("@/views/promotion/seckill/seckill-goods.vue"),
    },
    {
      path: "groupBuy-goods",
      title: "拼团商品",
      name: "groupBuy-goods",
      component: () => import("@/views/promotion/group-buy/group-buy-goods.vue"),
    },
    {
      path: "groupBuy-edit",
      title: "新增拼团",
      name: "groupBuy-edit",
      component: () => import("@/views/promotion/group-buy/group-buy-edit.vue"),
    },
    {
      path: "order-detail",
      title: "订单详情",
      name: "order-detail",
      component: () => import("@/views/order/order/order-detail.vue"),
    },
    {
      path: "order-verification",
      title: "订单核销",
      name: "order-verification",
      component: () => import("@/views/order/order/order-verification.vue"),
    },
    {
      path: "order-complaint-detail",
      title: "投诉详情",
      name: "order-complaint-detail",
      component: () => import("@/views/order/after-order/order-complaint-detail.vue"),
    },
    {
      path: "return-goods-order-detail",
      title: "售后详情",
      name: "return-goods-order-detail",
      component: () => import("@/views/order/after-order/reurn-goods-order-detail.vue"),
    },
    {
      path: "full-discount-detail",
      title: "添加满额活动",
      name: "full-discount-detail",
      component: () => import("@/views/promotion/full-discount/full-discount-add.vue"),
    },
    {
      path: "export-order-deliver",
      title: "发货",
      name: "export-order-deliver",
      component: () => import("@/views/order/order/export-order-deliver.vue"),
    },
    {
      path: "promotions/coupon-receive",
      title: "优惠券领取记录",
      name: "coupon-receive",
      component: () => import("@/views/promotion/coupon/coupon-receive.vue"),
    },
    {
      path: "shop-finance-summary",
      title: "财务汇总",
      name: "shop-finance-summary",
      component: () => import("@/views/shop/finance/summary.vue"),
    },
    {
      path: "statistics/store-performance",
      title: "店铺业绩报表",
      name: "store-performance-report",
      meta: { title: "店铺业绩报表" },
      component: () => import("@/views/statistics/store-performance.vue"),
    },
    {
      path: "statistics/goods-comparison",
      title: "商品同比环比报表",
      name: "goods-comparison-report",
      meta: { title: "商品同比环比报表" },
      component: () => import("@/views/statistics/goods-comparison.vue"),
    },
    {
      path: "statistics/sales-order-detail",
      title: "销售订单明细报表",
      name: "sales-order-detail-report",
      meta: { title: "销售订单明细报表" },
      component: () => import("@/views/statistics/sales-order-detail.vue"),
    },
    {
      path: "statistics/goods-sales-summary",
      title: "商品销售汇总报表",
      name: "goods-sales-summary-report",
      meta: { title: "商品销售汇总报表" },
      component: () => import("@/views/statistics/goods-sales-summary.vue"),
    },
    {
      path: "procurement/purchase-order/list",
      title: "采购单",
      name: "procurement-purchase-order-list",
      component: () => import("@/views/procurement/purchase-order/list.vue"),
    },
    {
      path: "procurement/purchase-order/operation",
      title: "采购单",
      name: "procurement-purchase-order-operation",
      component: () => import("@/views/procurement/purchase-order/operation.vue"),
    },
    {
      path: "procurement/inbound/operation",
      title: "采购入库",
      name: "procurement-inbound-operation",
      component: () => import("@/views/procurement/inbound/operation.vue"),
    },
    {
      path: "procurement/inventory-count/detail",
      title: "盘点明细",
      name: "procurement-inventory-count-detail",
      component: () => import("@/views/procurement/inventory-count/detail.vue"),
    },
    {
      path: "procurement/damage-report/operation",
      title: "报损单",
      name: "procurement-damage-report-operation",
      component: () => import("@/views/procurement/damage-report/operation.vue"),
    },

    // 出库单新建、编辑和只读详情共用操作页，不在左侧菜单中单独展示。
    {
      path: "stock/outbound/operation",
      title: "出库单",
      name: "stock-outbound-operation",
      component: () => import("@/views/stock/outbound/operation.vue"),
    },
    {
      path: "alert-quantity-warn-list",
      title: "预警商品",
      name: "alert-quantity-warn-list",
      component: () => import("@/views/goods/goods-seller/alert-quantity-warn.vue"),
    },
    {
      path: "alert-quantity-warn-setting",
      title: "设置预警",
      name: "alert-quantity-warn-setting",
      component: () => import("@/views/goods/goods-seller/alert-quantity-warn.vue"),
    },
    {
      path: "order/return-money-order",
      title: "退款管理",
      name: "return-money-order",
      component: () => import("@/views/order/after-order/return-money-order.vue"),
    },
    {
      path: "order/return-goods-order",
      title: "退货管理",
      name: "return-goods-order",
      component: () => import("@/views/order/after-order/return-goods-order.vue"),
    },
    {
      path: "order/member-comment",
      title: "评价管理",
      name: "member-comment",
      component: () => import("@/views/member/member-comment.vue"),
    },
    {
      path: "bill/account-statement-bill",
      title: "财务对账",
      name: "account-statement-bill",
      component: () => import("@/views/shop/bill/account-statement-bill.vue"),
    },
    {
      path: "bill/store-bill",
      title: "店铺结算",
      name: "store-bill",
      meta: { firstRouterName: "bill" },
      component: () => import("@/views/shop/bill/store-bill.vue"),
    },
  ],
};

export const page403: MenuRoute = {
  path: "/403",
  meta: {
    title: "403-权限不足",
  },
  name: "error-403",
  component: () => import("@/views/error-page/403.vue"),
};

export const page500: MenuRoute = {
  path: "/500",
  meta: {
    title: "500-服务端错误",
  },
  name: "error-500",
  component: () => import("@/views/error-page/500.vue"),
};
// 所有上面定义的路由都要写在下面的routers里
export const routers = [
  loginRouter,
  forgetPasswordRouter,
  floorDecorationRouter,
  pcFloorDecorationRouter,
  otherRouter,
  page500,
  page403,
] as unknown as RouteRecordRaw[];
