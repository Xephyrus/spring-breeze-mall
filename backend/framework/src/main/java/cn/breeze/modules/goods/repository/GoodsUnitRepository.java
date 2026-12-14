package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.GoodsUnit;
import cn.breeze.modules.goods.mapper.GoodsUnitMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 商品计量单位数据访问。
 *
 * <p>单位是后台维护的小字典表，全量查询是有意为之。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class GoodsUnitRepository {

    private final GoodsUnitMapper goodsUnitMapper;

    /**
     * 查询全部单位。
     *
     * @return 单位列表
     */
    public List<GoodsUnit> listAll() {
        return goodsUnitMapper.selectList(null);
    }

    /**
     * 分页查询单位。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    public IPage<GoodsUnit> page(IPage<GoodsUnit> page) {
        return goodsUnitMapper.selectPage(page, null);
    }

    /**
     * 按主键查询单位。
     *
     * @param id 主键
     * @return 单位（不存在时为空）
     */
    public Optional<GoodsUnit> findById(String id) {
        return Optional.ofNullable(goodsUnitMapper.selectById(id));
    }

    /**
     * 新增单位。
     *
     * @param goodsUnit 单位
     * @return 是否成功
     */
    public boolean insert(GoodsUnit goodsUnit) {
        return goodsUnitMapper.insert(goodsUnit) > 0;
    }

    /**
     * 按主键更新单位。
     *
     * @param goodsUnit 单位
     * @return 是否成功
     */
    public boolean updateById(GoodsUnit goodsUnit) {
        return goodsUnitMapper.updateById(goodsUnit) > 0;
    }

    /**
     * 按主键集合批量删除单位。
     *
     * @param ids 主键集合
     * @return 删除行数
     */
    public int deleteByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return goodsUnitMapper.deleteByIds(ids);
    }
}
