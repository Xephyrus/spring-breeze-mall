package cn.breeze.modules.goods.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 商品计量单位视图。
 *
 * @author Bulbasaur
 * @since 2020/11/26
 */
@Data
@NoArgsConstructor
@Schema(description = "商品计量单位")
public class GoodsUnitVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "计量单位名称")
    private String name;
}
