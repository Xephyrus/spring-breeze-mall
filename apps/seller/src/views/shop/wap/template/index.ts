/**
 * WAP 装修的模板组件映射（type → 模板组件）。
 *
 * 模板 key 与后端楼层 `type` 字段对应；新增模板时这里与
 * `config-panel/index.ts`（配置面板映射）要同时补齐。
 */
import type { Component } from "vue";

import tplBanner from "./tpl_banner.vue";
import tplTitle from "./tpl_title.vue";
import tplLeftOneRightTwo from "./tpl_left_one_right_two.vue";
import tplLeftTwoRightOne from "./tpl_left_two_right_one.vue";
import tplTopOneBottomTwo from "./tpl_top_one_bottom_two.vue";
import tplTopTwoBottomOne from "./tpl_top_two_bottom_one.vue";
import tplFlexOne from "./tpl_flex_one.vue";
import tplFlexTwo from "./tpl_flex_two.vue";
import tplFlexThree from "./tpl_flex_three.vue";
import tplFlexFive from "./tpl_flex_five.vue";
import tplFlexFour from "./tpl_flex_four.vue";
import tplTextPicture from "./tpl_text_picture.vue";
import tplMenu from "./tpl_menu.vue";
import tplSearch from "./tpl_search.vue";
import tplPromotionDetail from "./tpl_promotion_detail.vue";
import tplIntegral from "./tpl_integral.vue";
import tplSpike from "./tpl_spike.vue";
import tplGroup from "./tpl_group.vue";
import tplViewList from "./tpl_view_list.vue";
// import tplHotArea from "./tpl_hot_area.vue";
import tplVideo from "./tpl_video.vue";
import tplGoods from "./tpl_goods.vue";
import tplNotice from "./tpl_notice.vue";
import tplPromotions from "./tpl_promotions.vue";
import tplBlank from "./tpl_blank.vue";
import tplLine from "./tpl_line.vue";
import tplRichText from "./tpl_rich_text.vue";
import tplCoupon from "./tpl_coupon.vue";
import tplArticle from "./tpl_article.vue";
import tplShop from "./tpl_shop.vue";
import tplHomeComb from "./tpl_home_comb.vue";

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
