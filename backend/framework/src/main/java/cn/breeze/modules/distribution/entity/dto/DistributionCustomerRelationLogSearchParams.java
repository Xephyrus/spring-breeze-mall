package cn.breeze.modules.distribution.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;
import lombok.Data;

/**
 * 客户关系变更日志查询条件（管理端）
 *
 * <p>与 {@link DistributionCustomerRelationSearchParams} 区分：后者查的是「当前关系」，
 * 这里查的是「变更日志」。
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
@Data
@Schema(description = "客户关系变更日志查询条件")
public class DistributionCustomerRelationLogSearchParams {

    @Schema(description = "客户昵称，模糊匹配")
    private String memberName;

    @Schema(description = "客户手机号，模糊匹配")
    private String memberMobile;

    @Schema(description = "变更类型")
    private String changeType;

    @Schema(description = "变更时间起（含）")
    private Date startDate;

    @Schema(description = "变更时间止（含当天）")
    private Date endDate;
}
