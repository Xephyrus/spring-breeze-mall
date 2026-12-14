package cn.breeze.modules.member.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会员通知记录
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class MemberNoticeLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "会员ID集合")
    private String memberIds;

    @Schema(description = "管理员ID")
    private String adminId;

    @Schema(description = "管理员名称")
    private String adminName;

    @Schema(description = "发送时间")
    private Date sendTime;

    @Schema(description = "发送类型")
    private Integer sendType;
}
