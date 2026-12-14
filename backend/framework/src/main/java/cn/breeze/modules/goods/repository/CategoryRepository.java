package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.Category;
import cn.breeze.modules.goods.mapper.CategoryMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 商品分类数据访问。
 *
 * <p>分类树是「一次查全量、内存里组树」的结构，所以这里的查询都很整块：
 * 按父级查子级、按 ID 集合按层级排序、查全部有效分类、查一级分类。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class CategoryRepository {

    private final CategoryMapper categoryMapper;

    /**
     * 按父级查直接子分类（含已禁用，调用方自行过滤）。
     *
     * @param parentId 父级 ID，顶级为 "0"
     * @return 分类列表
     */
    public List<Category> listByParentId(String parentId) {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>().eq(Category::getParentId, parentId));
    }

    /**
     * 按 ID 集合查分类，并按层级升序（面包屑、名称拼接用）。
     *
     * @param ids 分类 ID 集合
     * @return 分类列表
     */
    public List<Category> listByIdsOrderByLevel(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().in(Category::getId, ids).orderByAsc(Category::getLevel));
    }

    /**
     * 按 ID 集合只取指定列，并按层级升序（导出/轻量列表用）。
     *
     * @param ids     分类 ID 集合
     * @param columns 逗号分隔的列名
     * @return 行映射列表
     */
    public List<Map<String, Object>> listMapsByIdsOrderByLevel(Collection<String> ids, String columns) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        wrapper.select(columns);
        wrapper.in("id", ids).orderByAsc("level");
        return categoryMapper.selectMaps(wrapper);
    }

    /**
     * 查全部**未删除**分类（组分类树用）。
     *
     * @return 分类列表
     */
    public List<Category> listActive() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>().eq(Category::getDeleteFlag, false));
    }

    /**
     * 查一级分类（level = 0）。
     *
     * @return 分类列表
     */
    public List<Category> listFirstLevel() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>().eq(Category::getLevel, 0));
    }

    /**
     * 按可选条件查重（同名/同层级/同父级的其他分类是否存在）。
     *
     * @param level    层级，null 不参与过滤
     * @param name     名称，空不参与过滤
     * @param parentId 父级 ID，null 不参与过滤
     * @param excludeId 需要排除的分类 ID（编辑时排除自己），null 不参与过滤
     * @return 命中的分类列表
     */
    public List<Category> listDuplicates(
            Integer level, String name, String parentId, String excludeId, String deleteFlagColumn) {
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        wrapper.eq(level != null, "level", level)
                .eq(name != null && !name.isBlank(), "name", name)
                .eq(parentId != null, "parent_id", parentId)
                .ne(excludeId != null, "id", excludeId)
                .eq(deleteFlagColumn, false)
                .orderByAsc("sort_order");
        return categoryMapper.selectList(wrapper);
    }

    /**
     * 按主键更新分类（只更新非空字段，与 MyBatis-Plus \`update\` 语义一致）。
     *
     * @param category 分类实体
     * @return 影响行数
     */
    public int updateById(Category category) {
        UpdateWrapper<Category> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", category.getId());
        return categoryMapper.update(category, wrapper);
    }

    /**
     * 批量设置分类的删除标记（禁用/启用整棵子树）。
     *
     * @param ids        分类 ID 集合
     * @param deleteFlag 删除标记
     * @return 影响行数
     */
    public int updateDeleteFlagByIds(Collection<String> ids, Boolean deleteFlag) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return categoryMapper.update(
                null,
                new LambdaUpdateWrapper<Category>().in(Category::getId, ids).set(Category::getDeleteFlag, deleteFlag));
    }

    /**
     * 按主键查询分类。
     *
     * @param id 主键
     * @return 分类（不存在时为空）
     */
    public java.util.Optional<Category> findById(String id) {
        return java.util.Optional.ofNullable(categoryMapper.selectById(id));
    }

    /**
     * 按主键集合批量查询分类。
     *
     * @param ids 主键集合
     * @return 分类列表
     */
    public List<Category> listByIds(java.util.Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return categoryMapper.selectByIds(ids);
    }

    /**
     * 查询全部分类。
     *
     * @return 分类列表
     */
    public List<Category> listAll() {
        return categoryMapper.selectList(null);
    }

    /**
     * 新增分类。
     *
     * @param category 分类
     * @return 是否成功
     */
    public boolean insert(Category category) {
        return categoryMapper.insert(category) > 0;
    }

    /**
     * 按主键删除分类。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return categoryMapper.deleteById(id) > 0;
    }
}
