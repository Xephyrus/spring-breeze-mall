package cn.breeze.modules.member.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会员通知发送
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class MemberNoticeSenterVO implements Serializable {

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

    @Schema(description = "发送类型")
    private String sendType;
}
