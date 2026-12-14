package cn.breeze.modules.wxchannels.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 视频号商品
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class WxChannelGoodsVO implements Serializable {

    private static final long serialVersionUID = 1L;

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

    @Schema(description = "商品图片")
    private String goodsImage;

    @Schema(description = "类目ID")
    private String categoryId;

    @Schema(description = "类目名称")
    private String categoryName;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "成本价")
    private Double costPrice;

    @Schema(description = "视频号价")
    private Double channelPrice;

    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "状态")
    private String status;
}
