import fs from 'node:fs'

// 1) SeckillApplyVO 扁平化
fs.writeFileSync('backend/framework/src/main/java/cn/lili/modules/promotion/entity/vos/SeckillApplyVO.java', `package cn.lili.modules.promotion.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 秒杀活动申请视图（入参/出参共用）。
 *
 * <p>不继承 {@code SeckillApply} 实体：字段显式列出。
 *
 * @author paulG
 * @since 2020/8/21
 **/
@Data
@NoArgsConstructor
public class SeckillApplyVO implements Serializable {

    private static final long serialVersionUID = 7076774723400062602L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "秒杀活动ID")
    private String seckillId;

    @Schema(description = "时间段")
    private Integer timeLine;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "秒杀价格")
    private Double price;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "申请状态")
    private String promotionApplyStatus;

    @Schema(description = "失败原因")
    private String failReason;

    @Schema(description = "已售数量")
    private Integer salesNum;

    @Schema(description = "原价")
    private Double originalPrice;

    @Schema(description = "编号")
    private String sn;

    @Schema(description = "规格")
    private String simpleSpecs;

    @Schema(description = "缩略图")
    private String thumbnail;
}
`, 'utf8')
console.log('  ✓ SeckillApplyVO 扁平化')

// 2) mapper
const m = 'backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
if (!t.includes('toSeckillApply(SeckillApplyVO')) {
  const lines = t.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  t = [...lines.slice(0, last),
    '    /**',
    '     * 秒杀申请视图 → 实体。',
    '     *',
    '     * @param vo 申请视图',
    '     * @return 申请实体',
    '     */',
    '    SeckillApply toSeckillApply(SeckillApplyVO vo);',
    ...lines.slice(last)].join('\r\n')
  if (!t.includes('import cn.lili.modules.promotion.entity.dos.SeckillApply;')) {
    t = t.replace(/^import /m, 'import cn.lili.modules.promotion.entity.dos.SeckillApply;\nimport ')
  }
  fs.writeFileSync(m, t, 'utf8')
  console.log('  ✓ mapper.toSeckillApply')
}
