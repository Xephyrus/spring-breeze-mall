package cn.breeze.modules.procurement.repository;

import cn.breeze.common.utils.Strings;
import cn.breeze.modules.procurement.entity.dos.ProcurementOrder;
import cn.breeze.modules.procurement.entity.params.ProcurementOrderSearchParams;
import cn.breeze.modules.procurement.mapper.ProcurementOrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 采购单数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}：
 * 查询条件在本类内组装，业务层只传「店铺 + 搜索条件 + 商品名命中的采购单 id」。
 *
 * <p>门店范围（`store_id`）由调用方从登录上下文取好再传进来——Repository 不读
 * {@code UserContext}，这样它才能在定时任务、后台脚本里复用。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class ProcurementOrderRepository {

    private final ProcurementOrderMapper procurementOrderMapper;

    /**
     * 新增采购单。
     *
     * @param order 采购单
     * @return 是否成功
     */
    public boolean insert(ProcurementOrder order) {
        return procurementOrderMapper.insert(order) > 0;
    }

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 采购单（不存在时为空）
     */
    public Optional<ProcurementOrder> findById(String id) {
        return Optional.ofNullable(procurementOrderMapper.selectById(id));
    }

    /**
     * 按主键更新。
     *
     * @param order 采购单
     * @return 是否成功
     */
    public boolean updateById(ProcurementOrder order) {
        return procurementOrderMapper.updateById(order) > 0;
    }

    /**
     * 分页查询（创建时间倒序）。
     *
     * @param page           分页参数
     * @param storeId        门店 ID，为空表示不限制（平台端）
     * @param params         搜索条件
     * @param goodsOrderIds  商品名命中的采购单 ID；为空集合表示「没有命中，结果应为空」
     * @return 分页结果
     */
    public IPage<ProcurementOrder> page(
            IPage<ProcurementOrder> page,
            String storeId,
            ProcurementOrderSearchParams params,
            List<String> goodsOrderIds) {
        QueryWrapper<ProcurementOrder> wrapper = buildQueryWrapper(storeId, params, true, goodsOrderIds);
        wrapper.orderByDesc("create_time");
        return procurementOrderMapper.selectPage(page, wrapper);
    }

    /**
     * 按状态分组统计数量。
     *
     * @param storeId       门店 ID，为空表示不限制（平台端）
     * @param params        搜索条件
     * @param goodsOrderIds 商品名命中的采购单 ID
     * @return 每个状态的数量
     */
    public List<Map<String, Object>> countGroupByStatus(
            String storeId, ProcurementOrderSearchParams params, List<String> goodsOrderIds) {
        QueryWrapper<ProcurementOrder> wrapper = buildQueryWrapper(storeId, params, false, goodsOrderIds);
        wrapper.select("status", "COUNT(1) AS cnt");
        wrapper.groupBy("status");
        return procurementOrderMapper.selectMaps(wrapper);
    }

    /**
     * 组装查询条件。
     *
     * @param storeId       门店 ID
     * @param params        搜索条件
     * @param includeStatus 是否按状态过滤（统计时不能过滤，否则只会剩一个状态）
     * @param goodsOrderIds 商品名命中的采购单 ID
     * @return 查询条件
     */
    private QueryWrapper<ProcurementOrder> buildQueryWrapper(
            String storeId, ProcurementOrderSearchParams params, boolean includeStatus, List<String> goodsOrderIds) {
        QueryWrapper<ProcurementOrder> wrapper = Wrappers.query();
        if (Strings.isNotEmpty(storeId)) {
            wrapper.eq("store_id", storeId);
        }
        if (Strings.isNotEmpty(params.getOrderSn())) {
            wrapper.eq("order_sn", params.getOrderSn());
        }
        if (includeStatus && Strings.isNotEmpty(params.getStatus())) {
            wrapper.eq("status", params.getStatus());
        }
        if (params.getStartCreateTime() != null) {
            wrapper.ge("create_time", params.getStartCreateTime());
        }
        if (params.getEndCreateTime() != null) {
            wrapper.le("create_time", params.getEndCreateTime());
        }
        if (params.getStartAuditTime() != null) {
            wrapper.ge("audit_time", params.getStartAuditTime());
        }
        if (params.getEndAuditTime() != null) {
            wrapper.le("audit_time", params.getEndAuditTime());
        }
        if (Strings.isNotEmpty(params.getGoodsName())) {
            if (goodsOrderIds != null && !goodsOrderIds.isEmpty()) {
                wrapper.in("id", goodsOrderIds);
            } else {
                // 商品名没有命中任何采购单：必须返回空结果，不能退化成「不加条件」
                wrapper.eq("id", "0");
            }
        }
        return wrapper;
    }
}
