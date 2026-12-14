package cn.breeze.modules.goods.entity.dos;

import cn.breeze.mybatis.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品规格值
 *
 * @author Bulbasaur
 * @since 2020-02-23 9:14:33
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("breeze_specification_value")
@Schema(description = "商品规格值")
public class SpecificationValue extends BaseEntity {

    private static final long serialVersionUID = -566510714456317007L;

    @Schema(description = "规格ID")
    private String specificationId;

    @Schema(description = "规格值")
    private String specValue;

    @Schema(description = "排序")
    private Integer sortOrder;
}
