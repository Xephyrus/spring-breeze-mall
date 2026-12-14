package cn.breeze.modules.order.aftersale.repository;

import cn.breeze.modules.order.aftersale.entity.dos.AfterSaleReason;
import cn.breeze.modules.order.aftersale.mapper.AfterSaleReasonMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 售后原因数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class AfterSaleReasonRepository {

    private final AfterSaleReasonMapper afterSaleReasonMapper;

    /**
     * 查某售后类型的全部原因（买家端下拉）。
     *
     * @param serviceType 售后类型
     * @return 原因列表
     */
    public List<AfterSaleReason> listByServiceType(String serviceType) {
        return afterSaleReasonMapper.selectList(
                new LambdaQueryWrapper<AfterSaleReason>().eq(AfterSaleReason::getServiceType, serviceType));
    }

    /**
     * 按售后类型分页（管理端）。
     *
     * @param page        分页参数
     * @param serviceType 售后类型
     * @return 分页结果
     */
    public IPage<AfterSaleReason> pageByServiceType(IPage<AfterSaleReason> page, String serviceType) {
        return afterSaleReasonMapper.selectPage(
                page, new LambdaQueryWrapper<AfterSaleReason>().eq(AfterSaleReason::getServiceType, serviceType));
    }

    /**
     * 改原因文案与售后类型（只更新这两个字段，不整实体覆盖）。
     *
     * @param id          原因主键
     * @param reason      原因文案
     * @param serviceType 售后类型
     * @return 影响行数
     */
    public int updateReason(String id, String reason, String serviceType) {
        return afterSaleReasonMapper.update(
                null,
                new LambdaUpdateWrapper<AfterSaleReason>()
                        .eq(AfterSaleReason::getId, id)
                        .set(AfterSaleReason::getReason, reason)
                        .set(AfterSaleReason::getServiceType, serviceType));
    }

    /**
     * 按主键删除售后原因。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return afterSaleReasonMapper.deleteById(id) > 0;
    }

    /**
     * 按主键查询售后原因。
     *
     * @param id 主键
     * @return 售后原因（不存在时为空）
     */
    public java.util.Optional<AfterSaleReason> findById(String id) {
        return java.util.Optional.ofNullable(afterSaleReasonMapper.selectById(id));
    }

    /**
     * 新增售后原因。
     *
     * @param entity 售后原因
     * @return 是否成功
     */
    public boolean insert(AfterSaleReason entity) {
        return afterSaleReasonMapper.insert(entity) > 0;
    }
}
