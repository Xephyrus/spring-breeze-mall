import fs from 'node:fs'

// 1) 扁平化
fs.writeFileSync('backend/framework/src/main/java/cn/lili/modules/promotion/entity/dto/BargainActivityGoodsDTO.java', `package cn.lili.modules.promotion.entity.dto;

import cn.lili.modules.goods.entity.dos.GoodsSku;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 砍价活动商品 DTO（入参/出参共用）。
 *
 * <p>不继承 {@code BargainActivityGoods} 实体。
 *
 * @author qiuqiu
 * @since 2020/8/21
 **/
@Data
@NoArgsConstructor
public class BargainActivityGoodsDTO implements Serializable {

    private static final long serialVersionUID = 1969340823809319805L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "结算价")
    private Double settlementPrice;

    @Schema(description = "原价")
    private Double originalPrice;

    @Schema(description = "购买价")
    private Double purchasePrice;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "缩略图")
    private String thumbnail;

    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "最低价")
    private Double lowestPrice;

    @Schema(description = "最高价")
    private Double highestPrice;

    @Schema(description = "商品规格详细信息")
    private GoodsSku goodsSku;
}
`, 'utf8')
console.log('  ✓ BargainActivityGoodsDTO 扁平化')

// 2) mapper
const m = 'backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
if (!t.includes('toBargainActivityGoods(')) {
  t = t.replace('    void copyBargainActivityGoodsDto(BargainActivityGoods source, @MappingTarget BargainActivityGoodsDTO target);',
`    void copyBargainActivityGoodsDto(BargainActivityGoods source, @MappingTarget BargainActivityGoodsDTO target);

    /**
     * 砍价商品 DTO → 实体（更新场景）。
     *
     * @param dto 砍价商品 DTO
     * @return 实体
     */
    BargainActivityGoods toBargainActivityGoods(BargainActivityGoodsDTO dto);`)
  fs.writeFileSync(m, t, 'utf8')
  console.log('  ✓ mapper')
}

// 3) service impl: updateById 转实体
const s = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/BargainActivityGoodsServiceImpl.java'
let st = fs.readFileSync(s, 'utf8')
st = st.replace('return this.updateById(bargainActivityGoodsDTO);', 'return this.updateById(PromotionConvertMapper.INSTANCE.toBargainActivityGoods(bargainActivityGoodsDTO));')
fs.writeFileSync(s, st, 'utf8')
console.log('  ✓ service')

// 4) StockUpdateExecute 三处
const x = 'backend/manager-api/src/main/java/cn/lili/event/impl/StockUpdateExecute.java'
let xt = fs.readFileSync(x, 'utf8')
xt = xt.split('bargainActivityGoodsService.updateById(bargainActivityGoodsDTO);')
  .join('bargainActivityGoodsService.updateById(PromotionConvertMapper.INSTANCE.toBargainActivityGoods(bargainActivityGoodsDTO));')
fs.writeFileSync(x, xt, 'utf8')
console.log('  ✓ StockUpdateExecute')
