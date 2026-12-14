package cn.breeze.modules.live.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 直播用户
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class LiveUserVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "直播间ID")
    private String liveRoomId;

    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "用户头像")
    private String userFace;

    @Schema(description = "观看时长")
    private String watchTime;

    @Schema(description = "是否禁言")
    private Boolean muteFlag;

    @Schema(description = "消费金额")
    private Double amount;
}
