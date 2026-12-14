package cn.breeze.modules.member.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分组成员
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class MemberGroupUserVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "分组ID")
    private String groupId;

    @Schema(description = "会员ID")
    private String memberId;
}
