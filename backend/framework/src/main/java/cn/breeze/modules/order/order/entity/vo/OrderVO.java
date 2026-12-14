package cn.breeze.modules.order.order.entity.vo;

import cn.breeze.modules.order.convert.OrderConvertMapper;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 订单视图（订单列表/创建流程）。
 *
 * <p>**不再继承 {@code Order} 实体**：字段由 {@link OrderBaseVO} 显式列出，
 * 订单实体新增字段不会自动进入接口响应。
 *
 * @author Bulbasaur
 * @since 2020/11/28 11:38
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class OrderVO extends OrderBaseVO {

    private static final long serialVersionUID = 5820637554656388777L;

    @Schema(description = "订单商品项目")
    private List<OrderItem> orderItems;

    public OrderVO(Order order, List<OrderItem> orderItems) {
        OrderConvertMapper.INSTANCE.copyOrder(order, this);
        this.setOrderItems(orderItems);
    }
}
