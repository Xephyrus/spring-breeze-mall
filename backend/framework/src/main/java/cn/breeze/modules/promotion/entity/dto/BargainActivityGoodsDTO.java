package cn.breeze.modules.promotion.entity.dto;

import cn.breeze.modules.goods.entity.dos.GoodsSku;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PositiveOrZero;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 砍价活动商品 DTO（入参/出参共用）。
 *
 * <p>不继承 {@code BargainActivityGoods} 实体。
 *
 * @author qiuqiu
 * @since 2020/8/21
 **/
@Data
@NoArgsConstructor
public class BargainActivityGoodsDTO implements Serializable {

    private static final long serialVersionUID = 1969340823809319805L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "结算价")
    @PositiveOrZero(message = "砍价金额不能小于0")
    private Double settlementPrice;

    @Schema(description = "原价")
    @PositiveOrZero(message = "砍价金额不能小于0")
    private Double originalPrice;

    @Schema(description = "购买价")
    @PositiveOrZero(message = "砍价金额不能小于0")
    private Double purchasePrice;

    @Schema(description = "活动名称")
    private String promotionName;

    @Schema(description = "活动开始时间")
    private Date startTime;

    @Schema(description = "活动结束时间")
    private Date endTime;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "范围类型")
    private String scopeType;

    @Schema(description = "范围ID")
    private String scopeId;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "缩略图")
    private String thumbnail;

    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "最低价")
    @PositiveOrZero(message = "砍价金额不能小于0")
    private Double lowestPrice;

    @Schema(description = "最高价")
    @PositiveOrZero(message = "砍价金额不能小于0")
    private Double highestPrice;

    @Schema(description = "商品规格详细信息")
    private GoodsSku goodsSku;
}
