/**
 * PC 装修画布模板映射：type → 模板组件。
 */
import type { Component } from "vue";

import TplCategoryNav from "./tpl-category-nav.vue";
import TplChannelGrid from "./tpl-channel-grid.vue";
import TplCategoryMegaMenu from "./tpl-category-mega-menu.vue";
import TplCarousel from "./tpl-carousel.vue";
import TplBrandWall from "./tpl-brand-wall.vue";
import TplHotZone from "./tpl-hot-zone.vue";
import TplFreeLayout from "./tpl-free-layout.vue";
import TplPromoGroup from "./tpl-promo-group.vue";
import TplVideo from "./tpl-video.vue";
import TplGoods from "./tpl-goods.vue";
import TplGridFloor from "./tpl-grid-floor.vue";
import TplGoodsGrid from "./tpl-goods-grid.vue";
import TplChannelFloor from "./tpl-channel-floor.vue";
import TplRecommendFeed from "./tpl-recommend-feed.vue";
import TplTitle from "./tpl-title.vue";
import TplNotice from "./tpl-notice.vue";

export const CANVAS_TEMPLATE_MAP: Record<string, Component> = {
  // 导航 (3)
  categoryNav: TplCategoryNav,
  channelGrid: TplChannelGrid,
  categoryMegaMenu: TplCategoryMegaMenu,

  // 广告 (6)
  carousel: TplCarousel,
  brandWall: TplBrandWall,
  hotZone: TplHotZone,
  freeLayout: TplFreeLayout,
  promoGroup: TplPromoGroup,
  video: TplVideo,

  // 商品 (8)
  goodsList: TplGoods,
  gridFloor: TplGridFloor,
  goodsGrid: TplGoodsGrid,
  goodsCard: TplGoods,
  bannerFloor: TplGridFloor,
  goodsBar: TplGoods,
  channelFloor: TplChannelFloor,
  recommendFeed: TplRecommendFeed,

  // 内容 (3)
  titleBar: TplTitle,
  noticeBar: TplNotice,
};

/** 按楼层 type 取画布模板组件，未知类型返回 null */
export function resolveCanvasTemplate(type: string): Component | null {
  return CANVAS_TEMPLATE_MAP[type] || null;
}
