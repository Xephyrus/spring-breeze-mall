package cn.breeze.modules.statistics.repository;

import cn.breeze.modules.member.entity.vo.MemberDistributionVO;
import cn.breeze.modules.statistics.entity.dos.MemberStatisticsData;
import cn.breeze.modules.statistics.mapper.MemberStatisticsMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 客户统计的数据访问。
 *
 * <p>`MemberStatisticsMapper.customSqlQuery` 是直接跑在 `breeze_member` 上的计数 SQL，
 * 条件由 QueryWrapper 的字段名表达；这些字段名只在本类出现，业务层不再拼 SQL 片段。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class MemberStatisticsRepository {

    private final MemberStatisticsMapper memberStatisticsMapper;

    /**
     * 统计已禁用的客户数量。
     *
     * @return 数量
     */
    public long countDisabledMembers() {
        QueryWrapper<Object> wrapper = new QueryWrapper<>();
        wrapper.eq("disabled", true);
        return memberStatisticsMapper.customSqlQuery(wrapper);
    }

    /**
     * 统计某时刻之后新增的客户数量。
     *
     * @param from 时间下限
     * @return 数量
     */
    public long countMembersSince(Date from) {
        QueryWrapper<Object> wrapper = Wrappers.query();
        wrapper.ge("create_time", from);
        return memberStatisticsMapper.customSqlQuery(wrapper);
    }

    /**
     * 统计某时刻（含）之前注册的客户总数。
     *
     * @param until 时间上限
     * @return 数量
     */
    public long countMembersUntil(Date until) {
        QueryWrapper<Object> wrapper = Wrappers.query();
        wrapper.le("create_time", until);
        return memberStatisticsMapper.customSqlQuery(wrapper);
    }

    /**
     * 统计某时刻之后有登录行为的客户数量。
     *
     * @param since 时间下限
     * @return 数量
     */
    public long countActiveMembersSince(Date since) {
        QueryWrapper<Object> wrapper = Wrappers.query();
        wrapper.ge("last_login_date", since);
        return memberStatisticsMapper.customSqlQuery(wrapper);
    }

    /**
     * 统计区间内新增的客户数量。
     *
     * @param start 起始时间
     * @param end   结束时间
     * @return 数量
     */
    public long countMembersBetween(Date start, Date end) {
        QueryWrapper<Object> wrapper = Wrappers.query();
        wrapper.between("create_time", start, end);
        return memberStatisticsMapper.customSqlQuery(wrapper);
    }

    /**
     * 查询区间内的客户统计快照。
     *
     * @param start 起始时间
     * @param end   结束时间
     * @return 统计快照列表
     */
    public List<MemberStatisticsData> listStatisticsBetween(Date start, Date end) {
        QueryWrapper<MemberStatisticsData> wrapper = Wrappers.query();
        wrapper.between("create_date", start, end);
        return memberStatisticsMapper.selectList(wrapper);
    }

    /**
     * 写入一条每日统计快照。
     *
     * @param data 快照
     * @return 是否成功
     */
    public boolean insert(MemberStatisticsData data) {
        return memberStatisticsMapper.insert(data) > 0;
    }

    /**
     * 客户终端分布。
     *
     * @return 分布列表
     */
    public List<MemberDistributionVO> distribution() {
        return memberStatisticsMapper.distribution();
    }
}
