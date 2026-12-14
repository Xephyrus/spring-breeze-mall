package cn.breeze.buyer.test.cart;

import cn.breeze.event.impl.StockUpdateExecute;
import cn.breeze.modules.order.order.entity.dto.OrderMessage;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.payment.entity.enums.PaymentMethodEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/**
 * 订单库存扣减
 */
@ExtendWith(SpringExtension.class)
// 集成测试：断言的是某个环境里已存在的数据，默认跳过；需要时 BREEZE_TEST_IT=true 并指好 BREEZE_TEST_DB_URL
@EnabledIfEnvironmentVariable(named = "BREEZE_TEST_IT", matches = "(?i)true")
@SpringBootTest
class CartTest {

    @Autowired
    private StockUpdateExecute stockUpdateExecute;

    // 订单支付，库存扣减单元测试
    /**
     * 模拟订单支付消息并触发库存扣减。
     */
    @Test
    void stockUpdate() {
        OrderMessage orderMessage = new OrderMessage();
        orderMessage.setOrderSn("O202102221363668802717351937"); // 订单sn
        orderMessage.setNewStatus(OrderStatusEnum.PAID);
        orderMessage.setPaymentMethod(PaymentMethodEnum.WALLET.name());
        stockUpdateExecute.orderChange(orderMessage);
    }
}
