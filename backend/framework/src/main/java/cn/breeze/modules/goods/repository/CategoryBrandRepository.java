package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.CategoryBrand;
import cn.breeze.modules.goods.mapper.CategoryBrandMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 分类-品牌关联数据访问。
 *
 * <p>关联表只有两列有意义的字段（分类、品牌），查询都是「按分类找品牌」或「按品牌找分类」。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class CategoryBrandRepository {

    private final CategoryBrandMapper categoryBrandMapper;

    /**
     * 按分类查品牌关联。
     *
     * @param categoryId 分类 ID
     * @return 关联列表
     */
    public List<CategoryBrand> listByCategoryId(String categoryId) {
        QueryWrapper<CategoryBrand> wrapper = new QueryWrapper<>();
        wrapper.eq("category_id", categoryId);
        return categoryBrandMapper.selectList(wrapper);
    }

    /**
     * 按品牌 ID 集合查关联（删除/禁用品牌前判断是否仍被分类引用）。
     *
     * @param brandIds 品牌 ID 集合
     * @return 关联列表
     */
    public List<CategoryBrand> listByBrandIds(Collection<String> brandIds) {
        if (brandIds == null || brandIds.isEmpty()) {
            return List.of();
        }
        return categoryBrandMapper.selectList(
                new LambdaQueryWrapper<CategoryBrand>().in(CategoryBrand::getBrandId, brandIds));
    }

    /**
     * 查某分类已绑定的品牌（联表视图）。
     *
     * @param categoryId 分类 ID
     * @return 品牌关联视图列表
     */
    public List<cn.breeze.modules.goods.entity.vos.CategoryBrandVO> listCategoryBrandVO(String categoryId) {
        return categoryBrandMapper.getCategoryBrandList(categoryId);
    }

    /**
     * 查某品牌已绑定的分类（联表视图）。
     *
     * @param brandId 品牌 ID
     * @return 分类列表
     */
    public List<cn.breeze.modules.goods.entity.dos.Category> listBrandCategories(String brandId) {
        return categoryBrandMapper.getBrandCategoryList(brandId);
    }

    /**
     * 按分类删除绑定关系。
     *
     * @param categoryId 分类 ID
     * @return 删除行数
     */
    public int deleteByCategoryId(String categoryId) {
        return categoryBrandMapper.delete(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CategoryBrand>()
                        .eq(CategoryBrand::getCategoryId, categoryId));
    }

    /**
     * 按品牌删除绑定关系。
     *
     * @param brandId 品牌 ID
     * @return 删除行数
     */
    public int deleteByBrandId(String brandId) {
        return categoryBrandMapper.delete(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CategoryBrand>()
                        .eq(CategoryBrand::getBrandId, brandId));
    }

    /**
     * 批量保存分类-品牌绑定。
     *
     * @param list 绑定列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<CategoryBrand> list) {
        if (list == null || list.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (CategoryBrand item : list) {
            inserted += categoryBrandMapper.insert(item);
        }
        return inserted == list.size();
    }
}
