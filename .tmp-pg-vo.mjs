import fs from 'node:fs'

// 1) PointsGoodsVO 扁平化
fs.writeFileSync('backend/framework/src/main/java/cn/lili/modules/promotion/entity/vos/PointsGoodsVO.java', `package cn.lili.modules.promotion.entity.vos;

import cn.lili.modules.goods.entity.dos.GoodsSku;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 积分商品视图。
 *
 * <p>不继承 {@code PointsGoods} 实体。
 *
 * @author paulG
 * @since 2021/1/13
 **/
@Data
@NoArgsConstructor
public class PointsGoodsVO implements Serializable {

    private static final long serialVersionUID = -5163709626742905057L;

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

    @Schema(description = "原价")
    private Double originalPrice;

    @Schema(description = "结算价")
    private Double settlementPrice;

    @Schema(description = "积分商品分类ID")
    private String pointsGoodsCategoryId;

    @Schema(description = "积分商品分类名称")
    private String pointsGoodsCategoryName;

    @Schema(description = "缩略图")
    private String thumbnail;

    @Schema(description = "活动库存")
    private Integer activeStock;

    @Schema(description = "所需积分")
    private Long points;

    @Schema(description = "商品规格详细信息")
    private GoodsSku goodsSku;
}
`, 'utf8')
console.log('  ✓ PointsGoodsVO 扁平化')

// 2) mapper: VO → 实体
const m = 'backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
if (!t.includes('toPointsGoods(PointsGoodsVO')) {
  t = t.replace('    void copyPointsGoods(PointsGoods source, @MappingTarget PointsGoodsVO target);',
`    void copyPointsGoods(PointsGoods source, @MappingTarget PointsGoodsVO target);

    /**
     * 积分商品视图 → 实体（库存更新场景）。
     *
     * @param vo 积分商品视图
     * @return 实体
     */
    PointsGoods toPointsGoods(PointsGoodsVO vo);`)
  fs.writeFileSync(m, t, 'utf8')
  console.log('  ✓ mapper.toPointsGoods')
}
