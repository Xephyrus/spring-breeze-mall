package cn.breeze.modules.member.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会员等级视图。
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class MemberGradeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "等级名称")
    private String gradeName;

    @Schema(description = "是否默认等级")
    private Boolean isDefault;

    @Schema(description = "等级图片")
    private String gradeImage;

    @Schema(description = "等级背景")
    private String gradeBackground;

    @Schema(description = "等级字体颜色")
    private String gradeFontColor;

    @Schema(description = "所需经验值")
    private Integer requiredExperience;

    @Schema(description = "排序")
    private Integer gradeSort;

    @Schema(description = "状态")
    private String gradeState;

    @Schema(description = "权益ID集合")
    private String benefitIds;
}
