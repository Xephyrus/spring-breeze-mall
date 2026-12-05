package cn.lili.listener;

import cn.lili.common.utils.JsonUtil;
import cn.lili.event.AfterSaleStatusChangeEvent;
import cn.lili.message.QueueMessage;
import cn.lili.modules.order.aftersale.entity.dos.AfterSale;
import cn.lili.rocketmq.tags.AfterSaleTagsEnum;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 售后通知
 *
 * @author paulG
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AfterSaleMessageListener {

    /**
     * 售后订单状态
     */
    private final List<AfterSaleStatusChangeEvent> afterSaleStatusChangeEvents;

    public void onMessage(QueueMessage messageExt) {
        if (AfterSaleTagsEnum.valueOf(messageExt.getTags()) == AfterSaleTagsEnum.AFTER_SALE_STATUS_CHANGE) {
            for (AfterSaleStatusChangeEvent afterSaleStatusChangeEvent : afterSaleStatusChangeEvents) {
                try {
                    AfterSale afterSale = JsonUtil.parseObject(new String(messageExt.getBody()), AfterSale.class);
                    afterSaleStatusChangeEvent.afterSaleStatusChange(afterSale);
                } catch (Exception e) {
                    log.error(
                            "售后{},在{}业务中，状态修改事件执行异常",
                            new String(messageExt.getBody()),
                            afterSaleStatusChangeEvent.getClass().getName(),
                            e);
                }
            }
        }
    }
}
