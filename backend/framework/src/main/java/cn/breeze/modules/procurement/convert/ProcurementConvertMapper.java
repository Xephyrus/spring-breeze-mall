package cn.breeze.modules.procurement.convert;

import cn.breeze.modules.procurement.entity.dos.DamageReport;
import cn.breeze.modules.procurement.entity.dos.DamageReportItem;
import cn.breeze.modules.procurement.entity.dos.InventoryCount;
import cn.breeze.modules.procurement.entity.dos.InventoryCountItem;
import cn.breeze.modules.procurement.entity.dos.ProcurementInbound;
import cn.breeze.modules.procurement.entity.dos.ProcurementInboundItem;
import cn.breeze.modules.procurement.entity.dos.ProcurementOrder;
import cn.breeze.modules.procurement.entity.dos.StockReason;
import cn.breeze.modules.procurement.entity.vos.DamageReportItemVO;
import cn.breeze.modules.procurement.entity.vos.DamageReportVO;
import cn.breeze.modules.procurement.entity.vos.InventoryCountItemVO;
import cn.breeze.modules.procurement.entity.vos.InventoryCountVO;
import cn.breeze.modules.procurement.entity.vos.ProcurementInboundItemVO;
import cn.breeze.modules.procurement.entity.vos.ProcurementInboundVO;
import cn.breeze.modules.procurement.entity.vos.ProcurementOrderVO;
import cn.breeze.modules.procurement.entity.vos.StockReasonVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 采购域转换
 *
 * <p>替代原 {@code BeanUtil/BeanUtils.copyProperties} 反射拷贝。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProcurementConvertMapper {

    /** 静态实例 */
    ProcurementConvertMapper INSTANCE = Mappers.getMapper(ProcurementConvertMapper.class);

    /**
     * 采购单 → 采购单视图。
     *
     * @param order  采购单
     * @param target 目标视图
     */
    void copyProcurementOrder(ProcurementOrder order, @MappingTarget ProcurementOrderVO target);
    /**
     * 报损单实体 → 视图。
     *
     * @param entity 报损单
     * @return 报损单视图
     */
    DamageReportVO toDamageReportVO(DamageReport entity);

    /**
     * 报损单明细实体 → 视图。
     *
     * @param entity 明细
     * @return 明细视图
     */
    DamageReportItemVO toDamageReportItemVO(DamageReportItem entity);
    /**
     * 采购入库单 → 视图。
     *
     * @param entity 入库单
     * @return 入库单视图
     */
    ProcurementInboundVO toProcurementInboundVO(ProcurementInbound entity);

    /**
     * 入库单明细 → 视图。
     *
     * @param entity 明细
     * @return 明细视图
     */
    ProcurementInboundItemVO toProcurementInboundItemVO(ProcurementInboundItem entity);

    /**
     * 盘点单 → 视图。
     *
     * @param entity 盘点单
     * @return 盘点单视图
     */
    InventoryCountVO toInventoryCountVO(InventoryCount entity);

    /**
     * 盘点单明细 → 视图。
     *
     * @param entity 明细
     * @return 明细视图
     */
    InventoryCountItemVO toInventoryCountItemVO(InventoryCountItem entity);
    /**
     * 库存原因 → 视图。
     *
     * @param reason 库存原因
     * @return 视图
     */
    StockReasonVO toStockReasonVO(StockReason reason);
    /**
     * 采购单实体 → 视图。
     *
     * @param order 采购单
     * @return 视图
     */
    ProcurementOrderVO toProcurementOrderVO(ProcurementOrder order);
}
