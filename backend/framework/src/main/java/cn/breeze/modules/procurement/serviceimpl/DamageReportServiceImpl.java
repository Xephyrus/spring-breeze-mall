package cn.breeze.modules.procurement.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.Numbers;
import cn.breeze.common.utils.SnowFlake;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.entity.dto.GoodsSkuStockDTO;
import cn.breeze.modules.goods.entity.enums.GoodsStockTypeEnum;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.procurement.entity.dos.DamageReport;
import cn.breeze.modules.procurement.entity.dos.DamageReportItem;
import cn.breeze.modules.procurement.entity.dto.DamageReportCreateDTO;
import cn.breeze.modules.procurement.entity.dto.DamageReportItemDTO;
import cn.breeze.modules.procurement.entity.enums.DamageReportStatusEnum;
import cn.breeze.modules.procurement.repository.DamageReportRepository;
import cn.breeze.modules.procurement.service.DamageReportItemService;
import cn.breeze.modules.procurement.service.DamageReportService;
import cn.breeze.modules.stock.entity.dto.StockFlowContext;
import cn.breeze.modules.stock.entity.enums.StockFlowTypeEnum;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 报损单业务实现
 * 实现报损单生命周期操作及库存扣减
 * @author Bulbasaur
 * @since 2025-12-18
 */
@Service
@RequiredArgsConstructor
public class DamageReportServiceImpl implements DamageReportService {

    private final DamageReportItemService damageReportItemService;
    private final GoodsSkuService goodsSkuService;

    private final DamageReportRepository damageReportRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DamageReport create(DamageReportCreateDTO dto) {
        AuthUser currentUser = UserContext.getCurrentUser();
        if (currentUser == null || Strings.isEmpty(currentUser.getStoreId())) {
            // 原来用 Objects.requireNonNull：未登录时抛 NPE，日志里看不出是权限问题
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        DamageReport report = new DamageReport();
        report.setSn(SnowFlake.createStr("DR"));
        report.setStoreId(currentUser.getStoreId());
        report.setMakerId(currentUser.getClerkId());
        report.setMakerName(currentUser.getUsername());
        report.setStatus(DamageReportStatusEnum.DRAFT.name());
        report.setDamageDate(dto.getDamageDate() != null ? dto.getDamageDate() : new Date());
        report.setDamageReasonId(dto.getDamageReasonId());
        report.setRemark(dto.getRemark());
        report.setEvidence(dto.getEvidence());
        int totalQty = 0;
        double totalAmount = 0D;
        damageReportRepository.insert(report);
        List<DamageReportItem> items = new ArrayList<>();
        if (dto.getItems() != null) {
            for (DamageReportItemDTO it : dto.getItems()) {
                DamageReportItem item = new DamageReportItem();
                item.setReportId(report.getId());
                item.setGoodsId(it.getGoodsId());
                item.setSkuId(it.getSkuId());
                item.setGoodsName(resolveGoodsName(it.getGoodsName(), it.getSkuId()));
                item.setQuantity(it.getQuantity());
                item.setUnitPrice(it.getUnitPrice());
                double amount = Numbers.mul(Numbers.toDouble(it.getUnitPrice()), Numbers.toDouble(it.getQuantity()));
                item.setAmount(amount);
                totalQty += Numbers.toInt(it.getQuantity());
                totalAmount = Numbers.add(totalAmount, amount);
                items.add(item);
            }
            damageReportItemService.saveBatch(items);
        }
        report.setTotalQuantity(totalQty);
        report.setTotalAmount(totalAmount);
        damageReportRepository.updateById(report);
        return report;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DamageReport submit(String id) {
        DamageReport report = OperationalJudgment.judgment(getById(id), o -> null, o -> o.getStoreId());
        if (!DamageReportStatusEnum.DRAFT.name().equals(report.getStatus())) {
            throw new ServiceException(ResultCode.PARAMS_ERROR);
        }
        report.setStatus(DamageReportStatusEnum.SUBMITTED.name());
        damageReportRepository.updateById(report);
        return report;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DamageReport approve(String id) {
        DamageReport report = OperationalJudgment.judgment(getById(id), o -> null, o -> o.getStoreId());
        if (!DamageReportStatusEnum.SUBMITTED.name().equals(report.getStatus())) {
            throw new ServiceException(ResultCode.PARAMS_ERROR);
        }
        fillAuditor(report);
        report.setStatus(DamageReportStatusEnum.APPROVED.name());
        damageReportRepository.updateById(report);
        return report;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DamageReport reject(String id, String remark) {
        DamageReport report = OperationalJudgment.judgment(getById(id), o -> null, o -> o.getStoreId());
        if (!DamageReportStatusEnum.SUBMITTED.name().equals(report.getStatus())) {
            throw new ServiceException(ResultCode.PARAMS_ERROR);
        }
        fillAuditor(report);
        report.setRemark(remark);
        report.setStatus(DamageReportStatusEnum.REJECTED.name());
        damageReportRepository.updateById(report);
        return report;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DamageReport cancel(String id) {
        DamageReport report = OperationalJudgment.judgment(getById(id), o -> null, o -> o.getStoreId());
        if (DamageReportStatusEnum.COMPLETED.name().equals(report.getStatus())) {
            throw new ServiceException(ResultCode.PARAMS_ERROR);
        }
        report.setStatus(DamageReportStatusEnum.CANCELLED.name());
        damageReportRepository.updateById(report);
        return report;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DamageReport complete(String id) {
        DamageReport report = OperationalJudgment.judgment(getById(id), o -> null, o -> o.getStoreId());
        if (!DamageReportStatusEnum.APPROVED.name().equals(report.getStatus())) {
            throw new ServiceException(ResultCode.PARAMS_ERROR);
        }
        deductStock(report.getId());
        report.setStatus(DamageReportStatusEnum.COMPLETED.name());
        damageReportRepository.updateById(report);
        return report;
    }

    /**
     * 按报损明细扣减 SKU 库存
     */
    private void deductStock(String reportId) {
        List<DamageReportItem> items = damageReportItemService.listByReportId(reportId);
        if (items == null || items.isEmpty()) {
            throw new ServiceException(ResultCode.PARAMS_ERROR);
        }
        List<GoodsSkuStockDTO> stockDTOS = new ArrayList<>();
        for (DamageReportItem item : items) {
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new ServiceException(ResultCode.PARAMS_ERROR);
            }
            if (Strings.isEmpty(item.getSkuId())) {
                throw new ServiceException(ResultCode.PARAMS_ERROR);
            }
            Integer currentStock = goodsSkuService.getStock(item.getSkuId());
            if (currentStock == null || currentStock < item.getQuantity()) {
                throw new ServiceException(ResultCode.GOODS_SKU_QUANTITY_NOT_ENOUGH);
            }
            GoodsSku goodsSku = goodsSkuService.getGoodsSkuByIdFromCache(item.getSkuId());
            if (goodsSku == null) {
                throw new ServiceException(ResultCode.GOODS_NOT_EXIST);
            }
            GoodsSkuStockDTO dto = new GoodsSkuStockDTO();
            dto.setGoodsId(Strings.isNotEmpty(item.getGoodsId()) ? item.getGoodsId() : goodsSku.getGoodsId());
            dto.setSkuId(item.getSkuId());
            dto.setQuantity(item.getQuantity());
            dto.setType(GoodsStockTypeEnum.SUB.name());
            stockDTOS.add(dto);
        }
        DamageReport report = getById(reportId);
        String sn = report != null ? report.getSn() : reportId;
        String operator =
                report != null && Strings.isNotEmpty(report.getAuditorName()) ? report.getAuditorName() : "system";
        goodsSkuService.updateStocksByType(
                stockDTOS, StockFlowContext.of(StockFlowTypeEnum.DAMAGE, sn, operator, "商品报损出库"));
    }

    @Override
    public DamageReport getById(String id) {
        return damageReportRepository.findById(id).orElse(null);
    }

    @Override
    public IPage<DamageReport> pageByCondition(
            PageVO pageVO, String storeId, String status, Date startDate, Date endDate) {
        return damageReportRepository.pageByCondition(PageUtil.initPage(pageVO), storeId, status, startDate, endDate);
    }

    @Override
    public Map<String, Long> statusCount(String storeId, Date startDate, Date endDate) {
        List<Map<String, Object>> rows = damageReportRepository.countGroupByStatus(storeId, startDate, endDate);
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

    private String resolveGoodsName(String goodsName, String skuId) {
        if (Strings.isNotEmpty(goodsName)) {
            return goodsName;
        }
        if (Strings.isEmpty(skuId)) {
            return null;
        }
        GoodsSku sku = goodsSkuService.getGoodsSkuByIdFromCache(skuId);
        return sku != null ? sku.getGoodsName() : null;
    }

    private void fillAuditor(DamageReport report) {
        AuthUser user = UserContext.getCurrentUser();
        if (user != null) {
            report.setAuditorId(user.getClerkId());
            report.setAuditorName(user.getUsername());
        }
        report.setAuditTime(new Date());
    }
}
