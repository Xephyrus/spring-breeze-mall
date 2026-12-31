package cn.breeze.modules.statistics.serviceimpl;

import cn.breeze.common.utils.CurrencyUtil;
import cn.breeze.common.utils.StringUtils;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.statistics.entity.dto.StatisticsQueryParam;
import cn.breeze.modules.statistics.entity.vo.MemberAnalysisVO;
import cn.breeze.modules.statistics.entity.vo.MemberGenderDistributionVO;
import cn.breeze.modules.statistics.entity.vo.MemberNewTrendVO;
import cn.breeze.modules.statistics.entity.vo.MemberOverviewVO;
import cn.breeze.modules.statistics.entity.vo.MemberRegionDistributionVO;
import cn.breeze.modules.statistics.entity.vo.OverViewMetricVO;
import cn.breeze.modules.statistics.mapper.MemberOverviewStatisticsMapper;
import cn.breeze.modules.statistics.mapper.MemberStatisticsMapper;
import cn.breeze.modules.statistics.service.MemberOverviewStatisticsService;
import cn.breeze.modules.statistics.service.MemberStatisticsService;
import cn.breeze.modules.statistics.util.StatisticsDateUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 会员概况与客户分析统计业务层实现
 *
 * @author Bulbasaur
 * @since 2026/07/17
 */
@Service
@RequiredArgsConstructor
public class MemberOverviewStatisticsServiceImpl implements MemberOverviewStatisticsService {

    private final MemberOverviewStatisticsMapper memberOverviewStatisticsMapper;
    private final MemberStatisticsService memberStatisticsService;
    private final MemberStatisticsMapper memberStatisticsMapper;

    @Override
    public MemberOverviewVO overview(StatisticsQueryParam param) {
        Date[] dates = StatisticsDateUtil.getDateArray(param);
        Date[] previous = StatisticsDateUtil.getPreviousDateArray(dates);
        PeriodMetrics cur = calc(dates, param.getStoreId());
        PeriodMetrics last = calc(previous, param.getStoreId());

        MemberOverviewVO vo = new MemberOverviewVO();
        vo.setTotalMemberNum(OverViewMetricVO.of(cur.totalMemberNum, last.totalMemberNum));
        vo.setNewMemberNum(OverViewMetricVO.of(cur.newMemberNum, last.newMemberNum));
        vo.setPayMemberNum(OverViewMetricVO.of(cur.payMemberNum, last.payMemberNum));
        vo.setRechargeMemberNum(OverViewMetricVO.of(cur.rechargeMemberNum, last.rechargeMemberNum));
        vo.setPayAmount(OverViewMetricVO.of(cur.payAmount, last.payAmount));
        vo.setPayOrderNum(OverViewMetricVO.of(cur.payOrderNum, last.payOrderNum));
        vo.setCustomerPrice(OverViewMetricVO.of(cur.customerPrice, last.customerPrice));
        return vo;
    }

    private PeriodMetrics calc(Date[] dates, String storeId) {
        PeriodMetrics m = new PeriodMetrics();
        QueryWrapper<Object> totalQw = Wrappers.query();
        totalQw.eq("disabled", true);
        totalQw.le("create_time", dates[1]);
        m.totalMemberNum = nullToZero(memberOverviewStatisticsMapper.countMember(totalQw));

        QueryWrapper<Object> newQw = Wrappers.query();
        newQw.eq("disabled", true);
        newQw.between("create_time", dates[0], dates[1]);
        m.newMemberNum = nullToZero(memberOverviewStatisticsMapper.countMember(newQw));

        QueryWrapper<Object> orderQw = Wrappers.query();
        orderQw.eq("pay_status", PayStatusEnum.PAID.name());
        orderQw.between("payment_time", dates[0], dates[1]);
        orderQw.eq(StringUtils.isNotEmpty(storeId), "store_id", storeId);
        m.payMemberNum = nullToZero(memberOverviewStatisticsMapper.countPayMember(orderQw));
        m.payOrderNum = nullToZero(memberOverviewStatisticsMapper.countPayOrder(orderQw));
        m.payAmount = round2(nullToZero(memberOverviewStatisticsMapper.sumPayAmount(orderQw)));

        QueryWrapper<Object> rechargeQw = Wrappers.query();
        rechargeQw.eq("pay_status", PayStatusEnum.PAID.name());
        rechargeQw.between("pay_time", dates[0], dates[1]);
        m.rechargeMemberNum = nullToZero(memberOverviewStatisticsMapper.countRechargeMember(rechargeQw));

        if (m.payMemberNum > 0) {
            m.customerPrice = round2(CurrencyUtil.div(m.payAmount, m.payMemberNum));
        } else {
            m.customerPrice = 0D;
        }
        return m;
    }

    @Override
    public List<MemberNewTrendVO> newMemberTrend(StatisticsQueryParam param) {
        Date[] dates = StatisticsDateUtil.getDateArray(param);
        QueryWrapper<Object> memberQw = Wrappers.query();
        memberQw.between("create_time", dates[0], dates[1]);
        memberQw.eq("disabled", true);
        memberQw.groupBy("DATE_FORMAT(create_time,'%Y-%m-%d')");
        List<Map<String, Object>> memberGroup = memberStatisticsMapper.groupNewMemberByDay(memberQw);
        Map<String, Long> memberMap = new HashMap<>();
        if (memberGroup != null) {
            for (Map<String, Object> row : memberGroup) {
                if (row.get("day") != null) {
                    memberMap.put(
                            row.get("day").toString(),
                            row.get("num") == null
                                    ? 0L
                                    : Long.parseLong(row.get("num").toString()));
                }
            }
        }
        List<MemberNewTrendVO> result = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(dates[0]);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        while (!calendar.getTime().after(dates[1])) {
            String key = cn.breeze.common.utils.DateUtil.formatDate(calendar.getTime());
            MemberNewTrendVO vo = new MemberNewTrendVO();
            vo.setDate(calendar.getTime());
            vo.setNewlyAdded(memberMap.getOrDefault(key, 0L));
            result.add(vo);
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }
        return result;
    }

    @Override
    public MemberAnalysisVO analysis(StatisticsQueryParam param) {
        Date[] dates = StatisticsDateUtil.getDateArray(param);
        MemberAnalysisVO vo = new MemberAnalysisVO();
        vo.setActiveMemberNum(memberStatisticsService.activeQuantity(dates[0]));

        QueryWrapper<Object> orderQw = Wrappers.query();
        orderQw.eq("pay_status", PayStatusEnum.PAID.name());
        orderQw.between("payment_time", dates[0], dates[1]);
        orderQw.eq(StringUtils.isNotEmpty(param.getStoreId()), "store_id", param.getStoreId());
        // subquery uses same segment without group - rebuild simpler
        QueryWrapper<Object> payQw = Wrappers.query();
        payQw.eq("pay_status", PayStatusEnum.PAID.name());
        payQw.between("payment_time", dates[0], dates[1]);
        payQw.eq(StringUtils.isNotEmpty(param.getStoreId()), "store_id", param.getStoreId());
        Map<String, Object> stats = memberOverviewStatisticsMapper.repurchaseStats(payQw);
        long payMembers = stats == null || stats.get("pay_members") == null
                ? 0L
                : Long.parseLong(stats.get("pay_members").toString());
        long repurchase = stats == null || stats.get("repurchase_members") == null
                ? 0L
                : Long.parseLong(stats.get("repurchase_members").toString());
        if (payMembers > 0) {
            vo.setRepurchaseRate(round2(CurrencyUtil.mul(CurrencyUtil.div(repurchase, payMembers), 100)));
        }

        long newMembers = memberStatisticsService.newlyAdded(dates[0], dates[1]);
        if (payMembers > 0) {
            // 近似：周期内新增且有支付视为新客占比基数用支付会员
            double newRatio =
                    round2(CurrencyUtil.mul(CurrencyUtil.div(Math.min(newMembers, payMembers), payMembers), 100));
            vo.setNewCustomerRatio(newRatio);
            vo.setOldCustomerRatio(round2(CurrencyUtil.sub(100D, newRatio)));
        }
        return vo;
    }

    @Override
    public List<MemberGenderDistributionVO> genderDistribution() {
        QueryWrapper<Object> qw = Wrappers.query();
        qw.eq("disabled", true);
        qw.groupBy("sex");
        List<MemberGenderDistributionVO> list = memberOverviewStatisticsMapper.genderDistribution(qw);
        fillProportion(list);
        return list;
    }

    @Override
    public List<MemberRegionDistributionVO> regionDistribution() {
        QueryWrapper<Object> qw = Wrappers.query();
        qw.eq("disabled", true);
        qw.groupBy("IFNULL(region,'未知')");
        List<MemberRegionDistributionVO> list = memberOverviewStatisticsMapper.regionDistribution(qw);
        long total = 0L;
        if (list != null) {
            for (MemberRegionDistributionVO item : list) {
                total += item.getNum() == null ? 0L : item.getNum();
            }
            for (MemberRegionDistributionVO item : list) {
                if (total > 0) {
                    item.setProportion(round2(CurrencyUtil.mul(CurrencyUtil.div(item.getNum(), total), 100)));
                }
            }
        }
        return list;
    }

    private void fillProportion(List<MemberGenderDistributionVO> list) {
        long total = 0L;
        if (list == null) {
            return;
        }
        for (MemberGenderDistributionVO item : list) {
            total += item.getNum() == null ? 0L : item.getNum();
        }
        for (MemberGenderDistributionVO item : list) {
            if (total > 0) {
                item.setProportion(round2(CurrencyUtil.mul(CurrencyUtil.div(item.getNum(), total), 100)));
            }
        }
    }

    private Double round2(Double v) {
        if (v == null) {
            return 0D;
        }
        return Math.round(v * 100D) / 100D;
    }

    private Long nullToZero(Long v) {
        return v == null ? 0L : v;
    }

    private Double nullToZero(Double v) {
        return v == null ? 0D : v;
    }

    private static class PeriodMetrics {
        Long totalMemberNum;
        Long newMemberNum;
        Long payMemberNum;
        Long rechargeMemberNum;
        Double payAmount;
        Long payOrderNum;
        Double customerPrice;
    }
}
