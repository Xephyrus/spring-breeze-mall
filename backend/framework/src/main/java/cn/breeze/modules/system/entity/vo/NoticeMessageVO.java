package cn.breeze.modules.system.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通知模板
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class NoticeMessageVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "通知节点")
    private String noticeNode;

    @Schema(description = "标题")
    private String noticeTitle;

    @Schema(description = "内容")
    private String noticeContent;

    @Schema(description = "状态")
    private String noticeStatus;

    @Schema(description = "变量")
    private String variable;

    @Schema(description = "场景编码")
    private String sceneCode;

    @Schema(description = "类型")
    private String type;

    @Schema(description = "短信状态")
    private String smsStatus;

    @Schema(description = "短信模板编码")
    private String smsTemplateCode;

    @Schema(description = "短信内容")
    private String smsContent;

    @Schema(description = "邮件状态")
    private String emailStatus;

    @Schema(description = "邮件内容")
    private String emailContent;
}
