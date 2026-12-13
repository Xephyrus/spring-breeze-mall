package cn.lili.modules.promotion.serviceimpl;

import cn.lili.modules.promotion.entity.dos.CouponActivityItem;
import cn.lili.modules.promotion.entity.vos.CouponActivityItemVO;
import cn.lili.modules.promotion.repository.CouponActivityRepository;
import cn.lili.modules.promotion.service.CouponActivityItemService;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 优惠券活动关联优惠券业务层实现
 *
 * @author Bulbasaur
 * @since 2021/5/21 6:42 下午
 */
@Service
@lombok.RequiredArgsConstructor
public class CouponActivityItemServiceImpl implements CouponActivityItemService {

    private final CouponActivityRepository couponActivityRepository;

    private final cn.lili.modules.promotion.repository.CouponActivityItemRepository couponActivityItemRepository;

    @Override
    public boolean saveBatch(java.util.List<CouponActivityItem> items) {
        return couponActivityItemRepository.saveBatch(items);
    }

    @Override
    public List<CouponActivityItem> getCouponActivityList(String activityId) {
        return couponActivityRepository.listItemsByActivityId(activityId);
    }

    @Override
    public List<CouponActivityItemVO> getCouponActivityItemListVO(String activityId) {
        return couponActivityRepository.listItemVOsByActivityId(activityId);
    }

    /**
     * 根据优惠券id删除优惠活动关联信息项
     *
     * @param couponIds 优惠券id集合
     */
    @Override
    public void removeByCouponId(List<String> couponIds) {
        couponActivityRepository.deleteItemsByCouponIds(couponIds);
    }
}
