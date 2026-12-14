package cn.breeze.modules.promotion.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 砍价参与记录入参 DTO。
 *
 * <p>不继承 {@code BargainActivityLog} 实体：字段显式列出，额外携带砍价商品 ID。
 *
 * @author qiuqiu
 * @date 2020-7-1
 */
@Data
@NoArgsConstructor
@Schema(description = "砍价活动参与记录对象")
public class BargainActivityDTO implements Serializable {

    private static final long serialVersionUID = 1L;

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

    @Schema(description = "砍价商品Id")
    private String bargainActivityGoodsId;
}
