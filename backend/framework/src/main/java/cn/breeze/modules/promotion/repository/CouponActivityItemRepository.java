package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.CouponActivityItem;
import cn.breeze.modules.promotion.mapper.CouponActivityItemMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 优惠券活动券种数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class CouponActivityItemRepository {

    private final CouponActivityItemMapper couponActivityItemMapper;

    /**
     * 批量保存券种。
     *
     * @param items 券种列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<CouponActivityItem> items) {
        if (items == null || items.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (CouponActivityItem item : items) {
            inserted += couponActivityItemMapper.insert(item);
        }
        return inserted == items.size();
    }
}
