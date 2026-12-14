package cn.breeze.modules.procurement.repository;

import cn.breeze.modules.procurement.entity.dos.DamageReport;
import cn.breeze.modules.procurement.entity.dos.DamageReportItem;
import cn.breeze.modules.procurement.mapper.DamageReportItemMapper;
import cn.breeze.modules.procurement.mapper.DamageReportMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Date;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 报损单与其明细的数据访问。
 *
 * <p>报损单的列表与状态统计共用同一组筛选条件，所以条件构造抽成一个私有方法；
 * 状态统计**不带状态条件**（否则每种状态只会统计到自己）。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class DamageReportRepository {

    private final DamageReportMapper damageReportMapper;
    private final DamageReportItemMapper damageReportItemMapper;

    /**
     * 报损单分页，创建时间倒序。
     *
     * @param page      分页参数
     * @param storeId   店铺主键，可为空
     * @param status    状态，可为空
     * @param startDate 起始时间，与 endDate 同时非空才生效
     * @param endDate   结束时间
     * @return 分页结果
     */
    public IPage<DamageReport> pageByCondition(
            IPage<DamageReport> page, String storeId, String status, Date startDate, Date endDate) {
        QueryWrapper<DamageReport> wrapper = byCondition(storeId, status, startDate, endDate, true);
        wrapper.orderByDesc("create_time");
        return damageReportMapper.selectPage(page, wrapper);
    }

    /**
     * 按状态分组统计报损单数量（**不带**状态过滤）。
     *
     * @param storeId   店铺主键，可为空
     * @param startDate 起始时间
     * @param endDate   结束时间
     * @return 状态 → 数量
     */
    /**
     * 新增报损单。
     *
     * @param report 报损单
     * @return 是否成功
     */
    public boolean insert(DamageReport report) {
        return damageReportMapper.insert(report) > 0;
    }

    /**
     * 按主键更新报损单。
     *
     * @param report 报损单
     * @return 是否成功
     */
    public boolean updateById(DamageReport report) {
        return damageReportMapper.updateById(report) > 0;
    }

    /**
     * 按主键查询报损单。
     *
     * @param id 主键
     * @return 报损单（不存在时为空）
     */
    public java.util.Optional<DamageReport> findById(String id) {
        return java.util.Optional.ofNullable(damageReportMapper.selectById(id));
    }

    public List<Map<String, Object>> countGroupByStatus(String storeId, Date startDate, Date endDate) {
        QueryWrapper<DamageReport> wrapper = byCondition(storeId, null, startDate, endDate, false);
        wrapper.select("status", "COUNT(1) AS cnt");
        wrapper.groupBy("status");
        return damageReportMapper.selectMaps(wrapper);
    }

    /**
     * 查报损单的明细。
     *
     * @param reportId 报损单主键
     * @return 明细列表
     */
    /**
     * 批量写入报损明细。
     *
     * @param items 明细列表
     * @return 是否全部成功
     */
    public boolean saveItems(List<DamageReportItem> items) {
        if (items == null || items.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (DamageReportItem item : items) {
            inserted += damageReportItemMapper.insert(item);
        }
        return inserted == items.size();
    }

    public List<DamageReportItem> listItemsByReportId(String reportId) {
        return damageReportItemMapper.selectList(
                new LambdaQueryWrapper<DamageReportItem>().eq(DamageReportItem::getReportId, reportId));
    }

    private QueryWrapper<DamageReport> byCondition(
            String storeId, String status, Date startDate, Date endDate, boolean includeStatus) {
        return new QueryWrapper<DamageReport>()
                .eq(storeId != null && !storeId.isEmpty(), "store_id", storeId)
                .eq(includeStatus && status != null && !status.isEmpty(), "status", status)
                .between(startDate != null && endDate != null, "create_time", startDate, endDate);
    }
}
