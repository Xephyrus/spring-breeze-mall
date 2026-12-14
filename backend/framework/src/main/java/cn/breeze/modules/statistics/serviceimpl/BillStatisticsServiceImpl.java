package cn.breeze.modules.statistics.serviceimpl;

import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.modules.statistics.repository.StatisticsCountRepository;
import cn.breeze.modules.statistics.service.BillStatisticsService;
import cn.breeze.modules.store.entity.enums.BillStatusEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 结算单统计。
 *
 * <p>不再继承 {@code ServiceImpl}：计数由 {@link StatisticsCountRepository} 收口，
 * 门店范围在业务层从登录上下文取好后传入。
 *
 * @author Chopper
 * @since 2020/11/17 4:28 下午
 */
@Service
@RequiredArgsConstructor
public class BillStatisticsServiceImpl implements BillStatisticsService {

    private final StatisticsCountRepository statisticsCountRepository;

    @Override
    public long billNum(BillStatusEnum billStatusEnum) {
        return statisticsCountRepository.countBills(billStatusEnum, currentStoreId());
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
