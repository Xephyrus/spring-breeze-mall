package cn.breeze.modules.statistics.serviceimpl;

import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.utils.DateUtil;
import cn.breeze.modules.statistics.repository.StatisticsCountRepository;
import cn.breeze.modules.statistics.service.MemberEvaluationStatisticsService;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 客户商品评价统计。
 *
 * <p>不再继承 {@code ServiceImpl}：计数由 {@link StatisticsCountRepository} 收口。
 *
 * @author Bulbasaur
 * @since 2020-02-25 14:10:16
 */
@Service
@RequiredArgsConstructor
public class MemberEvaluationStatisticsServiceImpl implements MemberEvaluationStatisticsService {

    private final StatisticsCountRepository statisticsCountRepository;

    @Override
    public long todayMemberEvaluation() {
        return statisticsCountRepository.countEvaluationsSince(DateUtil.beginOfDay(new Date()));
    }

    @Override
    public long getWaitReplyNum() {
        AuthUser user = UserContext.getCurrentUser();
        String storeId =
                user != null && UserEnums.STORE.name().equals(user.getRole().name()) ? user.getStoreId() : null;
        return statisticsCountRepository.countUnrepliedEvaluations(storeId);
    }
}
