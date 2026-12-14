package cn.breeze.modules.wechat.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 微信订单同步日志
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class WechatOrderSyncLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "微信交易单号")
    private String transactionId;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "操作")
    private String operation;

    @Schema(description = "触发类型")
    private String triggerType;

    @Schema(description = "操作人ID")
    private String operatorId;

    @Schema(description = "操作人名称")
    private String operatorName;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "请求摘要")
    private String requestHash;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "错误码")
    private String errorCode;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "完成时间")
    private Date finishTime;

    @Schema(description = "耗时(ms)")
    private Long durationMs;
}
