package cn.breeze.modules.member.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会员统计
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class MemberStatisticsDataVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "统计日期")
    private Date createDate;

    @Schema(description = "会员总数")
    private Long memberCount;

    @Schema(description = "新增会员数")
    private Long newlyAdded;

    @Schema(description = "活跃会员数")
    private Long activeQuantity;
}
