package cn.breeze.modules.procurement.repository;

import cn.breeze.modules.procurement.entity.dos.ProcurementInbound;
import cn.breeze.modules.procurement.mapper.ProcurementInboundMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 采购入库单数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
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
    /**
     * 新增入库单。
     *
     * @param inbound 入库单
     * @return 是否成功
     */
    public boolean insert(ProcurementInbound inbound) {
        return procurementInboundMapper.insert(inbound) > 0;
    }

    /**
     * 按主键更新入库单。
     *
     * @param inbound 入库单
     * @return 是否成功
     */
    public boolean updateById(ProcurementInbound inbound) {
        return procurementInboundMapper.updateById(inbound) > 0;
    }

    /**
     * 按主键查询入库单。
     *
     * @param id 主键
     * @return 入库单（不存在时为空）
     */
    public java.util.Optional<ProcurementInbound> findById(String id) {
        return java.util.Optional.ofNullable(procurementInboundMapper.selectById(id));
    }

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
