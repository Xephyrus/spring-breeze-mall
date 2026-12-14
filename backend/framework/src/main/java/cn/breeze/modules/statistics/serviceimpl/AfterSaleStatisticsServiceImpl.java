package cn.breeze.modules.statistics.serviceimpl;

import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.order.aftersale.entity.dos.AfterSale;
import cn.breeze.modules.statistics.entity.dto.StatisticsQueryParam;
import cn.breeze.modules.statistics.repository.StatisticsCountRepository;
import cn.breeze.modules.statistics.service.AfterSaleStatisticsService;
import cn.breeze.modules.statistics.util.StatisticsDateUtil;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 售后统计业务层实现。
 *
 * <p>不再继承 {@code ServiceImpl}：计数与分页由 {@link StatisticsCountRepository} 收口，
 * 门店范围在业务层取好再传入。
 *
 * @author Bulbasaur
 * @since 2020/12/9 11:30
 */
@Service
@RequiredArgsConstructor
public class AfterSaleStatisticsServiceImpl implements AfterSaleStatisticsService {

    private final StatisticsCountRepository statisticsCountRepository;

    @Override
    public long applyNum(String serviceType) {
        return statisticsCountRepository.countApplyingAfterSales(serviceType, currentStoreId());
    }

    @Override
    public IPage<AfterSale> getStatistics(StatisticsQueryParam statisticsQueryParam, PageVO pageVO) {
        Date[] dates = StatisticsDateUtil.getDateArray(statisticsQueryParam);
        return statisticsCountRepository.pageAfterSales(
                PageUtil.initPage(pageVO), dates[0], dates[1], statisticsQueryParam.getStoreId());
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
