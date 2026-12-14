package cn.breeze.modules.goods.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 直播商品VO
 *
 * @author Bulbasaur
 * @since 2021/5/26 6:09 下午
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class CommodityVO implements Serializable {

    private String goodsImage;
    private String name;
    private Integer priceType;
    private Double price;
    private Double price2;
    private String url;
    private Integer liveGoodsId;
    private String auditId;
    private String auditStatus;
    private String storeId;
    private String goodsId;
    private String skuId;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    @Schema(description = "SKU库存")
    private Integer quantity;

    @Schema(description = "店铺名称")
    private String storeName;
}
