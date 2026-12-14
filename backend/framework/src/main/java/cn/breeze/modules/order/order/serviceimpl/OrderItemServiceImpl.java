package cn.breeze.modules.order.order.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.dto.OrderItemOperationDTO;
import cn.breeze.modules.order.order.entity.enums.CommentStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderComplaintStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderItemAfterSaleStatusEnum;
import cn.breeze.modules.order.order.entity.vo.OrderSimpleVO;
import cn.breeze.modules.order.order.repository.OrderItemRepository;
import cn.breeze.modules.order.order.service.OrderItemService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 子订单业务层实现
 *
 * @author Chopper
 * @since 2020/11/17 7:38 下午
 */
@Service
@RequiredArgsConstructor
public class OrderItemServiceImpl implements OrderItemService {

    private final OrderItemRepository orderItemRepository;

    @Override
    public boolean updateBatchById(java.util.List<OrderItem> orderItems) {
        return orderItemRepository.updateBatch(orderItems);
    }

    @Override
    public boolean saveBatch(java.util.List<OrderItem> orderItems) {
        return orderItemRepository.saveBatch(orderItems);
    }

    @Override
    public java.util.List<OrderItem> listNotRefundedBetween(java.util.Date start, java.util.Date end) {
        return orderItemRepository.listNotAllRefundedBetween(start, end);
    }

    @Override
    public int resetAfterVerification(String orderSn) {
        return orderItemRepository.resetAfterVerification(orderSn);
    }

    @Override
    public int markComplainExpired(java.util.Collection<String> orderItemIds) {
        return orderItemRepository.markComplainExpired(orderItemIds);
    }

    @Override
    public java.util.List<OrderItem> listPaidNotRefunded(java.util.Date start, java.util.Date end, String storeId) {
        return orderItemRepository.listPaidNotRefunded(start, end, storeId);
    }

    @Override
    public java.util.List<OrderItem> listByOrderSns(java.util.Collection<String> orderSns) {
        return orderItemRepository.listByOrderSns(orderSns);
    }

    @Override
    public void updateCommentStatus(String orderItemSn, CommentStatusEnum commentStatusEnum) {
        orderItemRepository.updateCommentStatusBySn(orderItemSn, commentStatusEnum.name());
    }

    @Override
    public boolean markCommentFinished(String orderItemSn) {
        return orderItemRepository.transitionCommentStatus(
                        orderItemSn, CommentStatusEnum.UNFINISHED.name(), CommentStatusEnum.FINISHED.name())
                > 0;
    }

    @Override
    public void updateAfterSaleStatus(String orderItemSn, OrderItemAfterSaleStatusEnum orderItemAfterSaleStatusEnum) {
        orderItemRepository.updateAfterSaleStatusBySn(orderItemSn, orderItemAfterSaleStatusEnum.name());
    }

    @Override
    public void updateByAfterSale(OrderItem orderItem) {
        orderItemRepository.updateRefundBySn(orderItem.getSn(), orderItem.getIsRefund(), orderItem.getRefundPrice());
    }

    /**
     * 更新订单可投诉状态
     *
     * @param orderSn            订单sn
     * @param skuId              商品skuId
     * @param complainId         订单交易投诉ID
     * @param complainStatusEnum 修改状态
     */
    @Override
    public void updateOrderItemsComplainStatus(
            String orderSn, String skuId, String complainId, OrderComplaintStatusEnum complainStatusEnum) {
        OrderItem orderItem =
                orderItemRepository.findByOrderSnAndSku(orderSn, skuId).orElse(null);
        if (orderItem == null) {
            throw new ServiceException(ResultCode.ORDER_ITEM_NOT_EXIST);
        }
        orderItem.setComplainId(complainId);
        orderItem.setComplainStatus(complainStatusEnum.name());
        orderItemRepository.updateById(orderItem);
    }

    @Override
    public OrderItem getBySn(String sn) {
        return orderItemRepository.findBySn(sn).orElse(null);
    }

    @Override
    public List<OrderItem> getByOrderSn(String orderSn) {
        return orderItemRepository.listByOrderSn(orderSn);
    }

    @Override
    public OrderItem getByOrderSnAndSkuId(String orderSn, String skuId) {
        return orderItemRepository.findByOrderSnAndSku(orderSn, skuId).orElse(null);
    }

    @Override
    public List<OrderItem> waitOperationOrderItem(OrderItemOperationDTO dto) {
        QueryWrapper<OrderSimpleVO> queryWrapper = new QueryWrapper<>();
        queryWrapper.le("o.complete_time", dto.getReceiveTime());
        queryWrapper.eq(Strings.isNotEmpty(dto.getCommentStatus()), "oi.comment_status", dto.getCommentStatus());
        queryWrapper.eq(Strings.isNotEmpty(dto.getAfterSaleStatus()), "oi.after_sale_status", dto.getAfterSaleStatus());
        queryWrapper.eq(Strings.isNotEmpty(dto.getComplainStatus()), "oi.complain_status", dto.getComplainStatus());
        return orderItemRepository.listWaitOperation(queryWrapper);
    }

    @Override
    public void expiredAfterSaleStatus(Date expiredTime) {
        // 更新订单项售后状态
        orderItemRepository.expireAfterSaleStatus(expiredTime);
        // 更新订单项售后状态执行
        orderItemRepository.expireAfterSaleStatusByAfterSale(expiredTime);
    }
}
