package cn.breeze.modules.member.serviceimpl;

import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.CurrencyUtil;
import cn.breeze.common.utils.DateUtil;
import cn.breeze.message.BreezeMessageTemplate;
import cn.breeze.message.MessageSendCallbackBuilder;
import cn.breeze.modules.member.entity.dos.MemberSign;
import cn.breeze.modules.member.entity.enums.ExperienceRuleEnum;
import cn.breeze.modules.member.entity.enums.PointTypeEnum;
import cn.breeze.modules.member.service.MemberExperienceService;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.member.service.MemberSignService;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.dto.PointSetting;
import cn.breeze.modules.system.entity.dto.PointSettingItem;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import cn.breeze.rocketmq.tags.MemberTagsEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 客户签到业务层实现
 *
 * @author pikachu
 * @since 2020-02-25 14:10:16
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class MemberSignServiceImpl implements MemberSignService {

    /**
     * RocketMQ
     */
    private final BreezeMessageTemplate breezeMessageTemplate;
    /**
     * RocketMQ 配置
     */
    private final RocketmqCustomProperties rocketmqCustomProperties;
    /**
     * 配置
     */
    private final SettingService settingService;
    /**
     * 客户
     */
    private final MemberService memberService;

    private final MemberExperienceService memberExperienceService;

    private final cn.breeze.modules.member.repository.MemberSignRepository memberSignRepository;

    @Override
    public Boolean memberSign() {
        // 获取当前客户信息
        AuthUser authUser = UserContext.getCurrentUser();
        if (Objects.nonNull(authUser)) {
            // 获取当前用户当日签到日信息
            LambdaQueryWrapper<MemberSign> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(MemberSign::getMemberId, authUser.getId());
            queryWrapper.eq(MemberSign::getDay, DateUtil.getDayOfStart().intValue());
            List<MemberSign> signSize = memberSignRepository.listToday(authUser.getId());
            // 当日签到信息不为空
            if (!signSize.isEmpty()) {
                throw new ServiceException(ResultCode.MEMBER_SIGN_REPEAT);
            }
            // 当前签到天数的前一天日期
            List<MemberSign> signs = memberSignRepository.listBeforeToday(authUser.getId());
            // 构建参数
            MemberSign memberSign = new MemberSign();
            memberSign.setMemberId(authUser.getId());
            memberSign.setMemberName(authUser.getUsername());
            // 如果size大于0 说明昨天已经签到过，获取昨天的签到数，反之新签到
            if (!signs.isEmpty()) {
                // 截止目前为止 签到总天数 不带今天
                Integer signDay = signs.get(0).getSignDay();
                memberSign.setSignDay(CurrencyUtil.add(signDay, 1).intValue());
            } else {
                memberSign.setSignDay(1);
            }

            memberSign.setDay(DateUtil.getDayOfStart().intValue());
            try {
                memberSignRepository.insert(memberSign);
                // 签到成功后发送消息赠送积分
                String destination =
                        rocketmqCustomProperties.getMemberTopic() + ":" + MemberTagsEnum.MEMBER_SING.name();
                breezeMessageTemplate.asyncSend(destination, memberSign, MessageSendCallbackBuilder.commonCallback());
                return true;
            } catch (Exception e) {
                throw new ServiceException(ResultCode.MEMBER_SIGN_REPEAT);
            }
        }
        throw new ServiceException(ResultCode.USER_NOT_LOGIN);
    }

    @Override
    public List<MemberSign> getMonthSignDay(String time) {
        // 获取当前客户
        AuthUser authUser = UserContext.getCurrentUser();
        if (authUser != null) {
            return memberSignRepository.listByMonth(authUser.getId(), time);
        }
        throw new ServiceException(ResultCode.USER_NOT_LOGIN);
    }

    @Override
    public void memberSignSendPoint(String memberId, Integer day) {
        try {
            // 获取签到积分赠送设置
            Setting setting = settingService.get(SettingEnum.POINT_SETTING.name());
            if (setting != null) {
                PointSetting pointSetting = JsonUtil.parseObject(setting.getSettingValue(), PointSetting.class);
                String content = "";
                // 赠送积分
                Long point = null;
                List<PointSettingItem> pointSettingItems = pointSetting.getPointSettingItems();
                if (!pointSettingItems.isEmpty()) {
                    for (PointSettingItem item : pointSettingItems) {
                        if (item.getDay().equals(day)) {
                            point = item.getPoint().longValue();
                            content = "客户连续签到" + day + "天，赠送积分" + point + "分";
                        }
                    }
                }
                // 如果他不处于连续赠送阶段，则只赠送签到积分数
                if (point == null && pointSetting.getSignIn() != null) {
                    point = Long.valueOf(pointSetting.getSignIn().toString());
                    content = "客户签到第" + day + "天，赠送积分" + point + "分";
                }
                // 赠送客户积分
                memberService.updateMemberPoint(
                        point,
                        PointTypeEnum.INCREASE.name(),
                        memberId,
                        content,
                        cn.breeze.modules.member.entity.enums.PointSourceEnum.SIGN.name());
            }
            String signBizId = DateUtil.toString(new Date(), DateUtil.STANDARD_DATE_NO_UNDERLINE_FORMAT);
            memberExperienceService.grantExperience(memberId, ExperienceRuleEnum.SIGN_IN, signBizId, "客户签到赠送经验值");
        } catch (Exception e) {
            log.error("客户签到错误", e);
        }
    }
}
