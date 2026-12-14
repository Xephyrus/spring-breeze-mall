package cn.breeze.modules.promotion.entity.vos.bargain;

import cn.breeze.modules.goods.entity.vo.GoodsSkuBriefVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 砍价商品视图对象
 *
 * @author paulG
 * @date 2021/1/13
 **/
@Data
public class BargainActivityGoodsVO {

    @Schema(description = "商品规格详细信息")
    private GoodsSkuBriefVO goodsSku;

    @Schema(description = "最低购买金额")
    private Double purchasePrice;

    public Double getPurchasePrice() {
        if (purchasePrice < 0) {
            return 0D;
        }
        return purchasePrice;
    }

    @Schema(description = "活动库存")
    private Integer stock;
}
