package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.MemberBenefit;
import cn.breeze.modules.member.mapper.MemberBenefitMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 会员权益数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class MemberBenefitRepository {

    private final MemberBenefitMapper memberBenefitMapper;

    /**
     * 按主键集合查权益。
     *
     * @param ids 权益主键集合
     * @return 权益列表
     */
    public List<MemberBenefit> listByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return memberBenefitMapper.selectList(new LambdaQueryWrapper<MemberBenefit>().in(MemberBenefit::getId, ids));
    }

    /**
     * 统计「可绑定到等级」的权益数量：排除指定类型（如会员折扣不挂在等级上）。
     *
     * <p>调用方拿这个数量与去重后的入参数量比较，不相等说明存在无效 ID。
     *
     * @param ids           权益主键集合
     * @param excludeType   需要排除的权益类型
     * @return 命中数量
     */
    public long countExcludingType(Collection<String> ids, String excludeType) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        Long count = memberBenefitMapper.selectCount(new LambdaQueryWrapper<MemberBenefit>()
                .ne(MemberBenefit::getBenefitType, excludeType)
                .in(MemberBenefit::getId, ids));
        return count == null ? 0L : count;
    }

    /**
     * 按主键查询权益。
     *
     * @param id 主键
     * @return 权益（不存在时为空）
     */
    public java.util.Optional<MemberBenefit> findById(String id) {
        return java.util.Optional.ofNullable(memberBenefitMapper.selectById(id));
    }

    /**
     * 新增权益。
     *
     * @param memberBenefit 权益
     * @return 是否成功
     */
    public boolean insert(MemberBenefit memberBenefit) {
        return memberBenefitMapper.insert(memberBenefit) > 0;
    }

    /**
     * 按主键更新权益。
     *
     * @param memberBenefit 权益
     * @return 是否成功
     */
    public boolean updateById(MemberBenefit memberBenefit) {
        return memberBenefitMapper.updateById(memberBenefit) > 0;
    }

    /**
     * 按主键删除权益。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return memberBenefitMapper.deleteById(id) > 0;
    }

    /**
     * 权益分页（条件由调用方按管理端筛选构造）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<MemberBenefit> pageMatching(
            com.baomidou.mybatisplus.core.metadata.IPage<MemberBenefit> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<MemberBenefit> wrapper) {
        return memberBenefitMapper.selectPage(page, wrapper);
    }

    /**
     * 按条件查询权益列表。
     *
     * @param wrapper 查询条件
     * @return 权益列表
     */
    public List<MemberBenefit> listMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<MemberBenefit> wrapper) {
        return memberBenefitMapper.selectList(wrapper);
    }
}
