package cn.breeze.listener;

import cn.breeze.common.utils.JsonUtil;
import cn.breeze.event.*;
import cn.breeze.message.QueueMessage;
import cn.breeze.modules.connect.entity.dto.MemberConnectLoginMessage;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.dos.MemberSign;
import cn.breeze.modules.member.entity.dto.MemberPointMessage;
import cn.breeze.modules.member.service.MemberSignService;
import cn.breeze.modules.wallet.entity.dto.MemberWithdrawalMessage;
import cn.breeze.rocketmq.tags.MemberTagsEnum;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 客户消息
 *
 * @author paulG
 * @since 2020/12/9
 **/
@Component
@Slf4j
@RequiredArgsConstructor
public class MemberMessageListener {

    /**
     * 客户签到
     */
    private final MemberSignService memberSignService;
    /**
     * 客户积分变化
     */
    private final List<MemberPointChangeEvent> memberPointChangeEvents;
    /**
     * 客户提现
     */
    private final List<MemberWithdrawalEvent> memberWithdrawalEvents;
    /**
     * 客户注册
     */
    private final List<MemberRegisterEvent> memberSignEvents;

    /**
     * 客户注册
     */
    private final List<MemberLoginEvent> memberLoginEvents;

    private final List<MemberInfoChangeEvent> memberInfoChangeEvents;
    private final List<MemberConnectLoginEvent> memberConnectLoginEvents;

    public void onMessage(QueueMessage messageExt) {
        switch (MemberTagsEnum.valueOf(messageExt.getTags())) {
            // 客户注册
            case MEMBER_REGISTER:
                for (MemberRegisterEvent memberRegisterEvent : memberSignEvents) {
                    try {
                        Member member = JsonUtil.parseObject(new String(messageExt.getBody()), Member.class);
                        memberRegisterEvent.memberRegister(member);
                    } catch (Exception e) {
                        log.error(
                                "客户{},在{}业务中，状态修改事件执行异常",
                                new String(messageExt.getBody()),
                                memberRegisterEvent.getClass().getName(),
                                e);
                    }
                }
                break;
            // 用户登录
            case MEMBER_LOGIN:
                for (MemberLoginEvent memberLoginEvent : memberLoginEvents) {
                    try {
                        Member member = JsonUtil.parseObject(new String(messageExt.getBody()), Member.class);
                        memberLoginEvent.memberLogin(member);
                    } catch (Exception e) {
                        log.error(
                                "客户{},在{}业务中，状态修改事件执行异常",
                                new String(messageExt.getBody()),
                                memberLoginEvent.getClass().getName(),
                                e);
                    }
                }
                break;
            // 客户签到
            case MEMBER_SING:
                MemberSign memberSign = JsonUtil.parseObject(new String(messageExt.getBody()), MemberSign.class);
                memberSignService.memberSignSendPoint(memberSign.getMemberId(), memberSign.getSignDay());
                break;
            // 客户积分变动
            case MEMBER_POINT_CHANGE:
                for (MemberPointChangeEvent memberPointChangeEvent : memberPointChangeEvents) {
                    try {
                        MemberPointMessage memberPointMessage =
                                JsonUtil.parseObject(new String(messageExt.getBody()), MemberPointMessage.class);
                        memberPointChangeEvent.memberPointChange(memberPointMessage);
                    } catch (Exception e) {
                        log.error(
                                "客户{},在{}业务中，状态修改事件执行异常",
                                new String(messageExt.getBody()),
                                memberPointChangeEvent.getClass().getName(),
                                e);
                    }
                }
                break;
            // 客户信息更改
            case MEMBER_INFO_EDIT:
                for (MemberInfoChangeEvent memberInfoChangeEvent : memberInfoChangeEvents) {
                    try {
                        Member member = JsonUtil.parseObject(new String(messageExt.getBody()), Member.class);
                        memberInfoChangeEvent.memberInfoChange(member);
                    } catch (Exception e) {
                        log.error(
                                "客户{},在{}业务中，提现事件执行异常",
                                new String(messageExt.getBody()),
                                memberInfoChangeEvent.getClass().getName(),
                                e);
                    }
                }
                break;
            // 客户提现
            case MEMBER_WITHDRAWAL:
                for (MemberWithdrawalEvent memberWithdrawalEvent : memberWithdrawalEvents) {
                    try {
                        MemberWithdrawalMessage memberWithdrawalMessage =
                                JsonUtil.parseObject(new String(messageExt.getBody()), MemberWithdrawalMessage.class);
                        memberWithdrawalEvent.memberWithdrawal(memberWithdrawalMessage);
                    } catch (Exception e) {
                        log.error(
                                "客户{},在{}业务中，提现事件执行异常",
                                new String(messageExt.getBody()),
                                memberWithdrawalEvent.getClass().getName(),
                                e);
                    }
                }
                break;
            // 用户第三方登录
            case MEMBER_CONNECT_LOGIN:
                for (MemberConnectLoginEvent memberConnectLoginEvent : memberConnectLoginEvents) {
                    try {
                        MemberConnectLoginMessage memberConnectLoginMessage =
                                JsonUtil.parseObject(new String(messageExt.getBody()), MemberConnectLoginMessage.class);
                        memberConnectLoginEvent.memberConnectLogin(
                                memberConnectLoginMessage.getMember(), memberConnectLoginMessage.getConnectAuthUser());
                    } catch (Exception e) {
                        log.error(
                                "客户{},在{}业务中，状态修改事件执行异常",
                                new String(messageExt.getBody()),
                                memberConnectLoginEvent.getClass().getName(),
                                e);
                    }
                }
                break;
            default:
                break;
        }
    }
}
