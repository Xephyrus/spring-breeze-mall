package cn.breeze.modules.promotion.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 砍价参与记录视图。
 *
 * @author qiuqiu
 */
@Data
@NoArgsConstructor
public class BargainActivityLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "砍价活动ID")
    private String bargainActivityId;

    @Schema(description = "砍价会员ID")
    private String bargainMemberId;

    @Schema(description = "砍价会员名称")
    private String bargainMemberName;

    @Schema(description = "砍价会员头像")
    private String bargainMemberFace;

    @Schema(description = "本次砍价金额")
    private Double bargainPrice;

    @Schema(description = "剩余金额")
    private Double surplusPrice;
}
