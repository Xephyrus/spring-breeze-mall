package cn.breeze.modules.promotion.entity.dto.search;

import cn.breeze.common.utils.Strings;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 砍价活动搜索参数
 *
 * @author Bulbasaur
 * @date: 2021/7/13 2:41 下午
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BargainActivitySearchParams extends BasePromotionsSearchParams {

    @Schema(description = "砍价活动ID")
    private String id;

    @Schema(description = "砍价商品SkuID")
    private String bargainActivityGoodsId;

    @Schema(description = "客户ID", hidden = true)
    private String memberId;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "邀请活动ID，有值说明是被邀请人")
    private String bargainActivityId;

    @Schema(description = "规格商品ID", hidden = true)
    private String goodsSkuId;

    public <T> QueryWrapper<T> wrapper() {
        QueryWrapper<T> queryWrapper = new QueryWrapper<>();

        queryWrapper.eq(Strings.isNotEmpty(bargainActivityId), "id", bargainActivityId);
        queryWrapper.eq(
                Strings.isNotEmpty(bargainActivityGoodsId), "bargain_activity_goods_id", bargainActivityGoodsId);
        queryWrapper.eq(Strings.isNotEmpty(goodsSkuId), "sku_id", goodsSkuId);
        queryWrapper.eq(Strings.isNotEmpty(memberId), "member_id", memberId);
        queryWrapper.eq(Strings.isNotEmpty(status), "status", status);
        return queryWrapper;
    }
}
