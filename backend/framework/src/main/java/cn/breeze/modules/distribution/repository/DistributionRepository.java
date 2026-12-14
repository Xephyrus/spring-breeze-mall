package cn.breeze.modules.distribution.repository;

import cn.breeze.modules.distribution.entity.dos.Distribution;
import cn.breeze.modules.distribution.mapper.DistributionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 分销员数据访问。
 *
 * <p>「一个会员最多一条分销员记录」是这张表的不变量，所以按会员查用单数 `find`。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class DistributionRepository {

    private final DistributionMapper distributionMapper;

    /**
     * 按会员查分销员（一个会员最多一条）。
     *
     * @param memberId 会员主键
     * @return 分销员（不存在时为空）
     */
    public Optional<Distribution> findByMemberId(String memberId) {
        return Optional.ofNullable(distributionMapper.selectOne(new LambdaQueryWrapper<Distribution>()
                .eq(Distribution::getMemberId, memberId)
                .last("limit 1")));
    }

    /**
     * 按会员集合查分销员（按上级手机号反查上级分销员时用）。
     *
     * @param memberIds 会员主键集合
     * @return 分销员列表
     */
    public List<Distribution> listByMemberIds(Collection<String> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return List.of();
        }
        return distributionMapper.selectList(
                new LambdaQueryWrapper<Distribution>().in(Distribution::getMemberId, memberIds));
    }
    /**
     * 统计指定状态的分销员数。
     *
     * @param distributionStatus 分销员状态
     * @return 数量
     */
    public long countByStatus(String distributionStatus) {
        return distributionMapper.selectCount(
                new LambdaQueryWrapper<Distribution>().eq(Distribution::getDistributionStatus, distributionStatus));
    }

    /**
     * 统计有上级的分销员数（下级分销员）。
     *
     * @return 数量
     */
    public long countWithParent() {
        return distributionMapper.selectCount(
                new LambdaQueryWrapper<Distribution>().isNotNull(Distribution::getParentDistributionId));
    }

    /**
     * 统计指定状态、且在时间区间内加入的分销员数（今日新增）。
     *
     * @param distributionStatus 分销员状态
     * @param start              起始时间
     * @param end                结束时间
     * @return 数量
     */
    public long countByStatusBetween(String distributionStatus, Date start, Date end) {
        return distributionMapper.selectCount(new LambdaQueryWrapper<Distribution>()
                .eq(Distribution::getDistributionStatus, distributionStatus)
                .between(Distribution::getJoinTime, start, end));
    }

    /**
     * 统计时间区间内加入、且有上级的分销员数（今日新增加盟）。
     *
     * @param start 起始时间
     * @param end   结束时间
     * @return 数量
     */
    public long countWithParentBetween(Date start, Date end) {
        return distributionMapper.selectCount(new LambdaQueryWrapper<Distribution>()
                .isNotNull(Distribution::getParentDistributionId)
                .between(Distribution::getJoinTime, start, end));
    }

    /**
     * 行为数据分页：只看审核通过的分销员，可选单个分销员。
     *
     * @param page           分页参数
     * @param distributionId 分销员主键，null 表示全部
     * @param status         审核通过状态
     * @return 分页结果
     */
    public IPage<Distribution> pageByStatus(IPage<Distribution> page, String status, String distributionId) {
        return distributionMapper.selectPage(
                page,
                new LambdaQueryWrapper<Distribution>()
                        .eq(Distribution::getDistributionStatus, status)
                        .eq(distributionId != null, Distribution::getId, distributionId));
    }

    /**
     * 分页查分销员（条件由查询参数提供）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<Distribution> pageMatching(
            IPage<Distribution> page, com.baomidou.mybatisplus.core.conditions.Wrapper<Distribution> wrapper) {
        return distributionMapper.selectPage(page, wrapper);
    }

    /**
     * 按主键查询分销员。
     *
     * @param id 主键
     * @return 分销员（不存在时为空）
     */
    public Optional<Distribution> findById(String id) {
        return Optional.ofNullable(distributionMapper.selectById(id));
    }

    /**
     * 按主键更新分销员。
     *
     * @param distribution 分销员
     * @return 是否成功
     */
    public boolean updateById(Distribution distribution) {
        return distributionMapper.updateById(distribution) > 0;
    }

    /**
     * 清空上级分销员（后台解绑）。
     *
     * @param id 分销员 ID
     * @return 受影响行数
     */
    public int clearParent(String id) {
        return distributionMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<Distribution>lambdaUpdate()
                        .eq(Distribution::getId, id)
                        .set(Distribution::getParentDistributionId, null));
    }

    /**
     * 冻结佣金：扣可用、加冻结。
     *
     * @param commissionFrozen        冻结金额
     * @param distributionId          分销员 ID
     * @param distributionOrderPrice  订单金额
     */
    public void subRebate(Double commissionFrozen, String distributionId, Double distributionOrderPrice) {
        distributionMapper.subRebate(commissionFrozen, distributionId, distributionOrderPrice);
    }

    /**
     * 解冻佣金：加可用、减冻结。
     *
     * @param rebate                 金额
     * @param distributionId         分销员 ID
     * @param distributionOrderPrice 订单金额
     */
    public void addRebate(Double rebate, String distributionId, Double distributionOrderPrice) {
        distributionMapper.addRebate(rebate, distributionId, distributionOrderPrice);
    }

    /**
     * 增加可提现金额。
     *
     * @param rebate         金额
     * @param distributionId 分销员 ID
     */
    public void addCanRebate(Double rebate, String distributionId) {
        distributionMapper.addCanRebate(rebate, distributionId);
    }

    /**
     * 增加已提现金额。
     *
     * @param rebate         金额
     * @param distributionId 分销员 ID
     */
    public void addCashRebate(Double rebate, String distributionId) {
        distributionMapper.addCashRebate(rebate, distributionId);
    }

    /**
     * 减少已提现金额。
     *
     * @param rebate         金额
     * @param distributionId 分销员 ID
     */
    public void subCashRebate(Double rebate, String distributionId) {
        distributionMapper.subCashRebate(rebate, distributionId);
    }

    /**
     * 批量更新分销员（逐条 updateById）。
     *
     * @param distributions 分销员列表
     * @return 是否全部成功
     */
    public boolean updateBatchById(List<Distribution> distributions) {
        if (distributions == null || distributions.isEmpty()) {
            return true;
        }
        int updated = 0;
        for (Distribution distribution : distributions) {
            updated += distributionMapper.updateById(distribution);
        }
        return updated == distributions.size();
    }

    /**
     * 按主键查询并加行锁（FOR UPDATE，钱包「读-改-写」串行化用）。
     *
     * @param id 主键
     * @return 分销员（不存在时为空）
     */
    public Optional<Distribution> findByIdForUpdate(String id) {
        return Optional.ofNullable(
                distributionMapper.selectOne(com.baomidou.mybatisplus.core.toolkit.Wrappers.<Distribution>lambdaQuery()
                        .eq(Distribution::getId, id)
                        .last("FOR UPDATE")));
    }

    /**
     * 按主键集合批量查询分销员。
     *
     * @param ids 主键集合
     * @return 分销员列表
     */
    public List<Distribution> listByIds(java.util.Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return distributionMapper.selectByIds(ids);
    }

    /**
     * 按奖励类型汇总金额。
     *
     * @param distributionId 分销员 ID
     * @param rewardType     奖励类型
     * @return 金额合计
     */
    public java.math.BigDecimal sumRewardByType(String distributionId, String rewardType) {
        return distributionMapper.sumRewardByType(distributionId, rewardType);
    }

    /**
     * 汇总订单销售额（0=推广订单，1=自购订单）。
     *
     * @param distributionId 分销员 ID
     * @param orderType      订单类型
     * @return 销售额合计
     */
    public java.math.BigDecimal sumOrderSales(String distributionId, Integer orderType) {
        return distributionMapper.sumOrderSales(distributionId, orderType);
    }

    /**
     * 汇总首单金额。
     *
     * @param distributionId 分销员 ID
     * @return 首单金额
     */
    public java.math.BigDecimal sumFirstOrderAmount(String distributionId) {
        return distributionMapper.sumFirstOrderAmount(distributionId);
    }

    /**
     * 统计推广订单数。
     *
     * @param distributionId 分销员 ID
     * @return 订单数
     */
    public Long countPromotionOrders(String distributionId) {
        return distributionMapper.countPromotionOrders(distributionId);
    }

    /**
     * 按条件查询分销员列表（导出用）。
     *
     * @param wrapper 查询条件
     * @return 分销员列表
     */
    public List<Distribution> listMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<Distribution> wrapper) {
        return distributionMapper.selectList(wrapper);
    }
}
