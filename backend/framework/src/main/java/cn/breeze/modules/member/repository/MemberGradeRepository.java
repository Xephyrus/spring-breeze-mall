package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.MemberGrade;
import cn.breeze.modules.member.mapper.MemberGradeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 会员等级数据访问。
 *
 * <p>等级的本质是一条「经验门槛 → 等级」的分级配置，所以查询几乎都带
 * \`gradeState = OPEN\` 与经验值比较；维护侧则是「唯一默认等级」的不变量。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class MemberGradeRepository {

    private final MemberGradeMapper memberGradeMapper;

    /**
     * 按经验值取当前应处的等级：只启用、门槛不超过经验值、取门槛最高的一条。
     *
     * @param experience 会员经验值（已归零处理）
     * @return 等级（不存在时为空）
     */
    public Optional<MemberGrade> findCurrentByExperience(long experience) {
        return Optional.ofNullable(memberGradeMapper.selectOne(new LambdaQueryWrapper<MemberGrade>()
                .eq(MemberGrade::getGradeState, "OPEN")
                .le(MemberGrade::getRequiredExperience, experience)
                .orderByDesc(MemberGrade::getRequiredExperience)
                .last("limit 1")));
    }

    /**
     * 全部等级，按排序号升序（升级页展示）。
     *
     * @return 等级列表
     */
    public List<MemberGrade> listForUpgrade() {
        return memberGradeMapper.selectList(
                new LambdaQueryWrapper<MemberGrade>().orderByAsc(MemberGrade::getGradeSort));
    }

    /**
     * 取启用的默认等级（经验值不足以匹配任何等级时兜底）。
     *
     * @return 等级（不存在时为空）
     */
    public Optional<MemberGrade> findDefaultOpen() {
        return Optional.ofNullable(memberGradeMapper.selectOne(new LambdaQueryWrapper<MemberGrade>()
                .eq(MemberGrade::getGradeState, "OPEN")
                .eq(MemberGrade::getIsDefault, true)
                .last("limit 1")));
    }

    /**
     * 统计同名等级数量（名称唯一性校验）。
     *
     * @param gradeName 等级名称
     * @param excludeId 需要排除的等级主键，为空不排除
     * @return 数量
     */
    public long countByName(String gradeName, String excludeId) {
        return memberGradeMapper.selectCount(new LambdaQueryWrapper<MemberGrade>()
                .eq(MemberGrade::getGradeName, gradeName)
                .ne(excludeId != null && !excludeId.isBlank(), MemberGrade::getId, excludeId));
    }

    /**
     * 统计同经验门槛的等级数量（门槛唯一性校验）。
     *
     * @param requiredExperience 所需经验值
     * @param excludeId          需要排除的等级主键，为空不排除
     * @return 数量
     */
    public long countByRequiredExperience(Integer requiredExperience, String excludeId) {
        return memberGradeMapper.selectCount(new LambdaQueryWrapper<MemberGrade>()
                .eq(MemberGrade::getRequiredExperience, requiredExperience)
                .ne(excludeId != null && !excludeId.isBlank(), MemberGrade::getId, excludeId));
    }

    /**
     * 把除指定等级外的默认标记全部清掉（保证「唯一默认等级」）。
     *
     * @param keepId 需要保留默认标记的等级主键
     * @return 影响行数
     */
    public int clearOtherDefault(String keepId) {
        return memberGradeMapper.update(
                null,
                new LambdaUpdateWrapper<MemberGrade>()
                        .set(MemberGrade::getIsDefault, false)
                        .ne(MemberGrade::getId, keepId)
                        .eq(MemberGrade::getIsDefault, true));
    }

    /**
     * 是否存在其他默认等级（不区分启停）。
     *
     * @param excludeId 需要排除的等级主键，可为空
     * @return 是否存在
     */
    public boolean hasOtherDefault(String excludeId) {
        return memberGradeMapper.selectCount(new LambdaQueryWrapper<MemberGrade>()
                        .eq(MemberGrade::getIsDefault, true)
                        .ne(excludeId != null, MemberGrade::getId, excludeId))
                > 0;
    }

    /**
     * 统计引用了某权益的等级数量（权益删除前的引用校验）。
     *
     * <p>用 `FIND_IN_SET` 匹配逗号分隔的 `benefit_ids` 列——这是该列的历史存储格式，
     * 换成 `like` 会误命中（`b12` 会匹配 `b123`）。
     *
     * @param benefitId 权益主键
     * @return 引用该权益的等级数量
     */
    public long countReferencingBenefit(String benefitId) {
        Long count = memberGradeMapper.selectCount(new LambdaQueryWrapper<MemberGrade>()
                .isNotNull(MemberGrade::getBenefitIds)
                .apply("FIND_IN_SET({0}, benefit_ids)", benefitId));
        return count == null ? 0L : count;
    }

    /**
     * 统计会员等级总数。
     *
     * @return 数量
     */
    public long count() {
        return memberGradeMapper.selectCount(null);
    }

    /**
     * 按主键查询等级。
     *
     * @param id 主键
     * @return 等级（不存在时为空）
     */
    public java.util.Optional<MemberGrade> findById(String id) {
        return java.util.Optional.ofNullable(memberGradeMapper.selectById(id));
    }

    /**
     * 新增等级。
     *
     * @param memberGrade 等级
     * @return 是否成功
     */
    public boolean insert(MemberGrade memberGrade) {
        return memberGradeMapper.insert(memberGrade) > 0;
    }

    /**
     * 按主键更新等级。
     *
     * @param memberGrade 等级
     * @return 是否成功
     */
    public boolean updateById(MemberGrade memberGrade) {
        return memberGradeMapper.updateById(memberGrade) > 0;
    }

    /**
     * 按主键删除等级。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return memberGradeMapper.deleteById(id) > 0;
    }
}
