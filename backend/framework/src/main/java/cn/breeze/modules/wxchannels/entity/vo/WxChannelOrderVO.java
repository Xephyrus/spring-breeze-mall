package cn.breeze.modules.wxchannels.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 视频号订单
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class WxChannelOrderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "视频号订单号")
    private String channelOrderSn;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员昵称")
    private String memberNickName;

    @Schema(description = "金额")
    private Double amount;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "视频号名称")
    private String channelName;

    @Schema(description = "场景")
    private String scene;
}
