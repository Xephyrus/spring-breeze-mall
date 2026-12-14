package cn.breeze.event.impl;

import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.event.MemberWithdrawalEvent;
import cn.breeze.message.BreezeMessageTemplate;
import cn.breeze.modules.wallet.entity.dos.MemberWithdrawApply;
import cn.breeze.modules.wallet.entity.dto.MemberWalletUpdateDTO;
import cn.breeze.modules.wallet.entity.dto.MemberWithdrawalMessage;
import cn.breeze.modules.wallet.entity.enums.DepositServiceTypeEnum;
import cn.breeze.modules.wallet.entity.enums.WithdrawStatusEnum;
import cn.breeze.modules.wallet.service.MemberWalletService;
import cn.breeze.modules.wallet.service.MemberWithdrawApplyService;
import cn.breeze.rocketmq.tags.MemberTagsEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

/**
 * ??????
 *
 * @author Chopper
 * @since 2020-07-03 11:20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MemberWalletExecute implements MemberWithdrawalEvent {

    private static final int WITHDRAWAL_DELAY_TIME_LEVEL = 5;
    private static final int WITHDRAWAL_RETRY_LIMIT = 1;

    private final MemberWalletService memberWalletService;

    private final MemberWithdrawApplyService memberWithdrawApplyService;

    private final BreezeMessageTemplate breezeMessageTemplate;

    private final RocketmqCustomProperties rocketmqCustomProperties;

    @Override
    public void memberWithdrawal(MemberWithdrawalMessage memberWithdrawalMessage) {
        switch (WithdrawStatusEnum.valueOf(memberWithdrawalMessage.getStatus())) {
            case VIA_AUDITING:
                MemberWithdrawApply memberWithdrawApply =
                        memberWithdrawApplyService.getById(memberWithdrawalMessage.getMemberWithdrawApplyId());
                if (memberWithdrawApply == null) {
                    this.retryWithdrawalLater(memberWithdrawalMessage);
                    break;
                }
                // 状态闸门：防止 MQ 重投导致重复打款
                if (!WithdrawStatusEnum.VIA_AUDITING.name().equals(memberWithdrawApply.getApplyStatus())) {
                    log.info(
                            "提现申请已处理，跳过重复打款，withdrawApplyId={}, status={}",
                            memberWithdrawApply.getId(),
                            memberWithdrawApply.getApplyStatus());
                    break;
                }
                memberWalletService.withdrawal(memberWithdrawalMessage.getMemberWithdrawApplyId());
                break;
            case SUCCESS:
                // 提现成功扣减冻结金额
                memberWalletService.reduceFrozen(new MemberWalletUpdateDTO(
                        memberWithdrawalMessage.getPrice(),
                        memberWithdrawalMessage.getMemberId(),
                        "余额提现成功",
                        DepositServiceTypeEnum.WALLET_WITHDRAWAL.name()));
                break;
            case ERROR:
                // 提现失败解冻余额至可用余额
                memberWalletService.increaseWithdrawal(new MemberWalletUpdateDTO(
                        memberWithdrawalMessage.getPrice(),
                        memberWithdrawalMessage.getMemberId(),
                        "微信转账失败，提现金额已退回",
                        DepositServiceTypeEnum.WALLET_WITHDRAWAL.name()));
                break;
            case FAIL_AUDITING:
                // 审核拒绝解冻余额至可用余额
                memberWalletService.increaseWithdrawal(new MemberWalletUpdateDTO(
                        memberWithdrawalMessage.getPrice(),
                        memberWithdrawalMessage.getMemberId(),
                        "提现审核未通过，冻结金额已退回",
                        DepositServiceTypeEnum.WALLET_WITHDRAWAL.name()));
                break;
            default:
                break;
        }
    }

    private void retryWithdrawalLater(MemberWithdrawalMessage memberWithdrawalMessage) {
        int retryCount = memberWithdrawalMessage.getRetryCount() == null ? 0 : memberWithdrawalMessage.getRetryCount();
        if (retryCount >= WITHDRAWAL_RETRY_LIMIT) {
            log.error(
                    "?????????????????????????withdrawApplyId={}", memberWithdrawalMessage.getMemberWithdrawApplyId());
            return;
        }
        memberWithdrawalMessage.setRetryCount(retryCount + 1);
        String destination = rocketmqCustomProperties.getMemberTopic() + ":" + MemberTagsEnum.MEMBER_WITHDRAWAL.name();
        Message<MemberWithdrawalMessage> message =
                MessageBuilder.withPayload(memberWithdrawalMessage).build();
        breezeMessageTemplate.syncSend(destination, message, 3000, WITHDRAWAL_DELAY_TIME_LEVEL);
        log.warn(
                "???????????1??????withdrawApplyId={}, retryCount={}",
                memberWithdrawalMessage.getMemberWithdrawApplyId(),
                memberWithdrawalMessage.getRetryCount());
    }
}
