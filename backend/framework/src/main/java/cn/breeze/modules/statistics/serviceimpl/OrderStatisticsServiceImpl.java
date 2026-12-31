package cn.breeze.modules.statistics.serviceimpl;

import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.utils.CurrencyUtil;
import cn.breeze.common.utils.StringUtils;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.order.cart.entity.enums.DeliveryMethodEnum;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.dto.PriceDetailDTO;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.entity.enums.RefundStatusEnum;
import cn.breeze.modules.order.order.entity.vo.OrderSimpleVO;
import cn.breeze.modules.order.order.repository.OrderItemRepository;
import cn.breeze.modules.order.order.repository.OrderRepository;
import cn.breeze.modules.order.order.service.OrderItemService;
import cn.breeze.modules.payment.entity.enums.PaymentMethodEnum;
import cn.breeze.modules.statistics.entity.dto.StatisticsQueryParam;
import cn.breeze.modules.statistics.entity.vo.OrderOverviewVO;
import cn.breeze.modules.statistics.entity.vo.OrderStatisticsDataVO;
import cn.breeze.modules.statistics.entity.vo.TradeTrendVO;
import cn.breeze.modules.statistics.service.OrderStatisticsService;
import cn.breeze.modules.statistics.service.PlatformViewService;
import cn.breeze.modules.statistics.service.StoreFlowStatisticsService;
import cn.breeze.modules.statistics.util.StatisticsDateUtil;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 订单统计业务层实现
 *
 * @author Bulbasaur
 * @since 2020/12/9 17:16
 */
@Service
@RequiredArgsConstructor
public class OrderStatisticsServiceImpl implements OrderStatisticsService {

    /**
     * 平台PV统计
     */
    private final PlatformViewService platformViewService;

    private final StoreFlowStatisticsService storeFlowStatisticsService;
    private final OrderItemService orderItemService;

    private final OrderRepository orderRepository;

    private final OrderItemRepository orderItemRepository;

    private final cn.breeze.modules.statistics.repository.OrderStatisticsRepository orderStatisticsRepository;

    @Override
    public OrderOverviewVO overview(StatisticsQueryParam statisticsQueryParam) {
        Date[] dates = StatisticsDateUtil.getDateArray(statisticsQueryParam);

        OrderOverviewVO orderOverviewVO = new OrderOverviewVO();

        /**
         * 组织统计初始化
         */
        storeFlowStatisticsService.overview(dates, orderOverviewVO, statisticsQueryParam);
        // 访客数
        Integer uv = platformViewService.countUv(statisticsQueryParam);
        if (uv != null) {
            orderOverviewVO.setUvNum(uv.longValue());
        }

        // 数据运算（转换率，比例相关）
        conversionRateOperation(orderOverviewVO);
        return orderOverviewVO;
    }

    /**
     * 运算转换率
     *
     * @param orderOverviewVO 订单统计视图
     */
    private void conversionRateOperation(OrderOverviewVO orderOverviewVO) {

        // 下单转换率 订单数/UV
        Double orderConversionRate = CurrencyUtil.div(orderOverviewVO.getOrderNum(), orderOverviewVO.getUvNum(), 4);
        if (orderConversionRate > 1) {
            orderConversionRate = 1d;
        }
        orderOverviewVO.setOrderConversionRate(CurrencyUtil.mul(orderConversionRate, 100) + "%");
        // 付款转换率 付款订单数/订单数
        Double paymentsConversionRate =
                CurrencyUtil.div(orderOverviewVO.getPaymentOrderNum(), orderOverviewVO.getOrderNum(), 4);
        if (paymentsConversionRate > 1) {
            paymentsConversionRate = 1d;
        }
        orderOverviewVO.setPaymentsConversionRate(CurrencyUtil.mul(paymentsConversionRate, 100) + "%");
        // 整体转换率 付款数/UV
        Double overallConversionRate =
                CurrencyUtil.div(orderOverviewVO.getPaymentOrderNum(), orderOverviewVO.getUvNum(), 4);
        if (overallConversionRate > 1) {
            overallConversionRate = 1d;
        }
        orderOverviewVO.setOverallConversionRate(CurrencyUtil.mul(overallConversionRate, 100) + "%");
    }

    @Override
    public long orderNum(String orderStatus) {
        String storeScope = Strings.equals(
                        Objects.requireNonNull(UserContext.getCurrentUser())
                                .getRole()
                                .name(),
                        UserEnums.STORE.name())
                ? UserContext.getCurrentUser().getStoreId()
                : null;
        return orderRepository.countForStatistics(orderStatus, storeScope);
    }

    @Override
    public long orderNum(String paymentMethod, Date[] dates) {
        return orderRepository.countByPaymentMethodBetween(paymentMethod, dates[0], dates[1]);
    }

    @Override
    public Double getDiscountPrice(Date[] dates) {
        // 参数校验
        if (dates == null || dates.length < 2) {
            return 0.0;
        }

        // 构建查询条件：按时间范围过滤，排除全部退款的订单项
        List<OrderItem> orderItems = orderItemRepository.listNotAllRefundedBetween(dates[0], dates[1]);

        if (orderItems.isEmpty()) {
            return 0.0;
        }

        Double totalDiscountPrice = 0.0;

        for (OrderItem orderItem : orderItems) {
            PriceDetailDTO priceDetailDTO = orderItem.getPriceDetailDTO();
            if (priceDetailDTO == null) {
                continue;
            }

            Double itemDiscountPrice = calculateItemDiscountPrice(priceDetailDTO);

            if (RefundStatusEnum.NO_REFUND.name().equals(orderItem.getIsRefund())) {
                // 未退款：计算全部优惠金额
                totalDiscountPrice = CurrencyUtil.add(totalDiscountPrice, itemDiscountPrice);
            } else {
                // 部分退款：按比例计算剩余优惠金额
                Double remainingDiscountPrice = calculateRemainingDiscountPrice(
                        itemDiscountPrice, orderItem.getNum(), orderItem.getReturnGoodsNumber());
                totalDiscountPrice = CurrencyUtil.add(totalDiscountPrice, remainingDiscountPrice);
            }
        }

        return totalDiscountPrice;
    }

    @Override
    public long getPayOrderNum(Date[] dates) {

        LambdaQueryWrapper<OrderItem> orderItemLambdaQueryWrapper = new LambdaQueryWrapper<>();

        orderItemLambdaQueryWrapper.between(OrderItem::getCreateTime, dates[0], dates[1]);
        orderItemLambdaQueryWrapper.ne(OrderItem::getIsRefund, RefundStatusEnum.ALL_REFUND.name());

        return orderStatisticsRepository.getPayOrderNum(orderItemLambdaQueryWrapper);
    }

    @Override
    public Double getPayOrderPrice(
            Date[] dates, PaymentMethodEnum paymentMethodEnum, DeliveryMethodEnum deliveryMethodEnum) {

        // 查看付款金额
        QueryWrapper<OrderItem> queryWrapper = Wrappers.query();

        queryWrapper.between("oi.create_time", dates[0], dates[1]);
        queryWrapper.ne("oi.is_refund", RefundStatusEnum.ALL_REFUND.name());

        if (Objects.nonNull(paymentMethodEnum)) {
            queryWrapper.eq("o.payment_method", paymentMethodEnum.name());
        }
        if (Objects.nonNull(deliveryMethodEnum)) {
            if (DeliveryMethodEnum.VIRTUAL.equals(deliveryMethodEnum)) {
                queryWrapper.eq("o.order_type", OrderTypeEnum.VIRTUAL.name());
            } else {
                queryWrapper.eq("o.delivery_method", deliveryMethodEnum.name());
            }
        }
        return orderStatisticsRepository.getPayOrderPrice(queryWrapper);
    }

    @Override
    public Double getGoodsPrice(Date[] dates) {
        LambdaQueryWrapper<OrderItem> orderItemLambdaQueryWrapper = new LambdaQueryWrapper<>();

        orderItemLambdaQueryWrapper.between(OrderItem::getCreateTime, dates[0], dates[1]);
        orderItemLambdaQueryWrapper.ne(OrderItem::getIsRefund, RefundStatusEnum.ALL_REFUND.name());

        return orderStatisticsRepository.getGoodsPrice(orderItemLambdaQueryWrapper);
    }

    @Override
    public Double getFreight(Date[] dates) {

        LambdaQueryWrapper<OrderItem> orderItemLambdaQueryWrapper = new LambdaQueryWrapper<>();

        orderItemLambdaQueryWrapper.between(OrderItem::getCreateTime, dates[0], dates[1]);
        orderItemLambdaQueryWrapper.ne(OrderItem::getIsRefund, RefundStatusEnum.ALL_REFUND.name());

        List<OrderItem> orderItems = orderItemService.listNotRefundedBetween(dates[0], dates[1]);
        Double freight = 0D;
        for (OrderItem orderItem : orderItems) {
            PriceDetailDTO priceDetailDTO = orderItem.getPriceDetailDTO();
            // 历史/脏数据可能没有 price_detail JSON，跳过以免概览统计 NPE
            if (priceDetailDTO == null || priceDetailDTO.getFreightPrice() == null) {
                continue;
            }
            freight = CurrencyUtil.add(freight, priceDetailDTO.getFreightPrice());
        }
        return freight;
    }

    @Override
    public Double getDistribution(Date[] dates) {
        LambdaQueryWrapper<OrderItem> orderItemLambdaQueryWrapper = new LambdaQueryWrapper<>();

        orderItemLambdaQueryWrapper.between(OrderItem::getCreateTime, dates[0], dates[1]);
        orderItemLambdaQueryWrapper.ne(OrderItem::getIsRefund, RefundStatusEnum.ALL_REFUND.name());

        List<OrderItem> orderItems = orderItemService.listNotRefundedBetween(dates[0], dates[1]);
        Double distributionCommission = 0D;
        for (OrderItem orderItem : orderItems) {
            PriceDetailDTO priceDetailDTO = orderItem.getPriceDetailDTO();
            if (priceDetailDTO == null || priceDetailDTO.getDistributionCommission() == null) {
                continue;
            }
            distributionCommission =
                    CurrencyUtil.add(distributionCommission, priceDetailDTO.getDistributionCommission());
        }
        return distributionCommission;
    }

    @Override
    public Long getRefundNum(Date[] dates) {
        LambdaQueryWrapper<OrderItem> orderItemLambdaQueryWrapper = new LambdaQueryWrapper<>();

        orderItemLambdaQueryWrapper.between(OrderItem::getCreateTime, dates[0], dates[1]);
        orderItemLambdaQueryWrapper.eq(OrderItem::getIsRefund, RefundStatusEnum.ALL_REFUND.name());

        return orderStatisticsRepository.getPayOrderNum(orderItemLambdaQueryWrapper);
    }

    @Override
    public Double getRefundPrice(Date[] dates) {

        QueryWrapper<OrderItem> queryWrapper = Wrappers.query();

        queryWrapper.between("oi.create_time", dates[0], dates[1]);
        queryWrapper.eq("oi.is_refund", RefundStatusEnum.ALL_REFUND.name());

        return orderStatisticsRepository.getRefundPrice(queryWrapper);
    }

    @Override
    public Double getRefundRate(Date[] dates) {

        QueryWrapper<OrderItem> queryWrapper = Wrappers.query();

        queryWrapper.between("create_time", dates[0], dates[1]);

        Long orderNum = orderStatisticsRepository.getPayOrderNum(queryWrapper);
        return CurrencyUtil.mul(CurrencyUtil.div(this.getRefundNum(dates), orderNum), 100);
    }

    /**
     * 计算订单项的优惠金额
     */
    private Double calculateItemDiscountPrice(PriceDetailDTO priceDetailDTO) {
        Double discountPrice = priceDetailDTO.getDiscountPrice() != null ? priceDetailDTO.getDiscountPrice() : 0.0;
        Double couponPrice = priceDetailDTO.getCouponPrice() != null ? priceDetailDTO.getCouponPrice() : 0.0;
        return CurrencyUtil.add(discountPrice, couponPrice);
    }

    /**
     * 计算部分退款后的剩余优惠金额
     */
    private Double calculateRemainingDiscountPrice(Double totalDiscountPrice, Integer totalNum, Integer returnNum) {
        if (totalNum == null || totalNum <= 0 || returnNum == null || returnNum < 0) {
            return totalDiscountPrice;
        }

        Integer remainingNum = totalNum - returnNum;
        if (remainingNum <= 0) {
            return 0.0;
        }

        // 按剩余数量比例计算优惠金额
        Double ratio = CurrencyUtil.div(remainingNum.doubleValue(), totalNum.doubleValue(), 4);
        return CurrencyUtil.mul(totalDiscountPrice, ratio);
    }

    @Override
    public List<OrderStatisticsDataVO> statisticsChart(StatisticsQueryParam statisticsQueryParam) {
        Date[] dates = StatisticsDateUtil.getDateArray(statisticsQueryParam);
        QueryWrapper<Object> queryWrapper = new QueryWrapper<>();
        // 已支付
        queryWrapper.eq("pay_status", PayStatusEnum.PAID.name());
        // 选择商家判定
        queryWrapper.eq(
                StringUtils.isNotEmpty(statisticsQueryParam.getStoreId()),
                "store_id",
                statisticsQueryParam.getStoreId());
        //      查询时间区间
        queryWrapper.between("create_time", dates[0], dates[1]);
        //       格式化时间
        queryWrapper.groupBy("DATE_FORMAT(create_time,'%Y-%m-%d')");
        List<OrderStatisticsDataVO> orderStatisticsDataVOS =
                orderStatisticsRepository.getOrderStatisticsData(queryWrapper);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(dates[0]);

        List<OrderStatisticsDataVO> result = new ArrayList<>();
        // 时间判定，将数据填充好
        // 如果当前的时间，在结束时间之前
        while (calendar.getTime().before(dates[1])) {
            OrderStatisticsDataVO item = null;
            // 判定是否已经有这一天的数据
            for (OrderStatisticsDataVO orderStatisticsDataVO : orderStatisticsDataVOS) {
                if (orderStatisticsDataVO.getCreateTime().equals(calendar.getTime())) {
                    item = orderStatisticsDataVO;
                }
            }
            // 如果数据不存在，则进行数据填充
            if (item == null) {
                item = new OrderStatisticsDataVO();
                item.setPrice(0d);
                item.setCreateTime(calendar.getTime());
            }
            result.add(item);
            // 增加时间
            calendar.set(Calendar.DAY_OF_MONTH, calendar.get(Calendar.DAY_OF_MONTH) + 1);
        }
        return result;
    }

    @Override
    public IPage<OrderSimpleVO> getStatistics(StatisticsQueryParam statisticsQueryParam, PageVO pageVO) {

        QueryWrapper<OrderSimpleVO> queryWrapper = new QueryWrapper<>();
        Date[] dates = StatisticsDateUtil.getDateArray(statisticsQueryParam);
        queryWrapper.between("o.create_time", dates[0], dates[1]);
        queryWrapper.eq(
                StringUtils.isNotEmpty(statisticsQueryParam.getStoreId()),
                "o.store_id",
                statisticsQueryParam.getStoreId());

        queryWrapper.eq("o.delete_flag", false);
        queryWrapper.groupBy("o.id");
        queryWrapper.orderByDesc("o.id");
        return orderStatisticsRepository.queryByParams(PageUtil.initPage(pageVO), queryWrapper);
    }

    @Override
    public List<TradeTrendVO> tradeTrend(StatisticsQueryParam statisticsQueryParam) {
        Date[] dates = StatisticsDateUtil.getDateArray(statisticsQueryParam);

        QueryWrapper<Object> orderQw = Wrappers.query();
        orderQw.between("create_time", dates[0], dates[1]);
        orderQw.eq(
                StringUtils.isNotEmpty(statisticsQueryParam.getStoreId()),
                "store_id",
                statisticsQueryParam.getStoreId());
        orderQw.groupBy("DATE_FORMAT(create_time,'%Y-%m-%d')");
        List<Map<String, Object>> orderGroup = orderStatisticsRepository.groupOrderByDay(orderQw);

        QueryWrapper<Object> payQw = Wrappers.query();
        payQw.between("payment_time", dates[0], dates[1]);
        payQw.eq("pay_status", PayStatusEnum.PAID.name());
        payQw.eq(
                StringUtils.isNotEmpty(statisticsQueryParam.getStoreId()),
                "store_id",
                statisticsQueryParam.getStoreId());
        payQw.groupBy("DATE_FORMAT(payment_time,'%Y-%m-%d')");
        List<Map<String, Object>> payGroup = orderStatisticsRepository.groupPaymentByDay(payQw);

        QueryWrapper<Object> refundQw = Wrappers.query();
        refundQw.eq("service_status", "COMPLETE");
        refundQw.apply("IFNULL(refund_time, update_time) BETWEEN {0} AND {1}", dates[0], dates[1]);
        refundQw.eq(
                StringUtils.isNotEmpty(statisticsQueryParam.getStoreId()),
                "store_id",
                statisticsQueryParam.getStoreId());
        refundQw.groupBy("DATE_FORMAT(IFNULL(refund_time, update_time),'%Y-%m-%d')");
        List<Map<String, Object>> refundGroup = orderStatisticsRepository.groupRefundByDay(refundQw);

        Map<String, TradeTrendVO> dayMap = new LinkedHashMap<>();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(dates[0]);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        while (!calendar.getTime().after(dates[1])) {
            String key = cn.breeze.common.utils.DateUtil.formatDate(calendar.getTime());
            TradeTrendVO vo = new TradeTrendVO();
            vo.setDate(calendar.getTime());
            dayMap.put(key, vo);
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }
        fillTradeTrend(dayMap, orderGroup, true, false);
        fillTradeTrend(dayMap, payGroup, false, true);
        fillTradeRefund(dayMap, refundGroup);
        return new ArrayList<>(dayMap.values());
    }

    private void fillTradeTrend(
            Map<String, TradeTrendVO> dayMap, List<Map<String, Object>> rows, boolean order, boolean pay) {
        if (rows == null) {
            return;
        }
        for (Map<String, Object> row : rows) {
            String day = String.valueOf(row.get("create_time"));
            TradeTrendVO vo = dayMap.get(day);
            if (vo == null) {
                continue;
            }
            Long num = row.get("order_num") == null
                    ? 0L
                    : Long.valueOf(row.get("order_num").toString());
            Double price = row.get("price") == null
                    ? 0D
                    : Double.valueOf(row.get("price").toString());
            if (order) {
                vo.setOrderNum(num);
                vo.setOrderAmount(price);
            }
            if (pay) {
                vo.setPaymentOrderNum(num);
                vo.setPaymentAmount(price);
            }
        }
    }

    private void fillTradeRefund(Map<String, TradeTrendVO> dayMap, List<Map<String, Object>> rows) {
        if (rows == null) {
            return;
        }
        for (Map<String, Object> row : rows) {
            String day = String.valueOf(row.get("create_time"));
            TradeTrendVO vo = dayMap.get(day);
            if (vo == null) {
                continue;
            }
            vo.setRefundOrderNum(
                    row.get("order_num") == null
                            ? 0L
                            : Long.valueOf(row.get("order_num").toString()));
            vo.setRefundOrderPrice(
                    row.get("price") == null
                            ? 0D
                            : Double.valueOf(row.get("price").toString()));
        }
    }
}
