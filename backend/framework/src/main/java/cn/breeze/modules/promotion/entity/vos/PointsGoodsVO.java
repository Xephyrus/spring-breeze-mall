package cn.breeze.modules.promotion.entity.vos;

import cn.breeze.modules.goods.entity.vo.GoodsSkuBriefVO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PositiveOrZero;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 积分商品视图。
 *
 * <p>不继承 {@code PointsGoods} 实体。
 *
 * @author paulG
 * @since 2021/1/13
 **/
@Data
@NoArgsConstructor
public class PointsGoodsVO implements Serializable {

    private static final long serialVersionUID = -5163709626742905057L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "原价")
    @PositiveOrZero(message = "积分商品价格不能小于0")
    private Double originalPrice;

    @Schema(description = "结算价")
    @PositiveOrZero(message = "积分商品价格不能小于0")
    private Double settlementPrice;

    @Schema(description = "积分商品分类ID")
    private String pointsGoodsCategoryId;

    @Schema(description = "积分商品分类名称")
    private String pointsGoodsCategoryName;

    @Schema(description = "缩略图")
    private String thumbnail;

    @Schema(description = "活动库存")
    private Integer activeStock;

    @Schema(description = "所需积分")
    private Long points;

    @Schema(description = "商品规格详细信息")
    private GoodsSkuBriefVO goodsSku;
}
