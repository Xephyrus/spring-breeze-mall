package cn.breeze.modules.member.entity.vo;

import cn.breeze.common.security.token.Token;
import lombok.Data;

@Data
public class QRLoginResultVo {

    private Token token;

    private int status;
}
