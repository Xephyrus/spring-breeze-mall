package cn.breeze.modules.goods.entity.dto;

import cn.breeze.common.vo.PageVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品规格分页查询参数
 *
 * @author Bulbasaur
 * @since 2020-02-23 9:14:33
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "商品规格查询参数")
public class SpecificationSearchDTO extends PageVO {

    private static final long serialVersionUID = 7483560600931934886L;

    @Schema(description = "规格名称")
    private String specName;
}
