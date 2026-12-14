package cn.breeze.modules.message.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 站内信消息DTO
 *
 * @author Chopper
 * @since 2020/12/8 9:46
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class NoticeMessageDetailDTO implements Serializable {

    private String noticeNode;
    private String noticeTitle;
    private String noticeContent;
    private String noticeStatus;
    private String variable;
    private String sceneCode;
    private String type;
    private String smsStatus;
    private String smsTemplateCode;
    private String smsContent;
    private String emailStatus;
    private String emailContent;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    @Schema(description = "消息变量")
    private List<String> variables;
}
