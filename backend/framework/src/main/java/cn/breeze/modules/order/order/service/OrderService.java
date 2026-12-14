package cn.breeze.modules.order.order.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.live.entity.vos.LiveRoomVO;
import cn.breeze.modules.member.entity.dto.MemberAddressDTO;
import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dto.OrderFulfillParamsDTO;
import cn.breeze.modules.order.order.entity.dto.OrderMessage;
import cn.breeze.modules.order.order.entity.dto.OrderSearchParams;
import cn.breeze.modules.order.order.entity.dto.OrderVerificationRecordSearchParams;
import cn.breeze.modules.order.order.entity.dto.PartDeliveryParamsDTO;
import cn.breeze.modules.order.order.entity.vo.OrderDetailVO;
import cn.breeze.modules.order.order.entity.vo.OrderNumVO;
import cn.breeze.modules.order.order.entity.vo.OrderSimpleVO;
import cn.breeze.modules.order.order.entity.vo.OrderVerificationPreviewVO;
import cn.breeze.modules.order.order.entity.vo.OrderVerificationRecordVO;
import cn.breeze.modules.order.order.entity.vo.PaymentLog;
import cn.breeze.modules.system.entity.vo.Traces;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

/**
 * 子订单业务层
 *
 * @author Chopper
 * @since 2020/11/17 7:36 下午
 */
public interface OrderService {

    /**
     * 按条件查询订单列表。
     *
     * @param wrapper 查询条件
     * @return 订单列表
     */
    java.util.List<Order> list(com.baomidou.mybatisplus.core.conditions.Wrapper<Order> wrapper);

    /**
     * 新增订单。
     *
     * @param order 订单
     * @return 是否成功
     */
    boolean save(Order order);

    /**
     * 按主键更新订单。
     *
     * @param order 订单
     * @return 是否成功
     */
    boolean updateById(Order order);

    /**
     * 批量新增订单（下单落库）。
     *
     * @param orders 订单列表
     * @return 是否全部成功
     */
    boolean saveBatch(java.util.List<Order> orders);

    /**
     * 店铺改名后同步更新订单里的店铺名称。
     *
     * @param storeId   店铺 ID
     * @param storeName 新店铺名
     * @return 受影响行数
     */
    int renameStore(String storeId, String storeName);

    /**
     * 写入虚拟订单核销码。
     *
     * @param orderSn 订单号
     * @param code    核销码
     * @return 受影响行数
     */
    int updateVerificationCode(String orderSn, String code);

    /**
     * 判断该店铺下核销码是否已被占用。
     *
     * @param storeId 店铺 ID
     * @param code    核销码
     * @return 是否已存在
     */
    boolean existsVerificationCode(String storeId, String code);

    /**
     * 系统取消订单
     *
     * @param orderSn 订单编号
     * @param reason  错误原因
     * @param refundMoney 是否退款
     */
    void systemCancel(String orderSn, String reason, Boolean refundMoney);

    /**
     * 根据sn查询
     *
     * @param orderSn 订单编号
     * @return 订单信息
     */
    Order getBySn(String orderSn);

    /**
     * 买家订单列表
     *
     * @param orderSearchParams 查询参数
     * @return 买家订单分页
     */
    IPage<OrderSimpleVO> queryBuyerByParams(OrderSearchParams orderSearchParams);

    /**
     * 商家、平台订单列表
     *
     * @param orderSearchParams 查询参数
     * @return 管理端订单分页
     */
    IPage<OrderSimpleVO> queryManageByParams(OrderSearchParams orderSearchParams);

    /**
     * 获取订单数量
     *
     * @param orderSearchParams 查询参数
     * @return 订单数量
     */
    OrderNumVO getOrderNumVO(OrderSearchParams orderSearchParams);

    /**
     * 订单信息
     *
     * @param orderSearchParams 查询参数
     * @return 订单信息
     */
    List<Order> queryListByParams(OrderSearchParams orderSearchParams);

    /**
     * 根据促销查询订单
     *
     * @param orderPromotionType 订单类型
     * @param payStatus          支付状态
     * @param parentOrderSn      依赖订单编号
     * @param orderSn            订单编号
     * @return 订单信息
     */
    List<Order> queryListByPromotion(String orderPromotionType, String payStatus, String parentOrderSn, String orderSn);

    /**
     * 根据促销查询订单
     *
     * @param orderPromotionType 订单类型
     * @param payStatus          支付状态
     * @param parentOrderSn      依赖订单编号
     * @param orderSn            订单编号
     * @return 订单信息
     */
    long queryCountByPromotion(String orderPromotionType, String payStatus, String parentOrderSn, String orderSn);

    /**
     * 父级拼团订单分组
     *
     * @param groupBuyId 拼团id
     * @return 拼团订单信息
     */
    List<Order> queryListByPromotion(String groupBuyId);

    /**
     * 查询导出订单列表
     *
     * @param orderSearchParams 查询参数
     * @return 导出订单列表
     */
    void queryExportOrder(HttpServletResponse response, OrderSearchParams orderSearchParams);

    /**
     * 订单详细
     *
     * @param orderSn 订单SN
     * @return 订单详细
     */
    OrderDetailVO queryDetail(String orderSn);

    /**
     * 创建订单
     * 1.检查交易信息
     * 2.循环交易购物车列表，创建订单以及相关信息
     *
     * @param tradeDTO 交易DTO
     */
    void intoDB(TradeDTO tradeDTO);

    /**
     * 订单付款
     * 修改订单付款信息
     * 记录订单流水
     * 支付事务提交后发布分销入账事件（本事务内不写分销）
     *
     * @param orderSn       订单编号
     * @param paymentMethod 支付方法
     * @param receivableNo  第三方流水
     */
    void payOrder(String orderSn, String paymentMethod, String receivableNo);

    /**
     * 普通订单支付入账（含金额一致性核验）
     *
     * @param orderSn       订单编号
     * @param paymentMethod 支付方法
     * @param receivableNo  第三方流水
     * @param price         实际支付金额（若非空则严格校验是否与应付金额一致）
     */
    void payOrder(String orderSn, String paymentMethod, String receivableNo, Double price);

    /**
     * 重复支付订单原路自动退款
     *
     * @param order         已支付订单
     * @param paymentMethod 重复支付的支付方式
     * @param receivableNo  第三方支付流水号
     */
    void refundDuplicatePayment(Order order, String paymentMethod, String receivableNo);

    /**
     * 订单确认成功
     *
     * @param orderSn
     */
    void afterOrderConfirm(String orderSn);

    /**
     * 取消订单
     *
     * @param orderSn 订单SN
     * @param reason  取消理由
     * @return 订单
     */
    Order cancel(String orderSn, String reason);

    /**
     * 发货信息修改
     * 日志功能内部实现
     *
     * @param orderSn          订单编号
     * @param memberAddressDTO 收货地址信息
     * @return 订单
     */
    Order updateConsignee(String orderSn, MemberAddressDTO memberAddressDTO);

    /**
     * 订单发货
     *
     * @param orderSn       订单编号
     * @param invoiceNumber 发货单号
     * @param logisticsId   物流公司
     * @return 订单
     */
    Order delivery(String orderSn, String invoiceNumber, String logisticsId);

    /**
     * 订单发货
     *
     * @param orderSn       订单编号
     * @return 订单
     */
    Order shunFengDelivery(String orderSn);

    /**
     * 获取物流踪迹
     *
     * @param orderSn 订单编号
     * @return 物流踪迹
     */
    Traces getTraces(String orderSn);

    /**
     * 获取地图版 物流踪迹
     *
     * @param orderSn 订单编号
     * @return 物流踪迹
     */
    Traces getMapTraces(String orderSn);

    /**
     * 订单核验
     *
     * @param verificationCode 验证码
     * @param orderSn          订单编号
     * @return 订单
     */
    Order take(String orderSn, String verificationCode);

    /**
     * 按核销码核销。预约码走预约核销，虚拟商品和自提走订单核销。
     *
     * @param code 核销码
     * @return 结果说明
     */
    String confirmVerification(String code);

    /**
     * 按核销码预览待核销货物，不改变核销状态。
     *
     * @param code 核销码
     * @return 待核销货物
     */
    OrderVerificationPreviewVO previewVerification(String code);

    /**
     * 本店核销记录
     *
     * @param params 分页与筛选
     * @return 核销记录
     */
    IPage<OrderVerificationRecordVO> verificationRecordPage(OrderVerificationRecordSearchParams params);

    /**
     * 根据核验码获取订单信息
     *
     * @param verificationCode 验证码
     * @return 订单
     */
    Order getOrderByVerificationCode(String verificationCode);

    /**
     * 订单完成
     *
     * @param orderSn 订单编号
     */
    void complete(String orderSn);

    /**
     * 系统定时完成订单
     *
     * @param orderSn 订单编号
     */
    void systemComplete(String orderSn);

    /**
     * E_COUPON 专用完成 CAS：仅允许 E_COUPON + payStatus=PAID + orderStatus=PAID → COMPLETED。
     *
     * @param orderSn 订单编号
     * @return 是否完成（含幂等已成功）
     */
    boolean systemCompleteECoupon(String orderSn);

    /**
     * E_COUPON 专用取消 CAS：仅允许 E_COUPON + orderStatus=PAID → CANCELLED。
     *
     * @param orderSn      订单编号
     * @param reason       取消原因
     * @param refundMoney  是否退款
     * @return 是否取消成功（含幂等已取消）
     */
    boolean systemCancelECoupon(String orderSn, String reason, Boolean refundMoney);

    /**
     * 通过trade 获取订单列表
     *
     * @param tradeSn 交易编号
     * @return 订单列表
     */
    List<Order> getByTradeSn(String tradeSn);

    /**
     * 发送更新订单状态的信息
     *
     * @param orderMessage 订单传输信息
     */
    void sendUpdateStatusMessage(OrderMessage orderMessage);

    /**
     * 根据订单sn逻辑删除订单
     *
     * @param sn 订单sn
     */
    void deleteOrder(String sn);

    /**
     * 开具发票
     *
     * @param sn 订单sn
     * @return
     */
    Boolean invoice(String sn);

    /**
     * 自动成团订单处理
     *
     * @param groupBuyId     拼团活动id
     * @param parentOrderSn 拼团订单sn
     */
    void agglomerateGroupBuyOrder(String groupBuyId, String parentOrderSn);

    /**
     * 获取待发货订单编号列表
     *
     * @param response      响应
     * @param logisticsName 店铺已选择物流公司列表
     */
    void getBatchDeliverList(HttpServletResponse response, List<String> logisticsName);

    /**
     * 订单批量发货
     *
     * @param files 文件
     */
    void batchDeliver(MultipartFile files);

    /**
     * 获取订单实际支付的总金额
     *
     * @param orderSn 订单sn
     * @return 金额
     */
    Double getPaymentTotal(String orderSn);

    /**
     * 查询订单支付记录
     *
     * @param page         分页
     * @param queryWrapper 查询条件
     * @return 订单支付记录分页
     */
    IPage<PaymentLog> queryPaymentLogs(IPage<PaymentLog> page, Wrapper<PaymentLog> queryWrapper);

    /**
     * 查询订单支付记录（由 service 内部构造查询条件）
     *
     * @param order 查询参数
     * @param searchVO 查询条件
     * @param pageVO 分页参数
     * @return 订单支付记录分页
     */
    IPage<PaymentLog> queryPaymentLogs(Order order, SearchVO searchVO, PageVO pageVO);

    /**
     * 检查是否开始虚拟成团
     *
     * @param groupBuyId   拼团活动id
     * @param requiredNum 成团人数
     * @param fictitious  是否开启成团
     * @return 是否成功
     */
    boolean checkFictitiousOrder(String groupBuyId, Integer requiredNum, Boolean fictitious);

    /**
     * 统一发货（整单 / 拆单 / 无需配送）
     *
     * @param params 发货参数
     * @return 订单
     */
    Order fulfillOrder(OrderFulfillParamsDTO params);

    /**
     * 拆单发货
     *
     * @param partDeliveryParamsDTO 参数
     * @return 订单
     */
    Order partDelivery(PartDeliveryParamsDTO partDeliveryParamsDTO);

    /**
     * 卖家订单备注
     *
     * @param orderSn 订单编号
     * @param sellerRemark  卖家订单备注
     * @return 订单
     */
    Order updateSellerRemark(String orderSn, String sellerRemark);

    /**
     * 直播订单统计
     * @param liveRoomVO 直播房间VO
     */
    void countLiveOrderData(@RequestBody LiveRoomVO liveRoomVO);
}
