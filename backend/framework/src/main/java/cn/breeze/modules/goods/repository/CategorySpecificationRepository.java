package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.CategorySpecification;
import cn.breeze.modules.goods.mapper.CategorySpecificationMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * CategorySpecification 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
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

    /**
     * 按分类删除分类-规格关联。
     *
     * @param categoryId 分类 ID
     * @return 删除行数
     */
    public int deleteByCategoryId(String categoryId) {
        return categorySpecificationMapper.delete(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CategorySpecification>()
                        .eq(CategorySpecification::getCategoryId, categoryId));
    }

    /**
     * 批量保存分类-规格关联。
     *
     * @param list 关联列表
     * @return 是否全部成功
     */
    public boolean saveBatch(java.util.List<CategorySpecification> list) {
        if (list == null || list.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (CategorySpecification item : list) {
            inserted += categorySpecificationMapper.insert(item);
        }
        return inserted == list.size();
    }
}
