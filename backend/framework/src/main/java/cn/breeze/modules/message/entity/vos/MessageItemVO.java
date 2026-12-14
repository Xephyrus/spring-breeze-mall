package cn.breeze.modules.message.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 站内消息
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class MessageItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "消息范围")
    private String messageRange;

    @Schema(description = "消息客户端")
    private String messageClient;

    @Schema(description = "用户ID集合")
    private String[] userIds;

    @Schema(description = "用户名集合")
    private String[] userNames;
}
