package cn.lili.modules.procurement.repository;

import cn.lili.modules.procurement.entity.dos.ProcurementInbound;
import cn.lili.modules.procurement.mapper.ProcurementInboundMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 采购入库单数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class ProcurementInboundRepository {

    private final ProcurementInboundMapper procurementInboundMapper;

    /**
     * 入库单分页，创建时间倒序；条件均可为空。
     *
     * @param page              分页参数
     * @param storeId           店铺主键，可为空（平台端看全部）
     * @param inboundSn         入库单号，可为空
     * @param procurementOrderId 采购单主键，可为空
     * @return 分页结果
     */
    public IPage<ProcurementInbound> pageByCondition(
            IPage<ProcurementInbound> page, String storeId, String inboundSn, String procurementOrderId) {
        return procurementInboundMapper.selectPage(
                page,
                new LambdaQueryWrapper<ProcurementInbound>()
                        .eq(storeId != null && !storeId.isBlank(), ProcurementInbound::getStoreId, storeId)
                        .eq(inboundSn != null && !inboundSn.isBlank(), ProcurementInbound::getInboundSn, inboundSn)
                        .eq(
                                procurementOrderId != null && !procurementOrderId.isBlank(),
                                ProcurementInbound::getProcurementOrderId,
                                procurementOrderId)
                        .orderByDesc(ProcurementInbound::getCreateTime));
    }
}
