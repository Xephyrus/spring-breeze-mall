package cn.breeze.modules.statistics.serviceimpl;

import cn.breeze.modules.member.entity.vo.MemberDistributionVO;
import cn.breeze.modules.statistics.entity.dos.MemberStatisticsData;
import cn.breeze.modules.statistics.entity.dto.StatisticsQueryParam;
import cn.breeze.modules.statistics.entity.enums.SearchTypeEnum;
import cn.breeze.modules.statistics.repository.MemberStatisticsRepository;
import cn.breeze.modules.statistics.service.MemberStatisticsService;
import cn.breeze.modules.statistics.util.StatisticsDateUtil;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 客户统计业务层实现。
 *
 * <p>不再继承 {@code ServiceImpl}：计数 SQL 与快照查询都由 {@link MemberStatisticsRepository} 收口。
 *
 * @author Bulbasaur
 * @since 2020/12/9 18:33
 */
@Service
@RequiredArgsConstructor
public class MemberStatisticsServiceImpl implements MemberStatisticsService {

    private final MemberStatisticsRepository memberStatisticsRepository;

    @Override
    public boolean save(MemberStatisticsData data) {
        return memberStatisticsRepository.insert(data);
    }

    @Override
    public long getMemberCount() {
        return memberStatisticsRepository.countDisabledMembers();
    }

    @Override
    public long todayMemberNum() {
        return memberStatisticsRepository.countMembersSince(cn.breeze.common.utils.DateUtil.beginOfDay(new Date()));
    }

    @Override
    public long memberCount(Date endTime) {
        return memberStatisticsRepository.countMembersUntil(endTime);
    }

    @Override
    public long activeQuantity(Date startTime) {
        return memberStatisticsRepository.countActiveMembersSince(startTime);
    }

    @Override
    public long newlyAdded(Date endTime, Date startTime) {
        return memberStatisticsRepository.countMembersBetween(startTime, endTime);
    }

    @Override
    public List<MemberStatisticsData> statistics(StatisticsQueryParam statisticsQueryParam) {
        Date[] dates = StatisticsDateUtil.getDateArray(statisticsQueryParam);
        Date startTime = dates[0];
        Date endTime = dates[1];

        // 统计今天时没有历史快照，按当前值现算一行返回给前端
        if (SearchTypeEnum.TODAY.name().equals(statisticsQueryParam.getSearchType())) {
            MemberStatisticsData data = new MemberStatisticsData();
            data.setMemberCount(memberCount(endTime));
            data.setCreateDate(startTime);
            data.setActiveQuantity(activeQuantity(startTime));
            data.setNewlyAdded(newlyAdded(startTime, endTime));
            List<MemberStatisticsData> result = new ArrayList<>();
            result.add(data);
            return result;
        }
        return memberStatisticsRepository.listStatisticsBetween(startTime, endTime);
    }

    @Override
    public List<MemberDistributionVO> distribution() {
        return memberStatisticsRepository.distribution();
    }
}
