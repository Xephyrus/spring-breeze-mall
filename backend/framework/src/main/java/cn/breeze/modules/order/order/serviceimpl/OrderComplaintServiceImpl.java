package cn.breeze.modules.order.order.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.order.aftersale.entity.enums.ComplaintStatusEnum;
import cn.breeze.modules.order.convert.OrderConvertMapper;
import cn.breeze.modules.order.order.entity.dos.OrderComplaint;
import cn.breeze.modules.order.order.entity.dos.OrderComplaintCommunication;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.dto.OrderComplaintDTO;
import cn.breeze.modules.order.order.entity.enums.OrderComplaintStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.entity.vo.*;
import cn.breeze.modules.order.order.entity.vo.OrderInfoVO;
import cn.breeze.modules.order.order.service.OrderComplaintCommunicationService;
import cn.breeze.modules.order.order.service.OrderComplaintService;
import cn.breeze.modules.order.order.service.OrderItemService;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 交易投诉业务层实现
 *
 * @author paulG
 * @since 2020/12/5
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderComplaintServiceImpl implements OrderComplaintService {

    /**
     * 订单
     */
    private final OrderService orderService;
    /**
     * 订单货物
     */
    private final OrderItemService orderItemService;
    /**
     * 商品规格
     */
    private final GoodsSkuService goodsSkuService;
    /**
     * 交易投诉沟通
     */
    private final OrderComplaintCommunicationService orderComplaintCommunicationService;

    private final cn.breeze.modules.order.order.repository.OrderComplaintRepository orderComplaintRepository;

    @Override
    public int renameStore(String storeId, String storeName) {
        return orderComplaintRepository.renameStore(storeId, storeName);
    }

    /**
     * 分页获取交易投诉信息
     *
     * @param searchParams 查询参数
     * @param pageVO       分页参数
     * @return 交易投诉信息
     */
    @Override
    public IPage<OrderComplaint> getOrderComplainByPage(OrderComplaintSearchParams searchParams, PageVO pageVO) {
        return orderComplaintRepository.pageMatching(PageUtil.initPage(pageVO), searchParams.lambdaQueryWrapper());
    }

    /**
     * 获取交易投诉详情
     *
     * @param id 交易投诉ID
     * @return 交易投诉详情
     */
    @Override
    public OrderComplaintVO getOrderComplainById(String id) {
        OrderComplaint orderComplaint = this.checkOrderComplainExist(id);
        List<OrderComplaintCommunication> list = orderComplaintCommunicationService.listByComplaintId(id);
        OrderComplaintVO orderComplainVO = new OrderComplaintVO(orderComplaint);
        orderComplainVO.setOrderComplaintCommunications(list);
        orderComplainVO.setOrderComplaintImages(orderComplaint.getImages().split(","));
        if (orderComplaint.getAppealImages() != null) {
            orderComplainVO.setAppealImagesList(orderComplaint.getAppealImages().split(","));
        }
        return orderComplainVO;
    }

    /**
     * 获取交易投诉详情
     *
     * @param storeId 店铺id
     * @return 交易投诉详情
     */
    @Override
    public OrderComplaint getOrderComplainByStoreId(String storeId) {
        return orderComplaintRepository.findByStoreId(storeId).orElse(null);
    }

    /**
     * 添加交易投诉
     *
     * @param orderComplaintDTO 交易投诉信息
     * @return 添加结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderComplaint addOrderComplain(OrderComplaintDTO orderComplaintDTO) {

        try {
            AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
            // 查询订单信息
            OrderDetailVO orderDetailVO = orderService.queryDetail(orderComplaintDTO.getOrderSn());
            if (!UserEnums.MANAGER.equals(currentUser.getRole())
                    && !currentUser.getId().equals(orderDetailVO.getOrder().getMemberId())) {
                throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
            }
            OrderInfoVO order = orderDetailVO.getOrder();
            if (order == null) {
                throw new ServiceException(ResultCode.COMPLAINT_ORDER_ITEM_EMPTY_ERROR);
            }
            // 校验订单状态：已取消订单或未付款订单不允许发起投诉
            if (OrderStatusEnum.CANCELLED.name().equals(order.getOrderStatus())
                    || !PayStatusEnum.PAID.name().equals(order.getPayStatus())) {
                throw new ServiceException(ResultCode.COMPLAINT_ORDER_STATUS_ERROR);
            }

            List<OrderItem> orderItems = orderDetailVO.getOrderItems();
            OrderItem orderItem = orderItems.stream()
                    .filter(i -> orderComplaintDTO.getSkuId().equals(i.getSkuId()))
                    .findFirst()
                    .orElse(null);

            if (orderItem == null) {
                throw new ServiceException(ResultCode.COMPLAINT_ORDER_ITEM_EMPTY_ERROR);
            }
            // 校验商品投诉状态：已失效或已取消不允许发起投诉
            if (OrderComplaintStatusEnum.EXPIRED.name().equals(orderItem.getComplainStatus())
                    || OrderComplaintStatusEnum.CANCEL.name().equals(orderItem.getComplainStatus())) {
                throw new ServiceException(ResultCode.COMPLAINT_ORDER_STATUS_ERROR);
            }

            // 新建交易投诉
            OrderComplaint orderComplaint = new OrderComplaint();
            OrderConvertMapper.INSTANCE.applyComplaintDTO(orderComplaintDTO, orderComplaint);

            // 获取商品规格信息
            GoodsSku goodsSku = goodsSkuService.getGoodsSkuByIdFromCache(orderItem.getSkuId());
            if (goodsSku == null) {
                throw new ServiceException(ResultCode.COMPLAINT_SKU_EMPTY_ERROR);
            }
            orderComplaint.setComplainStatus(ComplaintStatusEnum.NEW.name());
            orderComplaint.setGoodsId(goodsSku.getGoodsId());
            orderComplaint.setGoodsName(goodsSku.getGoodsName());
            orderComplaint.setGoodsImage(goodsSku.getThumbnail());
            orderComplaint.setGoodsPrice(goodsSku.getPrice());
            orderComplaint.setNum(orderItem.getNum());

            // 获取订单信息
            orderComplaint.setOrderTime(orderDetailVO.getOrder().getCreateTime());
            orderComplaint.setOrderPrice(
                    orderDetailVO.getOrder().getPriceDetailDTO().getBillPrice());
            orderComplaint.setNum(orderDetailVO.getOrder().getGoodsNum());
            orderComplaint.setFreightPrice(
                    orderDetailVO.getOrder().getPriceDetailDTO().getFreightPrice());
            orderComplaint.setLogisticsNo(orderDetailVO.getOrder().getLogisticsNo());
            orderComplaint.setConsigneeMobile(orderDetailVO.getOrder().getConsigneeMobile());
            orderComplaint.setConsigneeAddressPath(orderDetailVO.getOrder().getConsigneeAddressPath());
            orderComplaint.setConsigneeName(orderDetailVO.getOrder().getConsigneeName());

            // 获取商家信息
            orderComplaint.setStoreId(orderDetailVO.getOrder().getStoreId());
            orderComplaint.setStoreName(orderDetailVO.getOrder().getStoreName());

            orderComplaint.setMemberId(currentUser.getId());
            orderComplaint.setMemberName(currentUser.getUsername());
            // 保存订单投诉
            orderComplaintRepository.insert(orderComplaint);

            // 更新订单投诉状态
            orderItemService.updateOrderItemsComplainStatus(
                    orderComplaint.getOrderSn(),
                    orderComplaint.getSkuId(),
                    orderComplaint.getId(),
                    OrderComplaintStatusEnum.APPLYING);
            return orderComplaint;
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("订单投诉异常：", e);
            throw new ServiceException(ResultCode.COMPLAINT_ERROR);
        }
    }

    /**
     * 更新交易投诉
     *
     * @param orderComplainVO 交易投诉信息
     * @return 更新结果
     */
    @Override
    public boolean updateOrderComplain(OrderComplaintVO orderComplainVO) {
        OperationalJudgment.judgment(
                this.checkOrderComplainExist(orderComplainVO.getId()), o -> o.getMemberId(), o -> o.getStoreId());
        return orderComplaintRepository.updateById(OrderConvertMapper.INSTANCE.toComplaint(orderComplainVO));
    }

    /**
     * 修改交易投诉状态
     *
     * @param operationParam 操作参数
     * @return 修改的交易投诉
     */
    @Override
    public OrderComplaint updateOrderComplainByStatus(OrderComplaintOperationParams operationParam) {
        OrderComplaint orderComplaint = OperationalJudgment.judgment(
                this.checkOrderComplainExist(operationParam.getComplainId()),
                o -> o.getMemberId(),
                o -> o.getStoreId());
        this.checkOperationParams(operationParam, orderComplaint);
        orderComplaint.setComplainStatus(operationParam.getComplainStatus());
        orderComplaintRepository.updateById(orderComplaint);
        return orderComplaint;
    }

    @Override
    public long waitComplainNum() {
        QueryWrapper<OrderComplaint> queryWrapper = Wrappers.query();
        queryWrapper.ne("complain_status", ComplaintStatusEnum.COMPLETE.name());
        queryWrapper.eq(
                Strings.equals(UserContext.getCurrentUser().getRole().name(), UserEnums.STORE.name()),
                "store_id",
                UserContext.getCurrentUser().getStoreId());
        return orderComplaintRepository.countMatching(queryWrapper);
    }

    @Override
    public boolean cancel(String id) {
        OrderComplaint orderComplaint = OperationalJudgment.judgment(
                orderComplaintRepository.findById(id).orElse(null), o -> o.getMemberId(), o -> o.getStoreId());
        // 如果以及仲裁，则不可以进行申诉取消
        if (orderComplaint.getComplainStatus().equals(ComplaintStatusEnum.COMPLETE.name())) {
            throw new ServiceException(ResultCode.COMPLAINT_CANCEL_ERROR);
        }
        LambdaUpdateWrapper<OrderComplaint> lambdaUpdateWrapper = Wrappers.lambdaUpdate();
        lambdaUpdateWrapper.eq(OrderComplaint::getId, id);
        lambdaUpdateWrapper.set(OrderComplaint::getComplainStatus, ComplaintStatusEnum.CANCEL.name());
        return orderComplaintRepository.updateMatching(null, lambdaUpdateWrapper);
    }

    @Override
    public boolean appeal(StoreAppealVO storeAppealVO) {
        // 获取投诉信息
        OrderComplaint orderComplaint = OperationalJudgment.judgment(
                this.checkOrderComplainExist(storeAppealVO.getOrderComplaintId()),
                o -> o.getMemberId(),
                o -> o.getStoreId());
        orderComplaint.setAppealContent(storeAppealVO.getAppealContent());
        orderComplaint.setAppealImages(storeAppealVO.getAppealImages());
        orderComplaint.setAppealTime(new Date());
        orderComplaint.setComplainStatus(ComplaintStatusEnum.WAIT_ARBITRATION.name());
        orderComplaintRepository.updateById(orderComplaint);
        return true;
    }

    private OrderComplaint checkOrderComplainExist(String id) {
        OrderComplaint orderComplaint = orderComplaintRepository.findById(id).orElse(null);
        if (orderComplaint == null) {
            throw new ServiceException(ResultCode.COMPLAINT_NOT_EXIT);
        }
        return orderComplaint;
    }

    private void checkOperationParams(OrderComplaintOperationParams operationParam, OrderComplaint orderComplaint) {
        ComplaintStatusEnum complaintStatusEnum = ComplaintStatusEnum.valueOf(operationParam.getComplainStatus());
        if (complaintStatusEnum == ComplaintStatusEnum.COMPLETE) {
            if (Strings.isEmpty(operationParam.getArbitrationResult())) {
                throw new ServiceException(ResultCode.COMPLAINT_ARBITRATION_RESULT_ERROR);
            }
            orderComplaint.setArbitrationResult(operationParam.getArbitrationResult());
        }
    }
}
