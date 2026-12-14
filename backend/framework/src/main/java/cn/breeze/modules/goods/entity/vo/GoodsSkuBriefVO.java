package cn.breeze.modules.goods.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * 商品 SKU 展示视图（精简版）。
 *
 * <p>用于「嵌套在其它 VO 里」的场景，例如积分商品详情 {@code PointsGoodsVO.goodsSku}、
 * 砍价商品 {@code BargainActivityGoodsVO.goodsSku}。这些场景只需要展示信息，
 * 不应该把整个 {@code GoodsSku} 实体（40+ 字段，含后台配置字段）塞进响应。
 *
 * <p>字段取自买家端实际读取的集合；如需新增，先在 `apps/buyer` 里确认用法再放进来。
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
@Data
@Schema(description = "商品SKU展示信息（精简）")
public class GoodsSkuBriefVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "SKU ID")
    private String id;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "商品类型")
    private String goodsType;

    @Schema(description = "商品缩略图")
    private String thumbnail;

    @Schema(description = "商品价格")
    private Double price;

    @Schema(description = "促销价")
    private Double promotionPrice;

    @Schema(description = "是否开启促销")
    private Boolean promotionFlag;

    @Schema(description = "库存")
    private Integer quantity;

    @Schema(description = "卖点")
    private String sellingPoint;

    @Schema(description = "商品简介")
    private String intro;

    @Schema(description = "重量")
    private Double weight;

    @Schema(description = "规格")
    private String specs;

    @Schema(description = "简单规格")
    private String simpleSpecs;

    @Schema(description = "商品编号")
    private String sn;

    @Schema(description = "上架状态")
    private String marketEnable;

    @Schema(description = "店铺ID")
    private String storeId;
}
