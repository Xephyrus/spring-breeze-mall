package cn.breeze.modules.distribution.repository;

import cn.breeze.modules.distribution.entity.dos.DistributionGrade;
import cn.breeze.modules.distribution.mapper.DistributionGradeMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 分销等级数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-14
 */
@Repository
@RequiredArgsConstructor
public class DistributionGradeRepository {

    private final DistributionGradeMapper distributionGradeMapper;

    /**
     * 查询全部等级（按排序值升序）。
     *
     * @return 等级列表
     */
    public List<DistributionGrade> listOrderBySortOrder() {
        return distributionGradeMapper.selectList(
                Wrappers.<DistributionGrade>lambdaQuery().orderByAsc(DistributionGrade::getSortOrder));
    }

    /**
     * 查基础等级（排序值最小的那一档）。
     *
     * @param minGradeValue 基础档排序值
     * @return 等级（不存在时为空）
     */
    public Optional<DistributionGrade> findBaseGrade(int minGradeValue) {
        return Optional.ofNullable(distributionGradeMapper.selectOne(Wrappers.<DistributionGrade>lambdaQuery()
                .eq(DistributionGrade::getSortOrder, minGradeValue)
                .last("limit 1")));
    }

    /**
     * 按主键查询等级。
     *
     * @param id 主键
     * @return 等级（不存在时为空）
     */
    public Optional<DistributionGrade> findById(String id) {
        return Optional.ofNullable(distributionGradeMapper.selectById(id));
    }

    /**
     * 新增等级。
     *
     * @param grade 等级
     * @return 是否成功
     */
    public boolean insert(DistributionGrade grade) {
        return distributionGradeMapper.insert(grade) > 0;
    }

    /**
     * 按主键更新等级。
     *
     * @param grade 等级
     * @return 是否成功
     */
    public boolean updateById(DistributionGrade grade) {
        return distributionGradeMapper.updateById(grade) > 0;
    }

    /**
     * 按主键删除等级。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return distributionGradeMapper.deleteById(id) > 0;
    }

    /**
     * 按条件统计等级数（唯一性校验）。
     *
     * @param wrapper 查询条件
     * @return 数量
     */
    public long countMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<DistributionGrade> wrapper) {
        return distributionGradeMapper.selectCount(wrapper);
    }
}
