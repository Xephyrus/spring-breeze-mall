package cn.breeze.modules.order.order.support;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.appointment.entity.dos.AppointmentVerificationCode;
import cn.breeze.modules.appointment.entity.enums.AppointmentVerificationCodeStatusEnum;
import cn.breeze.modules.appointment.entity.vo.AppointmentVerificationResultVO;
import cn.breeze.modules.appointment.support.AppointmentVerificationSupport;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.dto.OrderVerificationRecordSearchParams;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.vo.OrderVerificationGoodsVO;
import cn.breeze.modules.order.order.entity.vo.OrderVerificationPreviewVO;
import cn.breeze.modules.order.order.entity.vo.OrderVerificationRecordVO;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import cn.breeze.modules.order.order.repository.OrderRepository;
import cn.breeze.modules.order.order.service.OrderItemService;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 订单核销与自提支撑组件
 * <p>
 * 负责核销码验证、自提订单与虚拟订单提货核销、核销扫码预览以及门店核销台账记录分页查询。
 *
 * @author Bulbasaur
 * @since 2026-11-12
 */
@Slf4j
@Component
public class OrderVerificationSupport {

    private final OrderItemService orderItemService;
    private final OrderPickupSupport orderPickupSupport;
    private final AppointmentVerificationSupport appointmentVerificationSupport;

    private final OrderRepository orderRepository;

    /**
     * 注入订单明细、预约协作和带事务及日志代理的提货组件。
     *
     * @param orderItemService 订单明细查询
     * @param appointmentVerificationSupport 预约核销组件，不经过完整预约服务
     * @param orderPickupSupport 自提及虚拟订单核销组件
     * @param orderRepository 订单查询
     */
    public OrderVerificationSupport(
            OrderItemService orderItemService,
            AppointmentVerificationSupport appointmentVerificationSupport,
            OrderPickupSupport orderPickupSupport,
            OrderRepository orderRepository) {
        this.orderItemService = orderItemService;
        this.appointmentVerificationSupport = appointmentVerificationSupport;
        this.orderPickupSupport = orderPickupSupport;
        this.orderRepository = orderRepository;
    }

    /**
     * 校验自提/虚拟订单核销资格与核销码准确性
     *
     * @param order            订单实体
     * @param verificationCode 核销码
     */
    public void checkVerificationOrder(Order order, String verificationCode) {
        orderPickupSupport.checkVerificationOrder(order, verificationCode);
    }

    /**
     * 指定订单与核销码提货核销
     *
     * @param orderSn          订单编号
     * @param verificationCode 核销码
     * @param orderService     订单服务接口
     * @return 提货完成后的订单
     */
    public Order take(String orderSn, String verificationCode, OrderService orderService) {
        return orderPickupSupport.take(orderSn, verificationCode, orderService);
    }

    /**
     * 扫码确认核销
     *
     * @param code         核销码字符串
     * @param orderService 订单服务接口
     * @return 核销结果文案
     */
    public String confirmVerification(String code, OrderService orderService) {
        if (Strings.isBlank(code)) {
            throw new ServiceException(ResultCode.ORDER_TAKE_ERROR);
        }
        String verificationCode = code.trim();
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        String userId = UserContext.getCurrentUser().getId();
        if (appointmentVerificationSupport.hasVerificationCode(storeId, verificationCode)) {
            AppointmentVerificationResultVO result =
                    appointmentVerificationSupport.verifyCodeByOperator(storeId, userId, verificationCode);
            if (Boolean.TRUE.equals(result.getAllVerified())) {
                return Boolean.TRUE.equals(result.getOrderCompleted()) ? "核销全部完成，订单已完结" : "核销全部完成，工单进行中";
            }
            return "核销成功，已核销 " + result.getVerifiedCount() + "/" + result.getTotalCount() + " 次";
        }
        Order order = orderRepository
                .findActiveByVerificationCodeAndStore(verificationCode, storeId)
                .orElse(null);
        if (order == null) {
            throw new ServiceException(ResultCode.ORDER_TAKE_ERROR);
        }
        if (!OrderStatusEnum.TAKE.name().equals(order.getOrderStatus())
                && !OrderStatusEnum.STAY_PICKED_UP.name().equals(order.getOrderStatus())) {
            throw new ServiceException(ResultCode.ORDER_TAKE_ERROR);
        }
        orderPickupSupport.take(order.getSn(), verificationCode, orderService);
        return "核销成功";
    }

    /**
     * 核销前扫码预览待核销商品信息
     *
     * @param code         核销码
     * @param orderService 订单服务接口
     * @return 核销预览视图对象
     */
    public OrderVerificationPreviewVO previewVerification(String code, OrderService orderService) {
        if (Strings.isBlank(code)) {
            throw new ServiceException(ResultCode.ORDER_TAKE_ERROR);
        }
        String verificationCode = code.trim();
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        AppointmentVerificationCode appointmentCode =
                appointmentVerificationSupport.findVerificationCode(storeId, verificationCode);
        if (appointmentCode != null) {
            if (!AppointmentVerificationCodeStatusEnum.UNUSED.name().equals(appointmentCode.getStatus())) {
                throw new ServiceException(ResultCode.APPOINTMENT_CODE_ALREADY_USED);
            }
            OrderItem item = orderItemService.getBySn(appointmentCode.getOrderItemSn());
            OrderVerificationGoodsVO goods = toVerificationGoods(item, 1);
            if (Strings.isBlank(goods.getOrderItemSn())) {
                goods.setOrderItemSn(appointmentCode.getOrderItemSn());
            }
            OrderVerificationPreviewVO preview = new OrderVerificationPreviewVO();
            preview.setCode(appointmentCode.getCode());
            preview.setOrderSn(appointmentCode.getOrderSn());
            preview.setGoods(Collections.singletonList(goods));
            return preview;
        }
        Order order = orderRepository
                .findActiveByVerificationCodeAndStore(verificationCode, storeId)
                .orElse(null);
        if (order == null
                || (!OrderStatusEnum.TAKE.name().equals(order.getOrderStatus())
                        && !OrderStatusEnum.STAY_PICKED_UP.name().equals(order.getOrderStatus()))) {
            throw new ServiceException(ResultCode.ORDER_TAKE_ERROR);
        }
        List<OrderItem> items = orderItemService.getByOrderSn(order.getSn());
        OrderVerificationPreviewVO preview = new OrderVerificationPreviewVO();
        preview.setCode(order.getVerificationCode());
        preview.setOrderSn(order.getSn());
        preview.setGoods(items.stream()
                .map(item -> toVerificationGoods(item, item.getNum()))
                .collect(Collectors.toList()));
        return preview;
    }

    /**
     * 封装核销商品行数据
     *
     * @param item 订单项实体
     * @param num  核销数量
     * @return 预览商品行
     */
    public OrderVerificationGoodsVO toVerificationGoods(OrderItem item, Integer num) {
        OrderVerificationGoodsVO goods = new OrderVerificationGoodsVO();
        goods.setNum(num);
        if (item == null) {
            return goods;
        }
        goods.setOrderItemSn(item.getSn());
        goods.setGoodsName(item.getGoodsName());
        goods.setImage(item.getImage());
        goods.setSpecs(item.getSpecs());
        return goods;
    }

    /**
     * 分页查询门店核销台账记录
     *
     * @param params      查询参数
     * @param orderMapper 订单持久层映射器
     * @return 核销记录分页
     */
    public IPage<OrderVerificationRecordVO> verificationRecordPage(
            OrderVerificationRecordSearchParams params, OrderMapper orderMapper) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        if (params == null) {
            params = new OrderVerificationRecordSearchParams();
        }
        params.setGoodsName(Strings.trimToNull(params.getGoodsName()));
        params.setVerifierName(Strings.trimToNull(params.getVerifierName()));
        return orderMapper.pageVerificationRecords(PageUtil.initPageWithoutOrder(params), storeId, params);
    }

    /**
     * 根据核销码查询指定提货状态订单
     *
     * @param verificationCode 核销码
     * @param orderService     订单服务接口
     * @return 订单实体
     */
    public Order getOrderByVerificationCode(String verificationCode, OrderService orderService) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        Order order = orderRepository
                .findTakeByVerificationCodeAndStore(storeId, verificationCode)
                .orElse(null);
        if (order == null) {
            throw new ServiceException(ResultCode.ORDER_TAKE_ERROR);
        }
        return order;
    }
}
