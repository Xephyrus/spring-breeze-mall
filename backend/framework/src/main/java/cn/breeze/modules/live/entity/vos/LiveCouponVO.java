package cn.breeze.modules.live.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 直播优惠券
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class LiveCouponVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "优惠券ID")
    private String couponId;

    @Schema(description = "优惠券价格")
    private Double couponPrice;

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "直播间ID")
    private String liveRoomId;

    @Schema(description = "直播间名称")
    private String liveRoomName;

    @Schema(description = "是否隐藏")
    private Boolean hideFlag;

    @Schema(description = "是否推荐")
    private Boolean recommend;
}
