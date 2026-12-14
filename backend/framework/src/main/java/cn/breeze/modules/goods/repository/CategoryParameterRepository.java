package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.CategoryParameter;
import cn.breeze.modules.goods.mapper.CategoryParameterMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * CategoryParameter 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class CategoryParameterRepository {

    private final CategoryParameterMapper categoryParameterMapper;

    /**
     * 按分类查参数关联。
     *
     * @param categoryId 分类 ID
     * @return 关联列表
     */
    public List<CategoryParameter> listByCategoryId(String categoryId) {
        return categoryParameterMapper.selectList(
                new LambdaQueryWrapper<CategoryParameter>().eq(CategoryParameter::getCategoryId, categoryId));
    }

    /**
     * 按参数查分类关联。
     *
     * @param parameterId 参数 ID
     * @return 关联列表
     */
    public List<CategoryParameter> listByParameterId(String parameterId) {
        return categoryParameterMapper.selectList(
                new LambdaQueryWrapper<CategoryParameter>().eq(CategoryParameter::getParameterId, parameterId));
    }

    /**
     * 按分类删除参数关联。
     *
     * @param categoryId 分类 ID
     * @return 影响行数
     */
    public int deleteByCategoryId(String categoryId) {
        return categoryParameterMapper.delete(
                new LambdaQueryWrapper<CategoryParameter>().eq(CategoryParameter::getCategoryId, categoryId));
    }

    /**
     * 按参数删除分类关联。
     *
     * @param parameterId 参数 ID
     * @return 影响行数
     */
    public int deleteByParameterId(String parameterId) {
        return categoryParameterMapper.delete(
                new LambdaQueryWrapper<CategoryParameter>().eq(CategoryParameter::getParameterId, parameterId));
    }

    /**
     * 批量保存分类-参数关联。
     *
     * @param list 关联列表
     * @return 是否全部成功
     */
    public boolean saveBatch(java.util.List<CategoryParameter> list) {
        if (list == null || list.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (CategoryParameter item : list) {
            inserted += categoryParameterMapper.insert(item);
        }
        return inserted == list.size();
    }
}
