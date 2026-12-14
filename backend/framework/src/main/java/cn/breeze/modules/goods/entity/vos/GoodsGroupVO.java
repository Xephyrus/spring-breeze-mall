package cn.breeze.modules.goods.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 商品分组
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class GoodsGroupVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "分组名称")
    private String groupName;

    @Schema(description = "描述")
    private String description;
}
