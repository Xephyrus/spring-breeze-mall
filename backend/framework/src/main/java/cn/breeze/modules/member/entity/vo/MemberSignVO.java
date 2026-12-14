package cn.breeze.modules.member.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会员签到
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class MemberSignVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "连续签到天数")
    private Integer signDay;

    @Schema(description = "签到日")
    private Integer day;
}
