package cn.breeze.modules.statistics.serviceimpl;

import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.Numbers;
import cn.breeze.modules.appointment.entity.dos.AppointmentWorkOrder;
import cn.breeze.modules.appointment.entity.enums.AppointmentWorkOrderStatusEnum;
import cn.breeze.modules.appointment.mapper.AppointmentWorkOrderMapper;
import cn.breeze.modules.goods.entity.enums.GoodsAuthEnum;
import cn.breeze.modules.goods.entity.enums.GoodsStatusEnum;
import cn.breeze.modules.order.order.entity.enums.FlowTypeEnum;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.trade.entity.enums.AfterSaleTypeEnum;
import cn.breeze.modules.statistics.entity.dto.GoodsStatisticsQueryParam;
import cn.breeze.modules.statistics.entity.dto.StatisticsQueryParam;
import cn.breeze.modules.statistics.entity.enums.SearchTypeEnum;
import cn.breeze.modules.statistics.entity.vo.*;
import cn.breeze.modules.statistics.mapper.MemberStatisticsMapper;
import cn.breeze.modules.statistics.service.*;
import cn.breeze.modules.statistics.util.StatisticsDateUtil;
import cn.breeze.modules.store.entity.enums.BillStatusEnum;
import cn.breeze.modules.wallet.entity.dos.MemberWithdrawApply;
import cn.breeze.modules.wallet.entity.enums.WithdrawStatusEnum;
import cn.breeze.modules.wallet.mapper.MemberWithdrawApplyMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 首页统计数据业务层实现
 *
 * @author Bulbasaur
 * @since 2020/12/15 17:57
 */
@Service
@RequiredArgsConstructor
public class IndexStatisticsServiceImpl implements IndexStatisticsService {

    /**
     * 订单统计
     */
    private final OrderStatisticsService orderStatisticsService;
    /**
     * 客户统计
     */
    private final MemberStatisticsService memberStatisticsService;
    /**
     * 客户统计 Mapper
     */
    private final MemberStatisticsMapper memberStatisticsMapper;
    /**
     * 商品统计
     */
    private final GoodsStatisticsService goodsStatisticsService;
    /**
     * 商品统计
     */
    private final StoreFlowStatisticsService storeFlowStatisticsService;
    /**
     * 店铺
     */
    private final StoreStatisticsService storeStatisticsService;
    /**
     * 店铺
     */
    private final MemberEvaluationStatisticsService memberEvaluationStatisticsService;
    /**
     * 售后
     */
    private final AfterSaleStatisticsService afterSaleStatisticsService;
    /**
     * 投诉
     */
    private final OrderComplaintStatisticsService orderComplaintStatisticsService;
    /**
     * 分销员提现
     */
    private final DistributionCashStatisticsService distributionCashStatisticsService;
    /**
     * 平台PV统计
     */
    private final PlatformViewService platformViewService;
    /**
     * 结算单
     */
    private final BillStatisticsService billStatisticsService;
    /**
     * 秒杀活动
     */
    private final SeckillStatisticsService seckillStatisticsService;
    /**
     * 预约工单
     */
    private final AppointmentWorkOrderMapper appointmentWorkOrderMapper;
    /**
     * 会员提现申请
     */
    private final MemberWithdrawApplyMapper memberWithdrawApplyMapper;

    @Override
    public IndexNoticeVO indexNotice() {

        IndexNoticeVO indexNoticeVO = new IndexNoticeVO();
        // 商品审核
        indexNoticeVO.setGoods(goodsStatisticsService.goodsNum(null, GoodsAuthEnum.TOBEAUDITED));
        // 店铺入驻审核
        indexNoticeVO.setStore(storeStatisticsService.auditNum());
        // 售后申请
        indexNoticeVO.setRefund(afterSaleStatisticsService.applyNum(null));
        // 投诉审核
        indexNoticeVO.setComplain(orderComplaintStatisticsService.waitComplainNum());
        // 分销员提现审核
        indexNoticeVO.setDistributionCash(distributionCashStatisticsService.newDistributionCash());
        // 待处理商家结算
        indexNoticeVO.setWaitPayBill(billStatisticsService.billNum(BillStatusEnum.CHECK));
        // 未完成预约工单
        indexNoticeVO.setAppointmentWorkOrder(
                appointmentWorkOrderMapper.selectCount(Wrappers.<AppointmentWorkOrder>lambdaQuery()
                        .eq(AppointmentWorkOrder::getDeleteFlag, false)
                        .in(AppointmentWorkOrder::getServiceStatus, AppointmentWorkOrderStatusEnum.unfinishedNames())));
        // 待审核会员提现申请
        indexNoticeVO.setBalanceCash(memberWithdrawApplyMapper.selectCount(Wrappers.<MemberWithdrawApply>lambdaQuery()
                .eq(MemberWithdrawApply::getApplyStatus, WithdrawStatusEnum.APPLY.name())));
        return indexNoticeVO;
    }

    @Override
    public IndexStatisticsVO indexStatistics() {

        // 首页统计内容
        IndexStatisticsVO indexStatisticsVO = new IndexStatisticsVO();

        // 获取总订单数量
        indexStatisticsVO.setOrderNum(orderStatisticsService.orderNum(null));
        // 获取总客户数量
        indexStatisticsVO.setMemberNum(memberStatisticsService.getMemberCount());
        // 获取总上架商品数量
        indexStatisticsVO.setGoodsNum(goodsStatisticsService.goodsNum(GoodsStatusEnum.UPPER, GoodsAuthEnum.PASS));
        // 获取总店铺数量
        indexStatisticsVO.setStoreNum(storeStatisticsService.storeNum());

        // 下单统计
        Map<String, Object> map = storeFlowStatisticsService.getOrderStatisticsPrice();
        // 今日下单数
        indexStatisticsVO.setTodayOrderNum(
                map.get("num") == null ? 0L : Long.parseLong(map.get("num").toString()));
        // 今日下单金额
        indexStatisticsVO.setTodayOrderPrice(
                map.get("price") == null
                        ? 0D
                        : Double.parseDouble(map.get("price").toString()));

        // 今日新增客户数量
        indexStatisticsVO.setTodayMemberNum(memberStatisticsService.todayMemberNum());
        // 今日新增商品数量
        indexStatisticsVO.setTodayGoodsNum(goodsStatisticsService.todayUpperNum());
        // 今日新增店铺数量
        indexStatisticsVO.setTodayStoreNum(storeStatisticsService.todayStoreNum());
        // 今日新增评论数量
        indexStatisticsVO.setTodayMemberEvaluation(memberEvaluationStatisticsService.todayMemberEvaluation());
        // 当前在线人数
        indexStatisticsVO.setCurrentNumberPeopleOnline(platformViewService.online());

        // 流量统计
        StatisticsQueryParam queryParam = new StatisticsQueryParam();

        // 今日uv
        queryParam.setSearchType(SearchTypeEnum.TODAY.name());
        indexStatisticsVO.setTodayUV(platformViewService.countUv(queryParam));

        //       昨日访问数UV
        queryParam.setSearchType(SearchTypeEnum.YESTERDAY.name());
        indexStatisticsVO.setYesterdayUV(platformViewService.countUv(queryParam));

        //       前七日访问数UV
        queryParam.setSearchType(SearchTypeEnum.LAST_SEVEN.name());
        indexStatisticsVO.setLastSevenUV(platformViewService.countUv(queryParam));

        //       三十日访问数UV
        queryParam.setSearchType(SearchTypeEnum.LAST_THIRTY.name());
        indexStatisticsVO.setLastThirtyUV(platformViewService.countUv(queryParam));

        return indexStatisticsVO;
    }

    @Override
    public StoreIndexStatisticsVO storeIndexStatistics() {

        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        StoreIndexStatisticsVO storeIndexStatisticsVO = new StoreIndexStatisticsVO();

        // 商品总数量
        storeIndexStatisticsVO.setGoodsNum(goodsStatisticsService.goodsNum(GoodsStatusEnum.UPPER, null));
        // 订单总数量、订单总金额
        Map<String, Object> map = storeFlowStatisticsService.getOrderStatisticsPrice();
        storeIndexStatisticsVO.setOrderNum(Numbers.toInt(map.get("num").toString()));
        storeIndexStatisticsVO.setOrderPrice(
                map.get("price") != null ? Double.parseDouble(map.get("price").toString()) : 0.0);
        storeIndexStatisticsVO.setAlertQuantityNum(goodsStatisticsService.alertQuantityNum());
        // 访问量
        StatisticsQueryParam queryParam = new StatisticsQueryParam();
        queryParam.setSearchType(SearchTypeEnum.TODAY.name());
        queryParam.setStoreId(storeId);
        PlatformViewVO platformViewVO = platformViewService.list(queryParam).get(0);
        storeIndexStatisticsVO.setStoreUV(platformViewVO.getUvNum().intValue());

        // 待付款订单数量
        storeIndexStatisticsVO.setUnPaidOrder(orderStatisticsService.orderNum(OrderStatusEnum.UNPAID.name()));
        // 待发货订单数量
        storeIndexStatisticsVO.setUnDeliveredOrder(orderStatisticsService.orderNum(OrderStatusEnum.UNDELIVERED.name()));
        // 待收货订单数量
        storeIndexStatisticsVO.setDeliveredOrder(orderStatisticsService.orderNum(OrderStatusEnum.DELIVERED.name()));
        // 待核验订单数量
        storeIndexStatisticsVO.setWaitCheckOrder(orderStatisticsService.orderNum(OrderStatusEnum.TAKE.name()));
        // 待自提数量
        storeIndexStatisticsVO.setSelfPickNum(orderStatisticsService.orderNum(OrderStatusEnum.STAY_PICKED_UP.name()));
        // 待处理退货数量
        storeIndexStatisticsVO.setReturnGoods(
                afterSaleStatisticsService.applyNum(AfterSaleTypeEnum.RETURN_GOODS.name()));
        // 待处理退款数量
        storeIndexStatisticsVO.setReturnMoney(
                afterSaleStatisticsService.applyNum(AfterSaleTypeEnum.RETURN_MONEY.name()));
        // 待回复评价数量
        storeIndexStatisticsVO.setMemberEvaluation(memberEvaluationStatisticsService.getWaitReplyNum());
        // 待处理投诉数量
        storeIndexStatisticsVO.setComplaint(orderComplaintStatisticsService.waitComplainNum());

        // 待上架商品数量
        storeIndexStatisticsVO.setWaitUpper(goodsStatisticsService.goodsNum(GoodsStatusEnum.DOWN, null));
        // 待审核商品数量
        storeIndexStatisticsVO.setWaitAuth(goodsStatisticsService.goodsNum(null, GoodsAuthEnum.TOBEAUDITED));

        // 可参与秒杀活动数量
        storeIndexStatisticsVO.setSeckillNum(seckillStatisticsService.getApplyNum());
        // 待处理商家结算
        storeIndexStatisticsVO.setWaitPayBill(billStatisticsService.billNum(BillStatusEnum.OUT));

        return storeIndexStatisticsVO;
    }

    @Override
    public List<GoodsStatisticsDataVO> goodsStatistics(GoodsStatisticsQueryParam statisticsQueryParam) {
        // 查询商品
        return storeFlowStatisticsService.getGoodsStatisticsData(statisticsQueryParam, 10);
    }

    @Override
    public List<StoreStatisticsDataVO> storeStatistics(StatisticsQueryParam statisticsQueryParam) {

        QueryWrapper<GoodsStatisticsDataVO> queryWrapper = Wrappers.query();

        Date[] dates = StatisticsDateUtil.getDateArray(statisticsQueryParam);
        Date startTime = dates[0], endTime = dates[1];
        queryWrapper.between("create_time", startTime, endTime);

        queryWrapper.orderByDesc("price");

        queryWrapper.groupBy("store_id,store_name ");

        queryWrapper.eq("flow_type", FlowTypeEnum.PAY.name());

        // 查询前十条记录
        Page<GoodsStatisticsDataVO> page = new Page<>(1, 10);

        return storeFlowStatisticsService.getStoreStatisticsData(page, queryWrapper);
    }

    @Override
    public List<DataTrendVO> dataTrend(StatisticsQueryParam statisticsQueryParam) {
        List<TradeTrendVO> tradeTrends = orderStatisticsService.tradeTrend(statisticsQueryParam);
        Date[] dates = StatisticsDateUtil.getDateArray(statisticsQueryParam);
        QueryWrapper<Object> memberQw = Wrappers.query();
        memberQw.between("create_time", dates[0], dates[1]);
        memberQw.eq("disabled", true);
        memberQw.groupBy("DATE_FORMAT(create_time,'%Y-%m-%d')");
        List<Map<String, Object>> memberGroup = memberStatisticsMapper.groupNewMemberByDay(memberQw);
        Map<String, Long> memberMap = new java.util.HashMap<>();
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
        List<DataTrendVO> result = new java.util.ArrayList<>();
        if (tradeTrends != null) {
            for (TradeTrendVO trade : tradeTrends) {
                DataTrendVO vo = new DataTrendVO();
                vo.setDate(trade.getDate());
                vo.setTurnover(trade.getPaymentAmount());
                vo.setOrderNum(trade.getPaymentOrderNum());
                String key = cn.breeze.common.utils.DateUtil.formatDate(trade.getDate());
                vo.setMemberNum(memberMap.getOrDefault(key, 0L));
                result.add(vo);
            }
        }
        return result;
    }

    /**
     * 获取当月查询参数
     *
     * @return 当月查询参数
     */
    private StatisticsQueryParam getStatisticsQueryParam() {

        StatisticsQueryParam statisticsQueryParam = new StatisticsQueryParam();

        return statisticsQueryParam;
    }
}
