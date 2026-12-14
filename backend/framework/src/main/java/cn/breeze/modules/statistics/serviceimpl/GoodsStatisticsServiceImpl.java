package cn.breeze.modules.statistics.serviceimpl;

import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.utils.DateUtil;
import cn.breeze.modules.goods.entity.enums.GoodsAuthEnum;
import cn.breeze.modules.goods.entity.enums.GoodsStatusEnum;
import cn.breeze.modules.goods.repository.GoodsRepository;
import cn.breeze.modules.goods.repository.GoodsSkuRepository;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.statistics.service.GoodsStatisticsService;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 商品统计业务层实现。
 *
 * <p>不再继承 {@code ServiceImpl}：本类原本就只通过 Repository 取数，
 * 继承唯一带来的是一套用不到的通用 CRUD。
 *
 * @author Bulbasaur
 * @since 2020/12/9 11:30
 */
@Service
@RequiredArgsConstructor
public class GoodsStatisticsServiceImpl implements GoodsStatisticsService {

    private final GoodsSkuService goodsSkuService;

    private final GoodsRepository goodsRepository;

    private final GoodsSkuRepository goodsSkuRepository;

    @Override
    public long goodsNum(GoodsStatusEnum goodsStatusEnum, GoodsAuthEnum goodsAuthEnum) {
        return goodsRepository.countForStatistics(
                goodsStatusEnum == null ? null : goodsStatusEnum.name(),
                goodsAuthEnum == null ? null : goodsAuthEnum.name(),
                currentStoreId());
    }

    @Override
    public long todayUpperNum() {
        return goodsRepository.countMarketEnabledSince(GoodsStatusEnum.UPPER.name(), DateUtil.beginOfDay(new Date()));
    }

    @Override
    public long alertQuantityNum() {
        return goodsSkuRepository.countAlertQuantity(GoodsStatusEnum.UPPER.name(), currentStoreId());
    }

    /**
     * 商家端只看本店，平台端不限。
     *
     * @return 门店 ID；非商家角色返回 null
     */
    private String currentStoreId() {
        AuthUser user = UserContext.getCurrentUser();
        if (user == null || !UserEnums.STORE.name().equals(user.getRole().name())) {
            return null;
        }
        return user.getStoreId();
    }
}
