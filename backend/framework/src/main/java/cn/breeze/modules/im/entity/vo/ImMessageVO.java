package cn.breeze.modules.im.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * IM消息
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class ImMessageVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "发送者")
    private String fromUser;

    @Schema(description = "接收者")
    private String toUser;

    @Schema(description = "是否已读")
    private Boolean isRead;

    @Schema(description = "消息类型")
    private cn.breeze.modules.im.entity.enums.MessageTypeEnum messageType;

    @Schema(description = "会话ID")
    private String talkId;

    @Schema(description = "消息文本")
    private String text;
}
