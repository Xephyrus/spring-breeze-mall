package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.PointsGoodsCategory;
import cn.breeze.modules.promotion.mapper.PointsGoodsCategoryMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 积分商品分类数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class PointsGoodsCategoryRepository {

    private final PointsGoodsCategoryMapper pointsGoodsCategoryMapper;

    /**
     * 分页查询积分商品分类。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<PointsGoodsCategory> pageMatching(
            IPage<PointsGoodsCategory> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<PointsGoodsCategory> wrapper) {
        return pointsGoodsCategoryMapper.selectPage(page, wrapper);
    }

    /**
     * 判断是否存在符合条件的分类（分类名唯一性校验）。
     *
     * @param wrapper 查询条件
     * @return 是否存在
     */
    public boolean existsMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<PointsGoodsCategory> wrapper) {
        return pointsGoodsCategoryMapper.selectCount(wrapper) > 0;
    }

    /**
     * 按主键查询分类。
     *
     * @param id 主键
     * @return 分类（不存在时为空）
     */
    public Optional<PointsGoodsCategory> findById(String id) {
        return Optional.ofNullable(pointsGoodsCategoryMapper.selectById(id));
    }

    /**
     * 新增分类。
     *
     * @param category 分类
     * @return 是否成功
     */
    public boolean insert(PointsGoodsCategory category) {
        return pointsGoodsCategoryMapper.insert(category) > 0;
    }

    /**
     * 按主键更新分类。
     *
     * @param category 分类
     * @return 是否成功
     */
    public boolean updateById(PointsGoodsCategory category) {
        return pointsGoodsCategoryMapper.updateById(category) > 0;
    }

    /**
     * 按主键删除分类。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return pointsGoodsCategoryMapper.deleteById(id) > 0;
    }
}
