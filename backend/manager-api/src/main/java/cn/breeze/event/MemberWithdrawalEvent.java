package cn.breeze.event;

import cn.breeze.modules.wallet.entity.dto.MemberWithdrawalMessage;

/**
 * 客户提现消息
 *
 * @author Chopper
 * @since 2020/11/17 7:13 下午
 */
public interface MemberWithdrawalEvent {

    /**
     * 客户提现
     *
     * @param memberWithdrawalMessage 提现对象
     */
    void memberWithdrawal(MemberWithdrawalMessage memberWithdrawalMessage);
}
