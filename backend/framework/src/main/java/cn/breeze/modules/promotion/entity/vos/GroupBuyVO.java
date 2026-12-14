package cn.breeze.modules.promotion.entity.vos;

import cn.breeze.modules.promotion.entity.dos.PromotionGoods;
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
