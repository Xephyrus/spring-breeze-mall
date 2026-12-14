package cn.breeze.modules.member.token;

import cn.breeze.common.context.ThreadContextHolder;
import cn.breeze.common.enums.ClientTypeEnum;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.security.token.Token;
import cn.breeze.common.security.token.TokenUtil;
import cn.breeze.common.security.token.base.AbstractTokenGenerate;
import cn.breeze.message.BreezeMessageTemplate;
import cn.breeze.message.MessageSendCallbackBuilder;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.rocketmq.tags.MemberTagsEnum;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 客户token生成
 *
 * @author Chopper
 * @version v4.0
 * @since 2020/11/16 10:50
 */
@Component
@RequiredArgsConstructor
public class MemberTokenGenerate extends AbstractTokenGenerate<Member> {
    private final TokenUtil tokenUtil;
    private final RocketmqCustomProperties rocketmqCustomProperties;

    private final BreezeMessageTemplate breezeMessageTemplate;

    @Override
    public Token createToken(Member member, Boolean longTerm) {

        ClientTypeEnum clientTypeEnum;
        try {
            // 获取客户端类型
            String clientType = ThreadContextHolder.getHttpRequest().getHeader("clientType");
            // 如果客户端为空，则缺省值为PC，pc第三方登录时不会传递此参数
            if (clientType == null) {
                clientTypeEnum = ClientTypeEnum.PC;
            } else {
                clientTypeEnum = ClientTypeEnum.valueOf(clientType);
            }
        } catch (Exception e) {
            clientTypeEnum = ClientTypeEnum.UNKNOWN;
        }
        // 记录最后登录时间，客户端类型
        member.setLastLoginDate(new Date());
        member.setClientEnum(clientTypeEnum.name());
        if (breezeMessageTemplate != null) {
            String destination = rocketmqCustomProperties.getMemberTopic() + ":" + MemberTagsEnum.MEMBER_LOGIN.name();
            breezeMessageTemplate.asyncSend(destination, member, MessageSendCallbackBuilder.commonCallback());
        }

        AuthUser authUser = AuthUser.builder()
                .username(member.getUsername())
                .face(member.getFace())
                .id(member.getId())
                .role(UserEnums.MEMBER)
                .nickName(member.getNickName())
                .longTerm(longTerm)
                .build();
        // 登陆成功生成token
        return tokenUtil.createToken(authUser);
    }

    @Override
    public Token refreshToken(String refreshToken) {
        return tokenUtil.refreshToken(refreshToken);
    }
}
