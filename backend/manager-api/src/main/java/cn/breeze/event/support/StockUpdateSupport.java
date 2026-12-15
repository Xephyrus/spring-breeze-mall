package cn.breeze.event.support;

import cn.breeze.cache.Cache;
import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.entity.enums.GoodsTypeEnum;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.vo.OrderDetailVO;
import cn.breeze.modules.order.order.entity.vo.OrderInfoVO;
import cn.breeze.modules.promotion.service.BargainActivityGoodsService;
import cn.breeze.modules.promotion.service.PointsGoodsService;
import cn.breeze.modules.promotion.service.PromotionGoodsService;
import cn.breeze.modules.stock.entity.dto.StockFlowMessage;
import cn.breeze.modules.stock.entity.enums.StockFlowDirectionEnum;
import cn.breeze.modules.stock.entity.enums.StockFlowTypeEnum;
import cn.breeze.modules.stock.event.StockFlowEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;

/**
 * 库存事件里的缓存预热与库存流水事件发布辅助。
 *
 * <p>从 800+ 行的 StockUpdateExecute 中剥离的无状态协作逻辑，便于独立理解与测试；
 * 不改变原有缓存键、流水字段和事件发布时机。
 */
public final class StockUpdateSupport {

    private StockUpdateSupport() {}

    /**
     * 缓存中 sku 库存值不存在时，调用商品服务把库存值重新写入。
     *
     * @param orderItems      订单明细
     * @param cache           库存缓存
     * @param goodsSkuService 商品 sku 服务
     */
    public static void initSkuCache(List<OrderItem> orderItems, Cache<Object> cache, GoodsSkuService goodsSkuService) {
        orderItems.forEach(orderItem -> {
            if (!cache.hasKey(GoodsSkuService.getStockCacheKey(orderItem.getSkuId()))) {
                // getStock 内部会自动写入缓存
                goodsSkuService.getStock(orderItem.getSkuId());
            }
        });
    }

    /**
     * 初始化促销商品缓存（只处理有库存概念的促销类型）。
     *
     * @param orderItems                订单明细
     * @param cache                     库存缓存
     * @param promotionGoodsService     促销商品服务
     * @param bargainActivityGoodsService 砍价商品服务
     * @param pointsGoodsService        积分商品服务
     */
    public static void initPromotionCache(
            List<OrderItem> orderItems,
            Cache<Object> cache,
            PromotionGoodsService promotionGoodsService,
            BargainActivityGoodsService bargainActivityGoodsService,
            PointsGoodsService pointsGoodsService) {
        orderItems.forEach(orderItem -> {
            if (orderItem.getPromotionType() != null) {
                String[] skuPromotions = orderItem.getPromotionType().split(",");
                for (int i = 0; i < skuPromotions.length; i++) {
                    int currentIndex = i;
                    Arrays.stream(PromotionTypeEnum.haveStockPromotion)
                            .filter(promotionTypeEnum ->
                                    promotionTypeEnum.name().equals(skuPromotions[currentIndex]))
                            .findFirst()
                            .ifPresent(promotionTypeEnum -> {
                                String promotionId = orderItem.getPromotionId().split(",")[currentIndex];
                                String cacheKey = PromotionGoodsService.getPromotionGoodsStockCacheKey(
                                        promotionTypeEnum, promotionId, orderItem.getSkuId());

                                switch (promotionTypeEnum) {
                                    case BARGAIN:
                                        cache.put(
                                                cacheKey,
                                                bargainActivityGoodsService
                                                        .getBargainGoodsBySkuId(orderItem.getSkuId())
                                                        .getStock());
                                        return;
                                    case POINTS_GOODS:
                                        cache.put(
                                                cacheKey,
                                                pointsGoodsService
                                                        .getPointsGoodsDetailBySkuId(orderItem.getSkuId())
                                                        .getActiveStock());
                                        return;
                                    case SECKILL:
                                    case GROUP_BUY:
                                        cache.put(
                                                cacheKey,
                                                promotionGoodsService.getPromotionGoodsStock(
                                                        promotionTypeEnum, promotionId, orderItem.getSkuId()));
                                        return;
                                    default:
                                        break;
                                }
                            });
                }
            }
        });
    }

    /**
     * 发布订单交易库存流水事件（支付扣减或取消还原）。
     *
     * @param order                  订单详情
     * @param flowType               流水变动类型
     * @param direction              流水变动方向
     * @param source                 事件来源
     * @param goodsSkuService        商品 sku 服务
     * @param applicationEventPublisher 事件发布器
     */
    public static void publishOrderStockFlow(
            OrderDetailVO order,
            StockFlowTypeEnum flowType,
            StockFlowDirectionEnum direction,
            Object source,
            GoodsSkuService goodsSkuService,
            ApplicationEventPublisher applicationEventPublisher) {
        if (order == null
                || order.getOrder() == null
                || order.getOrderItems() == null
                || order.getOrderItems().isEmpty()) {
            return;
        }
        OrderInfoVO orderHeader = order.getOrder();
        String operator = Strings.isNotEmpty(orderHeader.getMemberName()) ? orderHeader.getMemberName() : "buyer";
        List<StockFlowMessage> messages = new ArrayList<>();
        boolean isOut = StockFlowDirectionEnum.OUT.equals(direction);

        for (OrderItem item : order.getOrderItems()) {
            if (item.getNum() == null || item.getNum() <= 0) {
                continue;
            }
            GoodsSku goodsSku = goodsSkuService.getById(item.getSkuId());
            if (goodsSku == null) {
                continue;
            }
            if (GoodsTypeEnum.E_COUPON.name().equals(goodsSku.getGoodsType())) {
                continue;
            }
            int afterStock = goodsSku.getQuantity() != null ? goodsSku.getQuantity() : 0;
            int qty = item.getNum();
            int beforeStock = isOut ? afterStock + qty : afterStock - qty;

            StockFlowMessage message = StockFlowMessage.builder()
                    .storeId(orderHeader.getStoreId())
                    .goodsId(item.getGoodsId())
                    .skuId(item.getSkuId())
                    .goodsName(item.getGoodsName())
                    .specs(item.getSpecs())
                    .flowType(flowType.name())
                    .direction(direction.name())
                    .quantity(qty)
                    .beforeStock(beforeStock)
                    .afterStock(afterStock)
                    .bizSn(orderHeader.getSn())
                    .operator(operator)
                    .remark(isOut ? "订单支付成功出库" : "订单取消库存回退")
                    .build();
            messages.add(message);
        }

        if (!messages.isEmpty()) {
            applicationEventPublisher.publishEvent(new StockFlowEvent(source, messages));
        }
    }
}
