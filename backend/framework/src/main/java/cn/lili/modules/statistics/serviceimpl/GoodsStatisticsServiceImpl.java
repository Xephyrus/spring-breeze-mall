package cn.lili.modules.statistics.serviceimpl;

import cn.lili.common.security.AuthUser;
import cn.lili.common.security.context.UserContext;
import cn.lili.common.security.enums.UserEnums;
import cn.lili.common.utils.DateUtil;
import cn.lili.common.utils.Strings;
import cn.lili.modules.goods.entity.dos.Goods;
import cn.lili.modules.goods.entity.enums.GoodsAuthEnum;
import cn.lili.modules.goods.entity.enums.GoodsStatusEnum;
import cn.lili.modules.goods.repository.GoodsRepository;
import cn.lili.modules.goods.repository.GoodsSkuRepository;
import cn.lili.modules.goods.service.GoodsSkuService;
import cn.lili.modules.statistics.mapper.GoodsStatisticsMapper;
import cn.lili.modules.statistics.service.GoodsStatisticsService;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import java.util.Date;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 商品统计业务层实现
 *
 * @author Bulbasaur
 * @since 2020/12/9 11:30
 */
@Service
@RequiredArgsConstructor
public class GoodsStatisticsServiceImpl extends ServiceImpl<GoodsStatisticsMapper, Goods>
        implements GoodsStatisticsService {

    private final GoodsSkuService goodsSkuService;

    private final GoodsRepository goodsRepository;

    private final GoodsSkuRepository goodsSkuRepository;

    @Override
    public long goodsNum(GoodsStatusEnum goodsStatusEnum, GoodsAuthEnum goodsAuthEnum) {
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        String storeScope =
                Strings.equals(currentUser.getRole().name(), UserEnums.STORE.name()) ? currentUser.getStoreId() : null;
        return goodsRepository.countForStatistics(
                goodsStatusEnum == null ? null : goodsStatusEnum.name(),
                goodsAuthEnum == null ? null : goodsAuthEnum.name(),
                storeScope);
    }

    @Override
    public long todayUpperNum() {
        return goodsRepository.countMarketEnabledSince(GoodsStatusEnum.UPPER.name(), DateUtil.beginOfDay(new Date()));
    }

    @Override
    public long alertQuantityNum() {
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        String storeScope =
                Strings.equals(currentUser.getRole().name(), UserEnums.STORE.name()) ? currentUser.getStoreId() : null;
        return goodsSkuRepository.countAlertQuantity(GoodsStatusEnum.UPPER.name(), storeScope);
    }
}
