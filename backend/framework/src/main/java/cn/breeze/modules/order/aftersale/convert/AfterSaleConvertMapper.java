package cn.breeze.modules.order.aftersale.convert;

import cn.breeze.modules.order.aftersale.entity.dos.AfterSale;
import cn.breeze.modules.order.aftersale.entity.dos.AfterSaleLog;
import cn.breeze.modules.order.aftersale.entity.dos.AfterSaleReason;
import cn.breeze.modules.order.aftersale.entity.vo.AfterSaleLogVO;
import cn.breeze.modules.order.aftersale.entity.vo.AfterSaleReasonVO;
import cn.breeze.modules.order.aftersale.entity.vo.AfterSaleVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 售后单转换。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AfterSaleConvertMapper {

    /** 静态实例 */
    AfterSaleConvertMapper INSTANCE = Mappers.getMapper(AfterSaleConvertMapper.class);

    /**
     * 售后单实体 → 售后单视图。
     *
     * @param afterSale 售后单
     * @return 售后单视图
     */
    AfterSaleVO toVO(AfterSale afterSale);
    /**
     * 售后原因实体 → 视图。
     *
     * @param reason 售后原因
     * @return 售后原因视图
     */
    AfterSaleReasonVO toAfterSaleReasonVO(AfterSaleReason reason);
    /**
     * 售后日志 → 视图。
     *
     * @param log 日志
     * @return 视图
     */
    AfterSaleLogVO toAfterSaleLogVO(AfterSaleLog log);
}
