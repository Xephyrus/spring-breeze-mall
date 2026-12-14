package cn.breeze.trigger.executor;

import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.promotion.entity.dos.GroupBuy;
import cn.breeze.modules.promotion.service.GroupBuyService;
import cn.breeze.trigger.TimeTriggerExecutor;
import cn.breeze.trigger.message.GroupBuyOrderMessage;
import cn.breeze.trigger.model.TimeExecuteConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 促销事件触发
 *
 * @author Chopper
 * @version v4.1
 * @since 2020/11/17 7:20 下午
 */
@Slf4j
@Component(TimeExecuteConstant.PROMOTION_EXECUTOR)
@RequiredArgsConstructor
public class PromotionTimeTriggerExecutor implements TimeTriggerExecutor {
    /**
     * 订单
     */
    private final OrderService orderService;

    private final GroupBuyService groupBuyService;

    @Override
    public void execute(Object object) {
        // 拼团订单消息
        GroupBuyOrderMessage groupBuyOrderMessage =
                JsonUtil.parseObject(JsonUtil.toJson(object), GroupBuyOrderMessage.class);
        if (groupBuyOrderMessage != null && groupBuyOrderMessage.getGroupBuyId() != null) {
            log.info("拼团订单信息消费：{}", groupBuyOrderMessage);
            // 拼团订单自动处理
            orderService.agglomerateGroupBuyOrder(
                    groupBuyOrderMessage.getGroupBuyId(), groupBuyOrderMessage.getOrderSn());
        }
        GroupBuy groupBuy = groupBuyService.getById(groupBuyOrderMessage.getGroupBuyId());
        if (groupBuy != null && groupBuy.getId() != null) {
            this.orderService.checkFictitiousOrder(
                    groupBuy.getId(), groupBuy.getRequiredNum(), groupBuy.getFictitious());
        }
    }
}
