package cn.breeze.modules.member.entity.vo;

import java.io.Serializable;
import lombok.Data;

@Data
public class QRCodeLoginSessionVo implements Serializable {

    private static final long serialVersionUID = 8793639296995408322L;

    private String token;

    private Integer status;

    private long duration;

    private long userId;
}
