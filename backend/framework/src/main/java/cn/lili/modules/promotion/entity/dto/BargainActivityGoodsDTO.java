package cn.lili.modules.promotion.entity.dto;


import cn.lili.modules.goods.entity.dos.GoodsSku;
import cn.lili.modules.promotion.entity.dos.BargainActivityGoods;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 砍价活动商品DTO
 *
 * @author qiuqiu
 * @since 2020/8/21
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class BargainActivityGoodsDTO extends BargainActivityGoods {


    private static final long serialVersionUID = 1969340823809319805L;

    @Schema(description = "商品规格详细信息")
    private GoodsSku goodsSku;

}
