package cn.breeze.modules.promotion.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 秒杀活动申请视图（入参/出参共用）。
 *
 * <p>不继承 {@code SeckillApply} 实体：字段显式列出。
 *
 * @author paulG
 * @since 2020/8/21
 **/
@Data
@NoArgsConstructor
public class SeckillApplyVO implements Serializable {

    private static final long serialVersionUID = 7076774723400062602L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "秒杀活动ID")
    private String seckillId;

    @Schema(description = "时间段")
    private Integer timeLine;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "秒杀价格")
    private Double price;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "申请状态")
    private String promotionApplyStatus;

    @Schema(description = "失败原因")
    private String failReason;

    @Schema(description = "已售数量")
    private Integer salesNum;

    @Schema(description = "原价")
    private Double originalPrice;

    @Schema(description = "编号")
    private String sn;

    @Schema(description = "规格")
    private String simpleSpecs;

    @Schema(description = "缩略图")
    private String thumbnail;
}
