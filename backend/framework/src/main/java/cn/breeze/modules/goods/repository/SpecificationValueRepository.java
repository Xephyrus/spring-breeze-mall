package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.SpecificationValue;
import cn.breeze.modules.goods.mapper.SpecificationValueMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * SpecificationValue 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class SpecificationValueRepository {

    private final SpecificationValueMapper specificationValueMapper;

    /**
     * 按规格 ID 删除全部规格值（编辑时整体重建）。
     *
     * @param specificationId 规格 ID
     * @return 影响行数
     */
    public int deleteBySpecificationId(String specificationId) {
        return specificationValueMapper.delete(new LambdaQueryWrapper<SpecificationValue>()
                .eq(SpecificationValue::getSpecificationId, specificationId));
    }

    /**
     * 按规格 ID 集合查规格值，按排序号升序。
     *
     * @param specificationIds 规格 ID 集合
     * @return 规格值列表
     */
    public List<SpecificationValue> listBySpecificationIds(java.util.Collection<String> specificationIds) {
        if (specificationIds == null || specificationIds.isEmpty()) {
            return List.of();
        }
        return specificationValueMapper.selectList(new LambdaQueryWrapper<SpecificationValue>()
                .in(SpecificationValue::getSpecificationId, specificationIds)
                .orderByAsc(SpecificationValue::getSortOrder));
    }
}
