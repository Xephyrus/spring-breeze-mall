package cn.breeze.modules.live.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 直播弹幕消息
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class LiveMessageVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "直播间ID")
    private String liveRoomId;

    @Schema(description = "直播名称")
    private String liveName;

    @Schema(description = "主播ID")
    private String liveUserId;

    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "用户头像")
    private String userFace;

    @Schema(description = "消息内容")
    private String message;

    @Schema(description = "IM群组ID")
    private String imGroupId;

    @Schema(description = "审核状态")
    private String authStatus;
}
