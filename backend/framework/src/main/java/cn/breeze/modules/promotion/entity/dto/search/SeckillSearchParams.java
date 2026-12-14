package cn.breeze.modules.promotion.entity.dto.search;

import cn.breeze.common.utils.Strings;
import cn.breeze.modules.promotion.entity.enums.PromotionsApplyStatusEnum;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Arrays;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 秒杀活动查询通用类
 *
 * @author paulG
 * @since 2020/8/21
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class SeckillSearchParams extends BasePromotionsSearchParams implements Serializable {

    private static final long serialVersionUID = -4052716630253333681L;

    @Schema(description = "秒杀活动编号")
    private String seckillId;

    @Schema(description = "活动名称")
    private String promotionName;

    @Schema(description = "时刻")
    private Integer timeLine;

    @Schema(description = "商家id")
    private String[] storeIds;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "商家编号")
    private String skuId;

    /**
     * @see PromotionsApplyStatusEnum
     */
    @Schema(description = "APPLY(\"申请\"), PASS(\"通过\"), REFUSE(\"拒绝\")")
    private String promotionApplyStatus;

    @Override
    public <T> QueryWrapper<T> queryWrapper() {
        QueryWrapper<T> queryWrapper = super.queryWrapper();
        if (Strings.isNotEmpty(goodsName)) {
            queryWrapper.like("goods_name", goodsName);
        }
        if (Strings.isNotEmpty(promotionName)) {
            queryWrapper.like("promotion_name", promotionName);
        }
        if (Strings.isNotEmpty(seckillId)) {
            queryWrapper.eq("seckill_id", seckillId);
        }
        if (storeIds != null) {
            queryWrapper.in("store_id", Arrays.asList(storeIds));
        }
        if (timeLine != null) {
            queryWrapper.eq("time_line", timeLine);
        }
        if (Strings.isNotEmpty(promotionApplyStatus)) {
            queryWrapper.eq(
                    "promotion_apply_status",
                    PromotionsApplyStatusEnum.valueOf(promotionApplyStatus).name());
        }
        if (Strings.isNotEmpty(skuId)) {
            queryWrapper.eq("sku_id", skuId);
        }
        return queryWrapper;
    }
}
