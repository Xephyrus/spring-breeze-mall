package cn.breeze.modules.appointment.support;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.CollUtils;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.SnowFlake;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.appointment.entity.dos.*;
import cn.breeze.modules.appointment.entity.dto.AppointmentCheckoutDTO;
import cn.breeze.modules.appointment.entity.enums.AppointmentServiceModeEnum;
import cn.breeze.modules.appointment.entity.enums.AppointmentVerificationCodeStatusEnum;
import cn.breeze.modules.appointment.entity.enums.AppointmentWorkOrderStatusEnum;
import cn.breeze.modules.appointment.mapper.*;
import cn.breeze.modules.appointment.repository.AppointmentConfigRepository;
import cn.breeze.modules.appointment.repository.AppointmentGoodsConfigRepository;
import cn.breeze.modules.appointment.repository.AppointmentOrderExtRepository;
import cn.breeze.modules.appointment.repository.AppointmentWorkOrderRepository;
import cn.breeze.modules.appointment.util.AppointmentGeoFence;
import cn.breeze.modules.appointment.util.AppointmentSnUtil;
import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.cart.entity.vo.CartSkuVO;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import cn.breeze.modules.order.order.service.OrderItemService;
import cn.breeze.modules.order.order.support.OrderLifecycleSupport;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

/**
 * 预约下单校验、上下文绑定与支付后履约业务支持组件
 * <p>
 * 负责加车/结算上下文校验、电子围栏判定、预约扩展信息持久化以及支付成功后的工单与核销码生成。
 *
 * @author Bulbasaur
 * @since 2026-11-12
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AppointmentCheckoutSupport {

    private static final String FULFILL_FAIL_CANCEL_REASON = "预约时段库存不足，支付失败已退款";

    private final AppointmentSlotStockMapper slotStockMapper;

    private final AppointmentOrderExtMapper orderExtMapper;

    private final AppointmentOrderExtRepository orderExtRepository;

    private final AppointmentWorkOrderMapper workOrderMapper;

    private final AppointmentWorkOrderRepository workOrderRepository;

    private final AppointmentVerificationCodeMapper verificationCodeMapper;

    private final AppointmentStoreConfigMapper storeConfigMapper;

    private final AppointmentConfigRepository configRepository;

    private final AppointmentGoodsExtMapper goodsExtMapper;

    private final AppointmentGoodsConfigRepository goodsConfigRepository;

    private final AppointmentSystemFormMapper systemFormMapper;

    private final OrderMapper orderMapper;

    private final OrderItemService orderItemService;

    private final OrderLifecycleSupport orderLifecycleSupport;

    private final AppointmentSlotStockSupport appointmentSlotStockSupport;

    private final AppointmentVerificationSupport appointmentVerificationSupport;

    private final AppointmentConfigSupport appointmentConfigSupport;

    private final AppointmentAfterSaleSupport appointmentAfterSaleSupport;

    /**
     * 校验并填充结算上下文（预约时段有效性、余量及服务区域电子围栏）
     *
     * @param tradeDTO 交易DTO
     * @param checkout 预约结算上下文DTO
     */
    public void validateAndEnrichCheckout(TradeDTO tradeDTO, AppointmentCheckoutDTO checkout) {
        List<CartSkuVO> checked = tradeDTO.getCheckedSkuList();
        if (CollUtils.isEmpty(checked)) {
            checked = tradeDTO.getSkuList();
        }
        if (CollUtils.isEmpty(checked) || checked.get(0).getGoodsSku() == null) {
            throw new ServiceException(ResultCode.APPOINTMENT_SKU_NOT_FOUND);
        }
        CartSkuVO line = checked.get(0);
        String skuId = line.getGoodsSku().getId();
        if (Strings.isNotBlank(checkout.getSkuId()) && !skuId.equals(checkout.getSkuId())) {
            throw new ServiceException(ResultCode.APPOINTMENT_SKU_NOT_FOUND);
        }
        checkout.setSkuId(skuId);
        AppointmentSlotStock stock = slotStockMapper.selectById(checkout.getSlotStockId());
        if (stock == null || Boolean.TRUE.equals(stock.getDeleteFlag()) || !skuId.equals(stock.getSkuId())) {
            throw new ServiceException(ResultCode.APPOINTMENT_SLOT_NOT_FOUND);
        }
        if (!appointmentSlotStockSupport.isSlotStartAfterNow(stock.getSlotDate(), stock.getSlotStartTime())) {
            throw new ServiceException(ResultCode.APPOINTMENT_SLOT_EXPIRED);
        }
        int quantity = line.getNum() == null ? 1 : line.getNum();
        if (stock.getAvailableQty() != null && stock.getAvailableQty() < quantity) {
            throw new ServiceException(ResultCode.APPOINTMENT_SLOT_INSUFFICIENT);
        }
        checkout.setSlotDate(stock.getSlotDate());
        checkout.setSlotStartTime(stock.getSlotStartTime());
        checkout.setSlotEndTime(stock.getSlotEndTime());
        if (Strings.isBlank(checkout.getServiceMode())) {
            throw new ServiceException(ResultCode.APPOINTMENT_CHECKOUT_CONTEXT_MISSING);
        }
        if (AppointmentServiceModeEnum.ON_SITE.name().equals(checkout.getServiceMode())
                && Strings.isBlank(checkout.getServiceAddressSnapshot())) {
            throw new ServiceException(ResultCode.APPOINTMENT_CHECKOUT_CONTEXT_MISSING);
        }
        AppointmentGoodsExt goodsExt = goodsConfigRepository
                .findActiveExtByGoodsId(line.getGoodsSku().getGoodsId())
                .orElse(null);
        if (!appointmentSlotStockSupport.isBookableSlotDate(goodsExt, stock.getSlotDate())) {
            throw new ServiceException(ResultCode.APPOINTMENT_DATE_NOT_BOOKABLE);
        }
        if (goodsExt != null && Strings.isNotBlank(goodsExt.getSystemFormId())) {
            checkout.setFormAnswerJson(buildFormAnswerJson(checkout, goodsExt, quantity));
        }
        if (AppointmentServiceModeEnum.ON_SITE.name().equals(checkout.getServiceMode())) {
            String storeId = goodsExt == null ? null : goodsExt.getStoreId();
            if (Strings.isBlank(storeId) && line.getGoodsSku() != null) {
                storeId = line.getGoodsSku().getStoreId();
            }
            assertInsideServiceArea(storeId, checkout);
        }
    }

    /**
     * 判断店铺是否启用了上门服务区域电子围栏
     *
     * @param storeId 店铺ID
     * @return 是否开启
     */
    public boolean isServiceAreaEnabled(String storeId) {
        return serviceAreaPolygons(storeId) != null;
    }

    /**
     * 校验预约服务地址坐标是否落在服务区域多边形内
     *
     * @param storeId  店铺ID
     * @param checkout 结算参数
     */
    public void assertInsideServiceArea(String storeId, AppointmentCheckoutDTO checkout) {
        List<List<double[]>> polygons = serviceAreaPolygons(storeId);
        if (polygons == null) {
            return;
        }
        Double lng = checkout.getServiceLongitude();
        Double lat = checkout.getServiceLatitude();
        if (lng == null || lat == null) {
            throw new ServiceException(ResultCode.APPOINTMENT_SERVICE_AREA_POINT_REQUIRED);
        }
        if (!AppointmentGeoFence.containsAny(lng, lat, polygons)) {
            throw new ServiceException(ResultCode.APPOINTMENT_SERVICE_AREA_OUTSIDE);
        }
    }

    /**
     * 解析店铺上门服务区域多边形配置
     *
     * @param storeId 店铺ID
     * @return 多边形顶点列表
     */
    public List<List<double[]>> serviceAreaPolygons(String storeId) {
        if (Strings.isBlank(storeId)) {
            return null;
        }
        AppointmentStoreConfig config =
                appointmentConfigSupport.loadStoreConfig(storeId, AppointmentServiceModeEnum.ON_SITE.name());
        if (config == null || Strings.isBlank(config.getConfigJson())) {
            return null;
        }
        JsonNode json = JsonUtil.parseTree(config.getConfigJson());
        if (!Boolean.TRUE.equals(JsonUtil.getBool(json, "serviceAreaEnabled"))) {
            return null;
        }
        List<List<double[]>> polygons = AppointmentGeoFence.parsePolygons(JsonUtil.getText(json, "serviceAreaGeo"));
        return polygons.isEmpty() ? null : polygons;
    }

    /**
     * 从 TradeDTO 或本地线程上下文中获取预约结算上下文
     *
     * @param tradeDTO 交易DTO
     * @return 结算上下文
     */
    public AppointmentCheckoutDTO resolveCheckout(TradeDTO tradeDTO) {
        if (tradeDTO == null) {
            return null;
        }
        if (tradeDTO.getAppointmentCheckout() != null) {
            return tradeDTO.getAppointmentCheckout();
        }
        return AppointmentCheckoutContextHolder.get(tradeDTO.getMemberId());
    }

    /**
     * 构建预约表单答案JSON
     *
     * @param checkout 结算上下文
     * @param goodsExt 预约商品扩展
     * @param quantity 购买数量
     * @return 标准化答案JSON
     */
    public String buildFormAnswerJson(AppointmentCheckoutDTO checkout, AppointmentGoodsExt goodsExt, int quantity) {
        if (goodsExt == null || Strings.isBlank(goodsExt.getSystemFormId())) {
            return null;
        }
        String schema = goodsExt.getSystemFormSnapshot();
        if (Strings.isBlank(schema)) {
            AppointmentSystemForm form = systemFormMapper.selectById(goodsExt.getSystemFormId());
            schema = form == null ? null : form.getFormSchema();
        }
        return AppointmentFormAnswerSupport.normalize(
                checkout.getFormAnswerJson(),
                schema,
                goodsExt.getSystemFormId(),
                goodsExt.getFormSubmitMode(),
                quantity);
    }

    /**
     * 构建退订规则快照JSON
     *
     * @param goodsExt 预约商品扩展
     * @return 快照JSON
     */
    public String buildCancelPolicySnapshot(AppointmentGoodsExt goodsExt) {
        if (goodsExt == null) {
            return null;
        }
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("cancelMode", goodsExt.getCancelMode());
        json.put("cancelHours", goodsExt.getCancelHours());
        return JsonUtil.toJson(json);
    }

    /**
     * 从主订单或已落库扩展中恢复预约结算上下文
     *
     * @param order 主订单
     * @return 结算上下文
     */
    public AppointmentCheckoutDTO resolveCheckoutFromOrder(Order order) {
        AppointmentCheckoutDTO checkout = AppointmentCheckoutContextHolder.get(order.getMemberId());
        if (checkout != null) {
            return checkout;
        }
        AppointmentOrderExt existing =
                orderExtRepository.findByOrderSnIncludingDeleted(order.getSn()).orElse(null);
        if (existing == null) {
            return null;
        }
        checkout = new AppointmentCheckoutDTO();
        checkout.setSkuId(existing.getSkuId());
        checkout.setSlotStockId(existing.getSlotStockId());
        checkout.setServiceMode(existing.getServiceMode());
        checkout.setSlotDate(existing.getSlotDate());
        checkout.setSlotStartTime(existing.getSlotStartTime());
        checkout.setSlotEndTime(existing.getSlotEndTime());
        checkout.setContactName(existing.getContactName());
        checkout.setContactPhone(existing.getContactPhone());
        checkout.setServiceAddressSnapshot(existing.getServiceAddressSnapshot());
        checkout.setFormAnswerJson(existing.getFormAnswerJson());
        return checkout;
    }

    /**
     * 持久化订单预约扩展记录
     *
     * @param orderSn      订单编号
     * @param checkoutHint 预约上下文线索（可为空）
     */
    @Transactional(rollbackFor = Exception.class)
    public void persistOrderExt(String orderSn, AppointmentCheckoutDTO checkoutHint) {
        Order order = orderMapper.selectForUpdateBySn(orderSn);
        if (order == null || !OrderTypeEnum.APPOINTMENT.name().equals(order.getOrderType())) {
            return;
        }
        if (orderExtRepository.existsByOrderSn(orderSn)) {
            return;
        }
        AppointmentCheckoutDTO checkout = checkoutHint != null ? checkoutHint : resolveCheckoutFromOrder(order);
        if (checkout == null) {
            throw new ServiceException(ResultCode.APPOINTMENT_CHECKOUT_CONTEXT_MISSING);
        }
        List<OrderItem> items = orderItemService.getByOrderSn(orderSn);
        if (CollUtils.isEmpty(items)) {
            throw new ServiceException(ResultCode.ORDER_NOT_EXIST);
        }
        OrderItem item = items.get(0);
        AppointmentSlotStock stock = slotStockMapper.selectById(checkout.getSlotStockId());
        if (stock == null
                || Boolean.TRUE.equals(stock.getDeleteFlag())
                || !item.getSkuId().equals(stock.getSkuId())) {
            throw new ServiceException(ResultCode.APPOINTMENT_SLOT_NOT_FOUND);
        }
        AppointmentGoodsExt goodsExt =
                goodsConfigRepository.findActiveExtByGoodsId(item.getGoodsId()).orElse(null);
        AppointmentStoreConfig storeConfig = configRepository
                .findActiveByStoreAndMode(order.getStoreId(), checkout.getServiceMode())
                .orElse(null);
        int quantity = item.getNum() == null ? 1 : item.getNum();
        AppointmentOrderExt ext = new AppointmentOrderExt();
        ext.setId(SnowFlake.getIdStr());
        ext.setOrderSn(orderSn);
        ext.setGoodsId(item.getGoodsId());
        ext.setSkuId(item.getSkuId());
        ext.setStoreId(order.getStoreId());
        ext.setMemberId(order.getMemberId());
        ext.setServiceMode(checkout.getServiceMode());
        ext.setSlotStockId(stock.getId());
        ext.setSlotDate(stock.getSlotDate());
        ext.setSlotStartTime(stock.getSlotStartTime());
        ext.setSlotEndTime(stock.getSlotEndTime());
        ext.setQuantity(quantity);
        ext.setContactName(checkout.getContactName());
        ext.setContactPhone(checkout.getContactPhone());
        ext.setServiceAddressSnapshot(checkout.getServiceAddressSnapshot());
        ext.setFormAnswerJson(buildFormAnswerJson(checkout, goodsExt, quantity));
        ext.setCancelPolicySnapshot(buildCancelPolicySnapshot(goodsExt));
        ext.setWorkOrderVisibleSnapshot(
                storeConfig == null || !Boolean.FALSE.equals(storeConfig.getWorkOrderVisible()));
        ext.setRefundedAmount(0D);
        ext.setDeleteFlag(false);
        orderExtMapper.insert(ext);
    }

    /**
     * 支付成功后的核心履约流程（锁订单、扣减时段库存、生成工单与核销码、推进订单状态）。
     * 仅已支付且订单状态为PAID时允许履约；取消后迟到或重复的支付消息不得重新扣库存、生成工单。
     *
     * @param orderSn 订单编号
     */
    @Transactional(rollbackFor = Exception.class)
    public void fulfillAfterPayment(String orderSn) {
        Order order = orderMapper.selectForUpdateBySn(orderSn);
        if (order == null || !OrderTypeEnum.APPOINTMENT.name().equals(order.getOrderType())) {
            return;
        }
        if (!PayStatusEnum.PAID.name().equals(order.getPayStatus())) {
            log.warn("预约履约跳过，订单未支付，orderSn={}", orderSn);
            return;
        }
        if (!OrderStatusEnum.PAID.name().equals(order.getOrderStatus())) {
            log.info("预约履约跳过，订单状态不允许履约，orderSn={}，orderStatus={}", orderSn, order.getOrderStatus());
            return;
        }
        try {
            persistOrderExt(orderSn, null);
        } catch (ServiceException e) {
            log.error("预约履约失败，结算上下文缺失，orderSn={}", orderSn, e);
            failFulfillment(orderSn, null, 0);
            return;
        }
        AppointmentOrderExt orderExt =
                orderExtRepository.findActiveByOrderSn(orderSn).orElse(null);
        if (orderExt == null) {
            log.error("预约履约失败，订单扩展缺失，orderSn={}", orderSn);
            failFulfillment(orderSn, null, 0);
            return;
        }
        if (workOrderRepository.existsByOrderSn(orderSn)) {
            // 幂等分支：工单已存在说明此前履约已成功过，这里只补一次状态推进。
            // 订单可能已经是 TAKE（重试）——那就不需要再推；不是 TAKE 说明状态被改过，记日志但不阻断。
            if (!appointmentVerificationSupport.transitionOrderToTake(orderSn)) {
                log.warn("预约履约幂等分支：订单未从 PAID 推进到 TAKE，orderSn={}，orderStatus={}", orderSn, order.getOrderStatus());
            }
            return;
        }
        int quantity = orderExt.getQuantity() == null ? 1 : orderExt.getQuantity();
        if (!appointmentSlotStockSupport.deductSlotStock(orderExt.getSlotStockId(), quantity)) {
            failFulfillment(orderSn, orderExt.getSlotStockId(), quantity);
            throw new ServiceException(ResultCode.APPOINTMENT_SLOT_INSUFFICIENT);
        }
        try {
            createWorkOrderAndCodes(order, orderExt, quantity);
            // 状态推进失败必须回滚：工单和核销码已经插入，如果订单没进 TAKE，
            // 就会留下「有工单、有核销码，但订单还是 PAID」的脏数据，后续核销和爽约任务都对不上。
            // 正常情况下这里不会失败（前面已校验 PAID 且持有行锁），失败说明状态被绕过锁改写。
            if (!appointmentVerificationSupport.transitionOrderToTake(orderSn)) {
                throw new ServiceException("预约订单状态推进失败，orderSn=" + orderSn);
            }
            appointmentAfterSaleSupport.notifyBookingSuccess(orderSn);
        } catch (Exception e) {
            log.error("预约履约失败，orderSn={}", orderSn, e);
            appointmentSlotStockSupport.restoreSlotStock(orderExt.getSlotStockId(), quantity);
            failFulfillment(orderSn, orderExt.getSlotStockId(), quantity);
            throw e;
        }
    }

    /**
     * 生成工单与核销码
     *
     * @param order    主订单
     * @param orderExt 预约扩展实体
     * @param quantity 预约数量
     */
    public void createWorkOrderAndCodes(Order order, AppointmentOrderExt orderExt, int quantity) {
        AppointmentStoreConfig storeConfig = configRepository
                .findActiveByStoreAndMode(order.getStoreId(), orderExt.getServiceMode())
                .orElse(null);
        String initialStatus;
        if (AppointmentServiceModeEnum.ON_SITE.name().equals(orderExt.getServiceMode())
                && storeConfig != null
                && Boolean.TRUE.equals(storeConfig.getAcceptOrderEnabled())) {
            initialStatus = AppointmentWorkOrderStatusEnum.PENDING_CLAIM.name();
        } else {
            initialStatus = AppointmentWorkOrderStatusEnum.WAIT_VERIFY.name();
        }
        AppointmentWorkOrder workOrder = new AppointmentWorkOrder();
        workOrder.setId(SnowFlake.getIdStr());
        workOrder.setWorkOrderSn(AppointmentSnUtil.workOrderSn());
        workOrder.setOrderSn(order.getSn());
        workOrder.setMemberId(order.getMemberId());
        workOrder.setStoreId(order.getStoreId());
        workOrder.setServiceMode(orderExt.getServiceMode());
        workOrder.setServiceStatus(initialStatus);
        workOrder.setAppointmentTime(appointmentSlotStockSupport.buildAppointmentDateTime(orderExt));
        workOrder.setBookerName(orderExt.getContactName());
        workOrder.setBookerPhone(orderExt.getContactPhone());
        workOrder.setAppointmentAddress(orderExt.getServiceAddressSnapshot());
        workOrder.setDeleteFlag(false);
        workOrderMapper.insert(workOrder);

        List<OrderItem> items = orderItemService.getByOrderSn(order.getSn());
        String orderItemSn = CollUtils.isEmpty(items) ? null : items.get(0).getSn();
        Set<String> usedCodes = new HashSet<>();
        for (int i = 1; i <= quantity; i++) {
            AppointmentVerificationCode code = new AppointmentVerificationCode();
            code.setId(SnowFlake.getIdStr());
            code.setOrderSn(order.getSn());
            code.setOrderItemSn(orderItemSn);
            code.setStoreId(order.getStoreId());
            code.setMemberId(order.getMemberId());
            code.setSeqNo(i);
            code.setStatus(AppointmentVerificationCodeStatusEnum.UNUSED.name());
            code.setCode(appointmentVerificationSupport.generateUniqueCode(order.getStoreId(), usedCodes));
            code.setDeleteFlag(false);
            verificationCodeMapper.insert(code);
        }
    }

    /**
     * 履约失败兜底取消
     *
     * @param orderSn     订单编号
     * @param slotStockId 时段库存ID
     * @param quantity    数量
     */
    public void failFulfillment(String orderSn, String slotStockId, int quantity) {
        if (Strings.isNotBlank(slotStockId) && quantity > 0) {
            appointmentSlotStockSupport.restoreSlotStock(slotStockId, quantity);
        }
        orderLifecycleSupport.systemCancel(orderSn, FULFILL_FAIL_CANCEL_REASON, true);
    }
}
