package cn.breeze.modules.goods.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

/**
 * 商品规格保存参数
 *
 * @author Bulbasaur
 * @since 2020-02-23 9:14:33
 */
@Data
@Schema(description = "商品规格DTO")
public class SpecificationDTO implements Serializable {

    private static final long serialVersionUID = 7483560600931934885L;

    @Schema(description = "规格ID，编辑时必传")
    private String id;

    @Schema(description = "规格名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "规格名称不能为空")
    @Length(max = 64, message = "规格名称不能超过64个字符")
    private String specName;

    @Schema(description = "规格值")
    private List<String> values;

    @Schema(description = "关联分类ID")
    private List<String> categoryIds;
}
