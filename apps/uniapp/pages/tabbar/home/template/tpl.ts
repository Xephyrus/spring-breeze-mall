import { navigateDecorateLink } from '@/utils/decorate-link';

/** 配置楼层模块的跳转，标准内容和固定入口与支付后推广共用内部导航。 */
export function modelNavigateTo(item) {
  if (navigateDecorateLink(item)) return;
  const val = item?.url && typeof item.url === 'object' ? item.url : item || {};
  if ((val.___type || val.type) === 'marketing') {
    switch (val.___promotion) {
      case 'POINTS_GOODS':
        uni.navigateTo({ url: '/pages/promotion/point/detail?id=' + val.promotionId });
        break;
      case 'BARGAIN':
        uni.navigateTo({ url: '/pages/promotion/bargain/detail?id=' + val.promotionId });
        break;
      case 'COUPON':
      case 'FULL_DISCOUNT':
      case 'FULL_MINUS':
      case 'FULL_RATE':
      case 'FULL_GIFT':
      case 'SECKILL':
        uni.navigateTo({ url: '/pages/product/goods?id=' + val.skuId + '&goodsId=' + val.goodsId });
        break;
    }
  } else if ((val.___type || val.type) === 'other') {
    // 装修原有自定义链接继续沿用既有行为；支付后推广不接收此类任意URL。
    // #ifdef H5
    window.location.href = val.url || item.link;
    // #endif
    // #ifdef APP-PLUS
    plus.runtime.openURL(val.url || item.link);
    // #endif
  }
}



/** 广告魔方各布局共用的样式字段（装修面板配置；老数据无字段时返回空对象，保持原样） */
export function cubeWrapperStyle(res) {
  if (!res || res.paddingTop === undefined) return {};
  const r = (v) => `${Number(v) || 0}rpx`;
  const bg =
    !res.bgColor2 || res.bgColor1 === res.bgColor2
      ? res.bgColor1
      : `linear-gradient(180deg, ${res.bgColor1}, ${res.bgColor2})`;
  return {
    padding: `${r(res.paddingTop)} ${r(res.paddingX)} ${r(res.paddingBottom)}`,
    background: bg,
    borderRadius: r(res.borderRadius),
    marginBottom: r(res.pageGap),
    overflow: Number(res.borderRadius) > 0 ? "hidden" : "visible",
  };
}

/** 内容圆角（作用于单张图片容器） */
export function cubeImgStyle(res) {
  if (!res || res.imgRadius === undefined) return {};
  return {
    borderRadius: `${Number(res.imgRadius) || 0}rpx`,
    overflow: "hidden",
  };
}

/** 内容间距（作用于图片布局容器，flex gap） */
export function cubeGapStyle(res) {
  if (!res || res.contentGap === undefined) return {};
  return { gap: `${Number(res.contentGap) || 0}rpx` };
}
