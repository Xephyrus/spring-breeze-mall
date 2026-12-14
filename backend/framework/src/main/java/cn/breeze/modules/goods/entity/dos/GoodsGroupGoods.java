package cn.breeze.modules.goods.entity.dos;

import cn.breeze.mybatis.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("breeze_goods_group_goods")
@Schema(description = "商品分组商品关联")
public class GoodsGroupGoods extends BaseEntity {

    @NotNull
    @Schema(description = "分组ID")
    private String groupId;

    @NotNull
    @Schema(description = "商品ID")
    private String goodsId;
}
