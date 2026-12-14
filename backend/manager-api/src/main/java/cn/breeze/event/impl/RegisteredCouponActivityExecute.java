package cn.breeze.event.impl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.utils.Strings;
import cn.breeze.event.MemberRegisterEvent;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.promotion.entity.dto.CouponActivityTrigger;
import cn.breeze.modules.promotion.entity.enums.CouponActivityTypeEnum;
import cn.breeze.modules.promotion.service.CouponActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 注册赠券活动
 *
 * @author Bulbasaur
 * @since 2021/5/24 10:48 上午
 */
@Component
@RequiredArgsConstructor
public class RegisteredCouponActivityExecute implements MemberRegisterEvent {

    private final CouponActivityService couponActivityService;

    private final MemberService memberService;
    private final Cache<Object> cache;

    /**
     * 获取进行中的注册赠券的优惠券活动
     * 发送注册赠券
     *
     * @param member 客户
     */
    @Override
    public void memberRegister(Member member) {
        // 用户注册赠券
        couponActivityService.trigger(CouponActivityTrigger.builder()
                .nickName(member.getNickName())
                .userId(member.getId())
                .couponActivityTypeEnum(CouponActivityTypeEnum.REGISTERED)
                .build());
        // 邀请人赠券
        String memberId = cache.get(CachePrefix.INVITER.getPrefix() + member.getId());
        if (Strings.isNotEmpty(memberId)) {
            // 邀请人
            Member inviter = memberService.getById(memberId);
            couponActivityService.trigger(CouponActivityTrigger.builder()
                    .nickName(inviter.getNickName())
                    .userId(inviter.getId())
                    .couponActivityTypeEnum(CouponActivityTypeEnum.INVITE_NEW)
                    .build());
        }
    }
}
