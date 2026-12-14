package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.Brand;
import cn.breeze.modules.goods.mapper.BrandMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 商品品牌数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class BrandRepository {

    private final BrandMapper brandMapper;

    /**
     * 品牌分页：名称支持模糊匹配，按创建时间倒序由调用方分页参数决定。
     *
     * @param page     分页参数
     * @param namePart 名称片段，为空表示不过滤
     * @return 分页结果
     */
    public IPage<Brand> pageByName(IPage<Brand> page, String namePart) {
        LambdaQueryWrapper<Brand> wrapper = new LambdaQueryWrapper<>();
        if (namePart != null) {
            wrapper.like(Brand::getName, namePart);
        }
        return brandMapper.selectPage(page, wrapper);
    }

    /**
     * 按名称查品牌（新增时查重）。
     *
     * @param name 品牌名
     * @return 命中的品牌，不存在时为空
     */
    public java.util.Optional<Brand> findByName(String name) {
        return java.util.Optional.ofNullable(
                brandMapper.selectOne(new LambdaQueryWrapper<Brand>().eq(Brand::getName, name)));
    }

    /**
     * 按名称查重并排除自身（编辑时用）。
     *
     * @param name      品牌名
     * @param excludeId 需要排除的品牌 ID
     * @return 命中的其他品牌，不存在时为空
     */
    public java.util.Optional<Brand> findByNameExcluding(String name, String excludeId) {
        return java.util.Optional.ofNullable(brandMapper.selectOne(
                new LambdaQueryWrapper<Brand>().eq(Brand::getName, name).ne(Brand::getId, excludeId)));
    }

    /**
     * 按 ID 集合查品牌。
     *
     * @param ids 品牌 ID 集合
     * @return 品牌列表
     */
    public List<Brand> listByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return brandMapper.selectList(new LambdaQueryWrapper<Brand>().in(Brand::getId, ids));
    }

    /**
     * 查全部未删除品牌。
     *
     * @return 品牌列表
     */
    public List<Brand> listNotDeleted() {
        return brandMapper.selectList(new LambdaQueryWrapper<Brand>().eq(Brand::getDeleteFlag, false));
    }

    /**
     * 按 ID 集合只取指定列（导出/下拉用）。
     *
     * @param ids     品牌 ID 集合
     * @param columns 逗号分隔的列名
     * @return 行映射列表
     */
    public List<Map<String, Object>> listMapsByIds(Collection<String> ids, String columns) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        QueryWrapper<Brand> wrapper = new QueryWrapper<>();
        wrapper.select(columns);
        wrapper.in("id", ids);
        return brandMapper.selectMaps(wrapper);
    }

    /**
     * 按主键查询品牌。
     *
     * @param id 主键
     * @return 品牌（不存在时为空）
     */
    public java.util.Optional<Brand> findById(String id) {
        return java.util.Optional.ofNullable(brandMapper.selectById(id));
    }

    /**
     * 新增品牌。
     *
     * @param brand 品牌
     * @return 是否成功
     */
    public boolean insert(Brand brand) {
        return brandMapper.insert(brand) > 0;
    }

    /**
     * 按主键更新品牌。
     *
     * @param brand 品牌
     * @return 是否成功
     */
    public boolean updateById(Brand brand) {
        return brandMapper.updateById(brand) > 0;
    }

    /**
     * 按主键集合批量删除品牌。
     *
     * @param ids 主键集合
     * @return 删除行数
     */
    public int deleteByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return brandMapper.deleteByIds(ids);
    }
}
