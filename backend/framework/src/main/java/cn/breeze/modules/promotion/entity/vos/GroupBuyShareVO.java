package cn.breeze.modules.promotion.entity.vos;

import cn.breeze.modules.promotion.entity.dos.PromotionGoods;
import java.util.List;
import lombok.Data;

/**
 * 拼图客户分享对象
 *
 * @author paulG
 * @since 2021/3/24
 **/
@Data
public class GroupBuyShareVO {

    private PromotionGoods promotionGoods;

    private List<GroupBuyMemberVO> groupBuyMemberVOS;
}
