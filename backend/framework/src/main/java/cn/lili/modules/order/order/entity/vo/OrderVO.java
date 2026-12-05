package cn.lili.modules.order.order.entity.vo;

import cn.lili.modules.order.convert.OrderConvertMapper;
import cn.lili.modules.order.order.entity.dos.Order;
import cn.lili.modules.order.order.entity.dos.OrderItem;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 订单vo
 *
 * @author Bulbasaur
 * @since 2020/11/28 11:38
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class OrderVO extends Order {

    private static final long serialVersionUID = 5820637554656388777L;

    @Schema(description = "订单商品项目")
    private List<OrderItem> orderItems;

    public OrderVO(Order order, List<OrderItem> orderItems) {
        OrderConvertMapper.INSTANCE.copyOrder(order, this);
        this.setOrderItems(orderItems);
    }
}
