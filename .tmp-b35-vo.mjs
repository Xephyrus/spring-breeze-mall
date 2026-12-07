import fs from 'node:fs'
const dir = 'backend/framework/src/main/java/cn/lili/modules/search/entity/vo'
fs.mkdirSync(dir, { recursive: true })
fs.writeFileSync(`${dir}/GoodsIndexVO.java`, `package cn.lili.modules.search.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 商品索引视图（搜索/足迹出参）。
 *
 * <p>不继承 {@code GoodsIndex}（ES 文档）：只暴露展示字段，检索内部字段
 * （属性列表、促销映射 JSON 等）不外泄。
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class GoodsIndexVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "索引ID")
    private String id;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "商品编号")
    private String sn;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "购买数量")
    private Integer buyCount;

    @Schema(description = "小图")
    private String small;

    @Schema(description = "缩略图")
    private String thumbnail;

    @Schema(description = "品牌ID")
    private String brandId;

    @Schema(description = "品牌名称")
    private String brandName;

    @Schema(description = "品牌图标")
    private String brandUrl;

    @Schema(description = "分类路径")
    private String categoryPath;

    @Schema(description = "分类名称路径")
    private String categoryNamePath;

    @Schema(description = "店铺分类路径")
    private String storeCategoryPath;

    @Schema(description = "店铺分类名称路径")
    private String storeCategoryNamePath;

    @Schema(description = "价格")
    private Double price;

    @Schema(description = "市场价")
    private Double marketPrice;

    @Schema(description = "促销价")
    private Double promotionPrice;

    @Schema(description = "积分")
    private Integer point;

    @Schema(description = "评论数")
    private Integer commentNum;

    @Schema(description = "好评数")
    private Integer highPraiseNum;

    @Schema(description = "评分")
    private Double grade;

    @Schema(description = "商品简介")
    private String intro;

    @Schema(description = "移动端简介")
    private String mobileIntro;

    @Schema(description = "是否自营")
    private Boolean selfOperated;

    @Schema(description = "是否推荐")
    private Boolean recommend;

    @Schema(description = "销售模式")
    private String salesModel;

    @Schema(description = "审核状态")
    private String authFlag;

    @Schema(description = "卖点")
    private String sellingPoint;

    @Schema(description = "上架状态")
    private String marketEnable;

    @Schema(description = "商品视频")
    private String goodsVideo;

    @Schema(description = "发布时间")
    private Date releaseTime;

    @Schema(description = "商品类型")
    private String goodsType;
}
`, 'utf8')
console.log('  ✓ GoodsIndexVO')
