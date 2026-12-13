package cn.lili.modules.statistics.serviceimpl;

import cn.lili.common.security.AuthUser;
import cn.lili.common.security.context.UserContext;
import cn.lili.common.security.enums.UserEnums;
import cn.lili.modules.statistics.repository.StatisticsCountRepository;
import cn.lili.modules.statistics.service.OrderComplaintStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 交易投诉统计。
 *
 * <p>不再继承 {@code ServiceImpl}：计数由 {@link StatisticsCountRepository} 收口。
 *
 * @author paulG
 * @since 2020/12/5
 **/
@Service
@RequiredArgsConstructor
public class OrderComplaintStatisticsServiceImpl implements OrderComplaintStatisticsService {

    private final StatisticsCountRepository statisticsCountRepository;

    @Override
    public long waitComplainNum() {
        AuthUser user = UserContext.getCurrentUser();
        String storeId =
                user != null && UserEnums.STORE.name().equals(user.getRole().name()) ? user.getStoreId() : null;
        return statisticsCountRepository.countPendingComplaints(storeId);
    }
}
