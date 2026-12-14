package cn.breeze.modules.promotion.service;

import cn.breeze.modules.promotion.entity.dos.GroupBuy;
import cn.breeze.modules.promotion.entity.vos.GroupBuyMemberVO;
import cn.breeze.modules.promotion.entity.vos.GroupBuyShareVO;
import cn.breeze.modules.promotion.entity.vos.GroupBuyVO;
import java.util.List;

/**
 * 拼图活动业务层
 *
 * @author Chopper
 * @since 2020/11/18 9:45 上午
 */
public interface GroupBuyService extends AbstractPromotionsService<GroupBuy> {

    /**
     * 获取当前拼团的客户
     *
     * @param groupBuyId 拼图id
     * @return 当前拼团的客户列表
     */
    List<GroupBuyMemberVO> getGroupBuyMember(String groupBuyId);

    /**
     * 查询拼团活动详情
     *
     * @param id 拼团ID
     * @return 拼团活动详情
     */
    GroupBuyVO getGroupBuyVO(String id);

    /**
     * 获取拼团分享信息
     *
     * @param parentOrderSn 拼团团长订单sn
     * @param skuId         商品skuId
     * @return 拼团分享信息
     */
    GroupBuyShareVO getGroupBuyShareInfo(String parentOrderSn, String skuId);
}
