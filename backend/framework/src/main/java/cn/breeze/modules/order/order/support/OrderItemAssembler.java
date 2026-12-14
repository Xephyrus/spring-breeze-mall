package cn.breeze.modules.order.order.support;

import cn.breeze.common.utils.CollUtils;
import cn.breeze.common.utils.SnowFlake;
import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.cart.entity.vo.CartSkuVO;
import cn.breeze.modules.order.cart.entity.vo.CartVO;
import cn.breeze.modules.order.convert.OrderConvertMapper;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.enums.CommentStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderComplaintStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderItemAfterSaleStatusEnum;
import cn.breeze.modules.promotion.entity.vos.PromotionSkuVO;
import java.util.stream.Collectors;

/**
 * 订单明细装配：把购物车 SKU 转成待落库的 {@link OrderItem}。
 *
 * <p>原来这些逻辑写在 {@code OrderItem(CartSkuVO, CartVO, TradeDTO)} 构造器里：
 * 三段反射拷贝 + 促销拼接 + 状态初始化 + 商品快照字段。现在搬到服务层，实体保持纯数据。
 * 执行顺序与原始实现一致。
 *
 * @author Bulishi
 */
public final class OrderItemAssembler {

    private OrderItemAssembler() {}

    /**
     * 由购物车 SKU 装配订单明细。
     *
     * @param cartSkuVO 购物车 SKU
     * @param cartVO    购物车
     * @param tradeDTO  交易参数
     * @return 订单明细
     */
    public static OrderItem create(CartSkuVO cartSkuVO, CartVO cartVO, TradeDTO tradeDTO) {
        OrderItem item = new OrderItem();
        String oldId = item.getId();
        OrderConvertMapper.INSTANCE.applyGoodsSku(cartSkuVO.getGoodsSku(), item);
        OrderConvertMapper.INSTANCE.applyItemPriceDetail(cartSkuVO.getPriceDetailDTO(), item);
        OrderConvertMapper.INSTANCE.applyCartSkuVO(cartSkuVO, item);
        item.setId(oldId);
        if (cartSkuVO.getPriceDetailDTO().getJoinPromotion() != null
                && !cartSkuVO.getPriceDetailDTO().getJoinPromotion().isEmpty()) {
            item.setPromotionType(CollUtils.join(
                    cartSkuVO.getPriceDetailDTO().getJoinPromotion().stream()
                            .map(PromotionSkuVO::getPromotionType)
                            .collect(Collectors.toList()),
                    ","));
            item.setPromotionId(CollUtils.join(
                    cartSkuVO.getPriceDetailDTO().getJoinPromotion().stream()
                            .map(PromotionSkuVO::getActivityId)
                            .collect(Collectors.toList()),
                    ","));
        }
        item.setAfterSaleStatus(
                tradeDTO.getPickupCardId() == null
                        ? OrderItemAfterSaleStatusEnum.NEW.name()
                        : OrderItemAfterSaleStatusEnum.EXPIRED.name());
        item.setCommentStatus(CommentStatusEnum.NEW.name());
        item.setComplainStatus(OrderComplaintStatusEnum.NEW.name());
        item.setPriceDetailDTO(cartSkuVO.getPriceDetailDTO());
        item.setOrderSn(cartVO.getSn());
        item.setTradeSn(tradeDTO.getSn());
        item.setImage(cartSkuVO.getGoodsSku().getThumbnail());
        item.setGoodsName(cartSkuVO.getGoodsSku().getGoodsName());
        item.setSkuId(cartSkuVO.getGoodsSku().getId());
        String categoryPath = cartSkuVO.getGoodsSku().getCategoryPath();
        item.setCategoryId(categoryPath.substring(categoryPath.lastIndexOf(",") + 1));
        item.setGoodsPrice(cartSkuVO.getGoodsSku().getPrice());
        item.setUnitPrice(cartSkuVO.getPurchasePrice());
        item.setSubTotal(cartSkuVO.getSubTotal());
        item.setSn(SnowFlake.createStr("OI"));
        return item;
    }
}
