package cn.lili.modules.promotion.entity.vos;

import cn.lili.modules.promotion.convert.PromotionConvertMapper;
import cn.lili.modules.promotion.entity.dos.GroupBuy;
import cn.lili.modules.promotion.entity.dos.PromotionGoods;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 拼团视图对象
 *
 * @author paulG
 * @since 2020/10/28
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class GroupBuyVO extends GroupBuy {

    private static final long serialVersionUID = 218582640653676201L;

    private List<PromotionGoods> promotionGoodsList;

    public GroupBuyVO(GroupBuy groupBuy) {
        PromotionConvertMapper.INSTANCE.copyGroupBuy(groupBuy, this);
    }
}
