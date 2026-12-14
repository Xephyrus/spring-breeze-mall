package cn.breeze.modules.goods.entity.dto;

import cn.breeze.modules.goods.convert.GoodsConvertMapper;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author paulG
 * @since 2022/6/13
 **/
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
public class GoodsSkuDTO implements Serializable {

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

    private static final long serialVersionUID = 6600436187015048097L;

    private List<GoodsParamsDTO> goodsParamDTOS;

    @Schema(description = "商品参数json")
    private String params;

    @Schema(description = "品牌名称")
    @TableField(exist = false)
    private String brandName;

    @Schema(description = "品牌logo")
    @TableField(exist = false)
    private String brandLogo;

    @Schema(description = "商品SPU建档时间")
    @TableField(exist = false)
    private Date goodsCreateTime;

    public GoodsSkuDTO(GoodsSku goodsSku, List<GoodsParamsDTO> goodsParamDTOS) {
        GoodsConvertMapper.INSTANCE.copyGoodsSkuDto(goodsSku, this);
        this.goodsParamDTOS = goodsParamDTOS;
    }
}
