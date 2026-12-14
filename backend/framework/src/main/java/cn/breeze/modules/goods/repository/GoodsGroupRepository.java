package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.GoodsGroup;
import cn.breeze.modules.goods.mapper.GoodsGroupMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 商品分组数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class GoodsGroupRepository {

    private final GoodsGroupMapper goodsGroupMapper;

    /**
     * 分页查询分组（创建时间倒序）。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    public IPage<GoodsGroup> pageByCreateTimeDesc(IPage<GoodsGroup> page) {
        return goodsGroupMapper.selectPage(
                page, Wrappers.<GoodsGroup>lambdaQuery().orderByDesc(GoodsGroup::getCreateTime));
    }

    /**
     * 查询全部分组。
     *
     * @return 分组列表
     */
    public List<GoodsGroup> listAll() {
        return goodsGroupMapper.selectList(null);
    }

    /**
     * 按主键查询分组。
     *
     * @param id 主键
     * @return 分组（不存在时为空）
     */
    public Optional<GoodsGroup> findById(String id) {
        return Optional.ofNullable(goodsGroupMapper.selectById(id));
    }

    /**
     * 新增分组。
     *
     * @param goodsGroup 分组
     * @return 是否成功
     */
    public boolean insert(GoodsGroup goodsGroup) {
        return goodsGroupMapper.insert(goodsGroup) > 0;
    }

    /**
     * 按主键更新分组。
     *
     * @param goodsGroup 分组
     * @return 是否成功
     */
    public boolean updateById(GoodsGroup goodsGroup) {
        return goodsGroupMapper.updateById(goodsGroup) > 0;
    }

    /**
     * 按主键删除分组。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return goodsGroupMapper.deleteById(id) > 0;
    }
}
