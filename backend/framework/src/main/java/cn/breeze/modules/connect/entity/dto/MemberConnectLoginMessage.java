package cn.breeze.modules.connect.entity.dto;

import cn.breeze.modules.member.entity.dos.Member;
import lombok.Data;

/**
 * 客户联合登录消息
 */
@Data
public class MemberConnectLoginMessage {

    private Member member;
    private ConnectAuthUser connectAuthUser;
}
