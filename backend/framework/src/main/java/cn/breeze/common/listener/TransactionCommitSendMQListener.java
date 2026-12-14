package cn.breeze.common.listener;

import cn.breeze.common.event.TransactionCommitSendMQEvent;
import cn.breeze.message.BreezeMessageTemplate;
import cn.breeze.message.MessageSendCallbackBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 事务提交监听器
 *
 * @author paulG
 * @since 2022/1/19
 **/
@Component
@Slf4j
@RequiredArgsConstructor
public class TransactionCommitSendMQListener {

    /**
     * rocketMq
     */
    private final BreezeMessageTemplate breezeMessageTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void send(TransactionCommitSendMQEvent event) {
        log.info("事务提交，发送mq信息!{}", event);
        String destination = event.getTopic() + ":" + event.getTag();
        // 发送订单变更mq消息
        breezeMessageTemplate.asyncSend(destination, event.getMessage(), MessageSendCallbackBuilder.commonCallback());
    }
}
