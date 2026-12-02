/**
 * WAP 装修的模板组件映射（type → 模板组件）。
 *
 * 模板 key 与后端楼层 `type` 字段对应；新增模板时这里与
 * `config-panel/index.ts`（配置面板映射）要同时补齐。
 */
import type { Component } from "vue";

import tplBanner from "./tpl-banner.vue";
import tplTitle from "./tpl-title.vue";
import tplLeftOneRightTwo from "./tpl-left-one-right-two.vue";
import tplLeftTwoRightOne from "./tpl-left-two-right-one.vue";
import tplTopOneBottomTwo from "./tpl-top-one-bottom-two.vue";
import tplTopTwoBottomOne from "./tpl-top-two-bottom-one.vue";
import tplFlexOne from "./tpl-flex-one.vue";
import tplFlexTwo from "./tpl-flex-two.vue";
import tplFlexThree from "./tpl-flex-three.vue";
import tplFlexFive from "./tpl-flex-five.vue";
import tplFlexFour from "./tpl-flex-four.vue";
import tplTextPicture from "./tpl-text-picture.vue";
import tplMenu from "./tpl-menu.vue";
import tplSearch from "./tpl-search.vue";
import tplPromotionDetail from "./tpl-promotion-detail.vue";
import tplIntegral from "./tpl-integral.vue";
import tplSpike from "./tpl-spike.vue";
import tplGroup from "./tpl-group.vue";
import tplViewList from "./tpl-view-list.vue";
// import tplHotArea from "./tpl-hot-area.vue";
import tplVideo from "./tpl-video.vue";
import tplGoods from "./tpl-goods.vue";
import tplNotice from "./tpl-notice.vue";
import tplPromotions from "./tpl-promotions.vue";
import tplBlank from "./tpl-blank.vue";
import tplLine from "./tpl-line.vue";
import tplRichText from "./tpl-rich-text.vue";
import tplCoupon from "./tpl-coupon.vue";
import tplArticle from "./tpl-article.vue";
import tplShop from "./tpl-shop.vue";
import tplHomeComb from "./tpl-home-comb.vue";

const wapTemplateMap: Record<string, Component> = {
  homeComb: tplHomeComb,
  notice: tplNotice,
  carousel: tplBanner,
  title: tplTitle,
  leftOneRightTwo: tplLeftOneRightTwo,
  leftTwoRightOne: tplLeftTwoRightOne,
  topOneBottomTwo: tplTopOneBottomTwo,
  topTwoBottomOne: tplTopTwoBottomOne,
  flexThree: tplFlexThree,
  flexFive: tplFlexFive,
  flexFour: tplFlexFour,
  flexTwo: tplFlexTwo,
  textPicture: tplTextPicture,
  menu: tplMenu,
  search: tplSearch,
  promotionDetail: tplPromotionDetail,
  flexOne: tplFlexOne,
  goods: tplGoods,
  integral: tplIntegral,
  spike: tplSpike,
  group: tplGroup,
  // hotArea: tplHotArea,
  video: tplVideo,
  tpl_ad_list: tplViewList,
  promotions: tplPromotions,
  tpl_activity_list: tplViewList,
  blank: tplBlank,
  line: tplLine,
  richText: tplRichText,
  coupon: tplCoupon,
  article: tplArticle,
  shop: tplShop,
};

export default wapTemplateMap;
