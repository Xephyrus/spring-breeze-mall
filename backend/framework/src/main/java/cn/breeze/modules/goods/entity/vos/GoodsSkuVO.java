package cn.breeze.modules.goods.entity.vos;

import cn.breeze.modules.goods.convert.GoodsConvertMapper;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 商品规格VO
 *
 * @author paulG
 * @since 2020-02-26 23:24:13
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
public class GoodsSkuVO implements Serializable {

    private String goodsId;
    private String specs;
    private String simpleSpecs;
    private String freightTemplateId;
    private Boolean promotionFlag;
    private Double promotionPrice;
    private String goodsName;
    private String sn;
    private String brandId;
    private String categoryPath;
    private String goodsUnit;
    private String sellingPoint;
    private Double weight;
    private String marketEnable;
    private String intro;
    private Double price;
    private Double cost;
    private Integer viewCount;
    private Integer buyCount;
    private Integer virtualSales;
    private Integer quantity;
    private Double grade;
    private String thumbnail;
    private String big;
    private String small;
    private String original;
    private String storeCategoryPath;
    private Integer commentNum;
    private String storeId;
    private String storeName;
    private String templateId;
    private String authFlag;
    private String authMessage;
    private String underMessage;
    private Boolean selfOperated;
    private String mobileIntro;
    private String goodsVideo;
    private Boolean recommend;
    private String salesModel;
    private String goodsType;
    private Integer alertQuantity;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private static final long serialVersionUID = -7651149660489332344L;

    @Schema(description = "规格列表")
    private List<SpecValueVO> specList;

    @Schema(description = "商品图片")
    private List<String> goodsGalleryList;

    @Schema(description = "预约时段可约数量（发品回显）")
    private List<Map<String, Object>> slotCapacities;

    public GoodsSkuVO(GoodsSku goodsSku) {
        GoodsConvertMapper.INSTANCE.copyGoodsSku(goodsSku, this);
    }
}
