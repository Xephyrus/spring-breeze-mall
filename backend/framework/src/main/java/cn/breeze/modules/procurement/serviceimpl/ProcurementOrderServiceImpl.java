package cn.breeze.modules.procurement.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.CurrencyUtil;
import cn.breeze.common.utils.SnowFlake;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.procurement.convert.ProcurementConvertMapper;
import cn.breeze.modules.procurement.entity.dos.ProcurementOrder;
import cn.breeze.modules.procurement.entity.dos.ProcurementOrderItem;
import cn.breeze.modules.procurement.entity.dto.AuditActionDTO;
import cn.breeze.modules.procurement.entity.dto.ProcurementOrderCreateDTO;
import cn.breeze.modules.procurement.entity.enums.ProcurementStatusEnum;
import cn.breeze.modules.procurement.entity.params.ProcurementOrderSearchParams;
import cn.breeze.modules.procurement.entity.vos.ProcurementOrderVO;
import cn.breeze.modules.procurement.repository.ProcurementOrderItemRepository;
import cn.breeze.modules.procurement.repository.ProcurementOrderRepository;
import cn.breeze.modules.procurement.service.ProcurementOrderItemService;
import cn.breeze.modules.procurement.service.ProcurementOrderService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 采购单业务实现
 * 实现采购单的创建、提交、审核、关闭、详情与分页查询
 * @author Bulbasaur
 * @since 2025-12-18
 */
@Service
@RequiredArgsConstructor
public class ProcurementOrderServiceImpl implements ProcurementOrderService {

    private final ProcurementOrderItemService orderItemService;

    private final ProcurementOrderItemRepository procurementOrderItemRepository;

    private final ProcurementOrderRepository procurementOrderRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProcurementOrderVO create(ProcurementOrderCreateDTO dto) {
        AuthUser user = UserContext.getCurrentUser();
        if (user == null || user.getStoreId() == null) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        if (Strings.isEmpty(dto.getStockReasonId())) {
            throw new ServiceException(ResultCode.PARAMS_ERROR);
        }
        ProcurementOrder order = new ProcurementOrder();
        order.setOrderSn(SnowFlake.createStr("PO"));
        order.setStoreId(user.getStoreId());
        order.setStoreName(user.getStoreName());
        order.setMakerId(user.getClerkId());
        order.setMakerName(user.getUsername());
        order.setRemark(dto.getRemark());
        order.setStockReasonId(dto.getStockReasonId());
        order.setStatus(ProcurementStatusEnum.DRAFT.name());

        List<ProcurementOrderItem> items = new ArrayList<>();
        int totalQuantity = 0;
        double totalAmount = 0d;
        for (ProcurementOrderCreateDTO.Item i : dto.getItems()) {
            ProcurementOrderItem item = new ProcurementOrderItem();
            item.setGoodsId(i.getGoodsId());
            item.setSkuId(i.getSkuId());
            item.setGoodsName(i.getGoodsName());
            item.setRetailPrice(i.getRetailPrice());
            item.setQuantity(i.getQuantity());
            item.setTaxRate(i.getTaxRate());
            item.setUnitPriceWithTax(i.getUnitPriceWithTax());
            double unitWithoutTax = CurrencyUtil.div(i.getUnitPriceWithTax(), (1 + i.getTaxRate() / 100.0));
            item.setUnitPriceWithoutTax(unitWithoutTax);
            double subtotalWithTax = CurrencyUtil.mul(i.getUnitPriceWithTax(), i.getQuantity());
            double subtotalWithoutTax = CurrencyUtil.mul(unitWithoutTax, i.getQuantity());
            item.setSubtotalWithTax(subtotalWithTax);
            item.setSubtotalWithoutTax(subtotalWithoutTax);
            item.setReceivedQuantity(0);
            items.add(item);
            totalQuantity += i.getQuantity();
            totalAmount = CurrencyUtil.add(totalAmount, subtotalWithTax);
        }
        order.setTotalQuantity(totalQuantity);
        order.setTotalAmount(totalAmount);

        procurementOrderRepository.insert(order);
        orderItemService.saveItems(order.getId(), items);

        ProcurementOrderVO vo = new ProcurementOrderVO();
        ProcurementConvertMapper.INSTANCE.copyProcurementOrder(order, vo);
        vo.setItems(
                items.stream().peek(x -> x.setProcurementOrderId(order.getId())).collect(Collectors.toList()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submit(String id) {
        ProcurementOrder order = getById(id);
        if (order == null) {
            throw new ServiceException(ResultCode.PARAMS_ERROR);
        }
        checkStoreOwner(order);
        if (!ProcurementStatusEnum.DRAFT.name().equals(order.getStatus())) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        order.setStatus(ProcurementStatusEnum.SUBMITTED.name());
        return procurementOrderRepository.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean audit(String id, AuditActionDTO action) {
        ProcurementOrder order = getById(id);
        if (order == null) {
            throw new ServiceException(ResultCode.PARAMS_ERROR);
        }
        AuthUser user = checkStoreOwner(order);
        if (!ProcurementStatusEnum.SUBMITTED.name().equals(order.getStatus())) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        order.setAuditTime(new Date());
        order.setAuditorId(user.getClerkId());
        order.setAuditorName(user.getUsername());
        if (Boolean.TRUE.equals(action.getPass())) {
            order.setStatus(ProcurementStatusEnum.PENDING_INBOUND.name());
        } else {
            order.setStatus(ProcurementStatusEnum.REJECTED.name());
        }
        if (Strings.isNotEmpty(action.getRemark())) {
            order.setRemark(action.getRemark());
        }
        return procurementOrderRepository.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean close(String id) {
        ProcurementOrder order = getById(id);
        if (order == null) {
            throw new ServiceException(ResultCode.PARAMS_ERROR);
        }
        checkStoreOwner(order);
        if (ProcurementStatusEnum.COMPLETED.name().equals(order.getStatus())
                || ProcurementStatusEnum.CLOSED.name().equals(order.getStatus())) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        order.setStatus(ProcurementStatusEnum.CLOSED.name());
        return procurementOrderRepository.updateById(order);
    }

    @Override
    public ProcurementOrderVO getDetail(String id) {
        ProcurementOrder order = getById(id);
        if (order == null) {
            throw new ServiceException(ResultCode.PARAMS_ERROR);
        }
        checkStoreOwner(order);
        ProcurementOrderVO vo = new ProcurementOrderVO();
        ProcurementConvertMapper.INSTANCE.copyProcurementOrder(order, vo);
        List<ProcurementOrderItem> items = procurementOrderItemRepository.listByOrderId(id);
        vo.setItems(items);
        return vo;
    }

    /**
     * 校验当前登录店员对采购单的门店归属，防止跨门店越权操作
     */
    private AuthUser checkStoreOwner(ProcurementOrder order) {
        AuthUser user = UserContext.getCurrentUser();
        if (user == null || user.getStoreId() == null) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        if (!user.getStoreId().equals(order.getStoreId())) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        return user;
    }

    @Override
    public IPage<ProcurementOrder> page(ProcurementOrderSearchParams params) {
        return procurementOrderRepository.page(
                PageUtil.initPage(params), currentStoreId(), params, resolveGoodsOrderIds(params));
    }

    @Override
    public Map<String, Long> statusCount(ProcurementOrderSearchParams params) {
        List<Map<String, Object>> rows =
                procurementOrderRepository.countGroupByStatus(currentStoreId(), params, resolveGoodsOrderIds(params));
        Map<String, Long> result = new HashMap<>();
        for (Map<String, Object> row : rows) {
            Object status = row.get("status");
            Object cnt = row.get("cnt");
            if (status != null && cnt != null) {
                result.put(status.toString(), ((Number) cnt).longValue());
            }
        }
        return result;
    }

    @Override
    public ProcurementOrder getById(String id) {
        return procurementOrderRepository.findById(id).orElse(null);
    }

    @Override
    public boolean updateById(ProcurementOrder order) {
        return procurementOrderRepository.updateById(order);
    }

    /**
     * 当前登录店员的门店 ID；平台端没有门店时返回 null（不限制范围）。
     *
     * @return 门店 ID
     */
    private String currentStoreId() {
        AuthUser user = UserContext.getCurrentUser();
        return user == null ? null : user.getStoreId();
    }

    /**
     * 商品名筛选落到明细表：先查出命中的采购单 ID 再回主表过滤。
     *
     * @param params 搜索条件
     * @return 命中的采购单 ID；未按商品名筛选时返回 null
     */
    private List<String> resolveGoodsOrderIds(ProcurementOrderSearchParams params) {
        if (Strings.isEmpty(params.getGoodsName())) {
            return null;
        }
        return orderItemService.listByGoodsName(params.getGoodsName()).stream()
                .map(ProcurementOrderItem::getProcurementOrderId)
                .distinct()
                .collect(Collectors.toList());
    }
}
