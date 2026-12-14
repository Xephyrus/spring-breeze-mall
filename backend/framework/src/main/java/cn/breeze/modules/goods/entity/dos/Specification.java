package cn.breeze.modules.goods.entity.dos;

import cn.breeze.mybatis.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品规格
 *
 * @author Bulbasaur
 * @since 2020-02-23 9:14:33
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("breeze_specification")
@Schema(description = "商品规格")
public class Specification extends BaseEntity {

    private static final long serialVersionUID = 7483560600931934884L;

    @Schema(description = "规格名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String specName;
}
