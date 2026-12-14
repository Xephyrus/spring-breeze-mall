package cn.breeze.modules.order.order.entity.vo;

import cn.breeze.modules.order.convert.OrderConvertMapper;
import cn.breeze.modules.order.order.entity.dos.Order;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订单详情中的订单展示对象，承载从兑换流水读取的提货卡关联。
 *
 * <p>**不再继承 {@code Order} 实体**：字段来自 {@link OrderBaseVO}。
 *
 * @author Bulbasaur
 * @since 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "订单详情展示信息")
public class OrderInfoVO extends OrderBaseVO {

    private static final long serialVersionUID = 1L;

    @Schema(description = "提货卡凭据 ID，从原兑换流水读取；仅用于展示，非订单表字段")
    private String pickupCardId;

    /**
     * 复制订单快照并补充提货卡关联，不修改订单实体。
     *
     * @param order        持久化订单
     * @param pickupCardId 原兑换流水中的凭据 ID，非提货订单为空
     */
    public OrderInfoVO(Order order, String pickupCardId) {
        OrderConvertMapper.INSTANCE.copyOrderInfo(order, this);
        this.setPriceDetail(order.getPriceDetail());
        this.pickupCardId = pickupCardId;
    }
}
