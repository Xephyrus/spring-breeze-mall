package cn.breeze.modules.live.entity.vos;

import cn.breeze.modules.promotion.entity.vos.MemberCouponVO;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chc
 * @since 2022/6/2114:46
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "直播聚合")
public class LivePollingDataVO {

    private static final long serialVersionUID = 1L;

    @Schema(title = "直播详情")
    private LiveRoomVO liveDetail;

    @Schema(title = "直播商品列表")
    private List<LiveGoodsVO> goodsList;

    @Schema(title = "直播优惠券配置")
    private List<LiveCouponVO> liveCoupon;

    @Schema(title = "当前用户直播优惠券领取记录")
    private List<MemberCouponVO> liveCouponReceives;
}
