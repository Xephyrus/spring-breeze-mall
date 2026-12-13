package cn.lili.modules.statistics.serviceimpl;

import cn.lili.common.security.AuthUser;
import cn.lili.common.security.context.UserContext;
import cn.lili.common.security.enums.UserEnums;
import cn.lili.common.utils.DateUtil;
import cn.lili.modules.goods.entity.enums.GoodsAuthEnum;
import cn.lili.modules.goods.entity.enums.GoodsStatusEnum;
import cn.lili.modules.goods.repository.GoodsRepository;
import cn.lili.modules.goods.repository.GoodsSkuRepository;
import cn.lili.modules.goods.service.GoodsSkuService;
import cn.lili.modules.statistics.service.GoodsStatisticsService;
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
