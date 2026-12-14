package cn.breeze.modules.goods.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * 商品规格展示对象
 *
 * @author Bulbasaur
 * @since 2020-02-23 9:14:33
 */
@Data
@Schema(description = "商品规格VO")
public class SpecificationVO implements Serializable {

    private static final long serialVersionUID = 7483560600931934887L;

    @Schema(description = "规格ID")
    private String id;

    @Schema(description = "规格名称")
    private String specName;

    @Schema(description = "规格值")
    private List<String> values;

    @Schema(description = "关联分类ID")
    private List<String> categoryIds;
}
