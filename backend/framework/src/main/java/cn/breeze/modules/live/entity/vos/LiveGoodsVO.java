package cn.breeze.modules.live.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 直播商品
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class LiveGoodsVO implements Serializable {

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

    @Schema(description = "库存")
    private String stock;

    @Schema(description = "价格")
    private Double price;

    @Schema(description = "缩略图")
    private String thumbnail;

    @Schema(description = "销量")
    private Integer salesCount;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "原价")
    private Double originPrice;

    @Schema(description = "直播间ID")
    private String liveRoomId;

    @Schema(description = "卖点")
    private String sellPoint;

    @Schema(description = "热度")
    private Integer popularity;

    @Schema(description = "是否隐藏")
    private Boolean hideFlag;

    @Schema(description = "是否可购买")
    private Boolean canBuyFlag;

    @Schema(description = "是否售罄")
    private Boolean soldOutFlag;

    @Schema(description = "是否推荐")
    private Boolean recommend;
}
