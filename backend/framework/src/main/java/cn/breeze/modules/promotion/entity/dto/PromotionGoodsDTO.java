package cn.breeze.modules.promotion.entity.dto;

import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 促销商品数据传输对象
 *
 * @author paulG
 * @since 2020/10/9
 **/
@EqualsAndHashCode(callSuper = false)
@Data
@NoArgsConstructor
public class PromotionGoodsDTO implements Serializable {

    private String storeId;
    private String storeName;
    private String skuId;
    private String thumbnail;
    private Date startTime;
    private Date endTime;
    private String promotionId;
    private String promotionType;
    private String goodsType;
    private String title;
    private Integer num;
    private Double originalPrice;
    private Double price;
    private Long points;
    private Integer limitNum;
    private Integer quantity;
    private String categoryPath;
    private String scopeType;
    private String scopeId;
    private String sn;
    private String simpleSpecs;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private static final long serialVersionUID = 9206970681612883421L;

    @Schema(description = "商品id")
    private String goodsId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "商品图片")
    private String goodsImage;

    public PromotionGoodsDTO(GoodsSku sku) {
        if (sku != null) {
            PromotionConvertMapper.INSTANCE.applySkuToDto(sku, this);
            this.setSkuId(sku.getId());
            this.setOriginalPrice(sku.getPrice());
        }
    }
}
