package cn.lili.modules.goods.repository;

import cn.lili.modules.goods.entity.dos.CategorySpecification;
import cn.lili.modules.goods.mapper.CategorySpecificationMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * CategorySpecification 数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class CategorySpecificationRepository {

    private final CategorySpecificationMapper categorySpecificationMapper;

    /**
     * 按规格 ID 删除全部类目关联（编辑规格时重建）。
     *
     * @param specificationId 规格 ID
     * @return 影响行数
     */
    public int deleteBySpecificationId(String specificationId) {
        return categorySpecificationMapper.delete(new LambdaQueryWrapper<CategorySpecification>()
                .eq(CategorySpecification::getSpecificationId, specificationId));
    }

    /**
     * 按规格 ID 集合查类目关联。
     *
     * @param specificationIds 规格 ID 集合
     * @return 关联列表
     */
    public List<CategorySpecification> listBySpecificationIds(java.util.Collection<String> specificationIds) {
        if (specificationIds == null || specificationIds.isEmpty()) {
            return List.of();
        }
        return categorySpecificationMapper.selectList(new LambdaQueryWrapper<CategorySpecification>()
                .in(CategorySpecification::getSpecificationId, specificationIds));
    }
}
