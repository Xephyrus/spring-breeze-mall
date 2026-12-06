import fs from 'node:fs'

// 1) GroupBuy 实体加临时字段
const e = 'backend/framework/src/main/java/cn/lili/modules/promotion/entity/dos/GroupBuy.java'
let t = fs.readFileSync(e, 'utf8')
if (!t.includes('promotionGoodsList')) {
  t = t.replace(`    @Schema(description = "拼团规则")
    private String groupBuyRule;`,
`    @Schema(description = "拼团规则")
    private String groupBuyRule;

    /**
     * 请求携带的促销商品列表（不落库）。
     *
     * <p>替代原先"传入 GroupBuyVO 靠 instanceof 读取列表"的写法：
     * 控制器把请求 DTO 转成实体时把列表一起带上，服务端只读这个字段。
     */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private java.util.List<PromotionGoods> promotionGoodsList;`)
  fs.writeFileSync(e, t, 'utf8')
  console.log('  ✓ GroupBuy 加临时字段')
}

// 2) 扁平化 GroupBuyVO
const v = 'backend/framework/src/main/java/cn/lili/modules/promotion/entity/vos/GroupBuyVO.java'
fs.writeFileSync(v, `package cn.lili.modules.promotion.entity.vos;

import cn.lili.modules.promotion.entity.dos.PromotionGoods;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 拼团视图。
 *
 * <p>不继承 {@code GroupBuy} 实体：字段显式列出，避免实体字段变化自动外泄。
 *
 * @author paulG
 * @since 2020/10/28
 **/
@Data
@NoArgsConstructor
public class GroupBuyVO implements Serializable {

    private static final long serialVersionUID = 218582640653676201L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "活动名称")
    private String promotionName;

    @Schema(description = "活动开始时间")
    private Date startTime;

    @Schema(description = "活动结束时间")
    private Date endTime;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "活动状态")
    private String promotionStatus;

    @Schema(description = "活动范围")
    private String scopeType;

    @Schema(description = "活动范围ID")
    private String scopeId;

    @Schema(description = "成团人数")
    private Integer requiredNum;

    @Schema(description = "限购数量")
    private Integer limitNum;

    @Schema(description = "虚拟成团")
    private Boolean fictitious;

    @Schema(description = "拼团规则")
    private String groupBuyRule;

    @Schema(description = "促销商品列表")
    private List<PromotionGoods> promotionGoodsList;
}
`, 'utf8')
console.log('  ✓ GroupBuyVO 扁平化')
