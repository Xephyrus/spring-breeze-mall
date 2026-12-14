package cn.breeze.modules.goods.entity.vos;

import cn.breeze.modules.goods.entity.dto.GoodsParamsItemDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品VO
 *
 * @author pikachu
 * @since 2020-02-26 23:24:13
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class GoodsVO implements Serializable {

    private String goodsName;
    private String spuSn;
    private Double price;
    private String brandId;
    private String categoryPath;
    private String goodsUnit;
    private String sellingPoint;
    private String marketEnable;
    private String intro;
    private Integer buyCount;
    private Integer quantity;
    private Double grade;
    private String thumbnail;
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
    private Date scheduledUpperTime;
    private String scheduledUpperReason;
    private Date scheduledDownTime;
    private String scheduledDownReason;
    private Boolean selfOperated;
    private String mobileIntro;
    private String goodsVideo;
    private Boolean recommend;
    private String salesModel;
    private String goodsType;
    private String params;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private static final long serialVersionUID = 6377623919990713567L;

    @Schema(description = "分类名称")
    private List<String> categoryName;

    @Schema(description = "商品参数")
    private List<GoodsParamsItemDTO> goodsParamsDTOList;

    @Schema(description = "商品图片")
    private List<String> goodsGalleryList;

    @Schema(description = "sku列表")
    private List<GoodsSkuVO> skuList;

    @Schema(description = "预约商品设置（编辑回显）")
    private Map<String, Object> appointmentSettings;

    @Schema(description = "预约时段模板（编辑回显）")
    private Map<String, Object> appointmentSlotTemplate;
}
