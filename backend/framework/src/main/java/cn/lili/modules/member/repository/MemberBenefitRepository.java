package cn.lili.modules.member.repository;

import cn.lili.modules.member.entity.dos.MemberBenefit;
import cn.lili.modules.member.mapper.MemberBenefitMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 会员权益数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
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
}
