package cn.lili.modules.procurement.convert;

import cn.lili.modules.procurement.entity.dos.DamageReport;
import cn.lili.modules.procurement.entity.dos.DamageReportItem;
import cn.lili.modules.procurement.entity.dos.ProcurementOrder;
import cn.lili.modules.procurement.entity.vos.DamageReportItemVO;
import cn.lili.modules.procurement.entity.vos.DamageReportVO;
import cn.lili.modules.procurement.entity.vos.ProcurementOrderVO;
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
}
