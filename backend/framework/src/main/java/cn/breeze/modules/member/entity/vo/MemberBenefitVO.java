package cn.breeze.modules.member.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会员权益
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class MemberBenefitVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "权益名称")
    private String benefitName;

    @Schema(description = "权益图标")
    private String benefitLogo;

    @Schema(description = "权益类型")
    private String benefitType;

    @Schema(description = "权益描述")
    private String benefitDesc;

    @Schema(description = "排序")
    private Integer benefitSort;

    @Schema(description = "状态")
    private String benefitState;

    @Schema(description = "权益配置")
    private String benefitConfig;
}
