package cn.breeze.modules.store.entity.dto;

import cn.breeze.modules.store.convert.StoreConvertMapper;
import cn.breeze.modules.store.entity.dos.FreightTemplateChild;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 模版详细配置
 *
 * @author pikachu
 * @since 2018-08-22 15:10:51
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
public class FreightTemplateChildDTO implements Serializable {

    private String freightTemplateId;
    private Double firstCompany;
    private Double firstPrice;
    private Double continuedCompany;
    private Double continuedPrice;
    private String area;
    private String areaId;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private static final long serialVersionUID = -4143478496868965214L;

    /**
     * @see cn.breeze.modules.store.entity.enums.FreightTemplateEnum
     */
    @NotEmpty(message = "计价方式不能为空")
    @Schema(
            description = "计价方式：按件、按重量",
            allowableValues = {"WEIGHT", "NUM"})
    private String pricingMethod;

    public FreightTemplateChildDTO(FreightTemplateChild freightTemplateChild) {
        StoreConvertMapper.INSTANCE.copyFreightTemplateChild(freightTemplateChild, this);
    }
}
