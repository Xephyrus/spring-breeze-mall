package cn.breeze.modules.wechat.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 微信小程序订阅消息
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class WechatMPMessageVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "模板ID")
    private String templateId;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "关键词")
    private String keywords;

    @Schema(description = "关键词文本")
    private String keywordsText;

    @Schema(description = "是否启用")
    private Boolean enable;

    @Schema(description = "订单状态")
    private String orderStatus;

    @Schema(description = "场景编码")
    private String sceneCode;
}
