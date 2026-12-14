package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.StoreGoodsLabel;
import cn.breeze.modules.goods.mapper.StoreGoodsLabelMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * StoreGoodsLabel 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class StoreGoodsLabelRepository {

    private final StoreGoodsLabelMapper storeGoodsLabelMapper;

    /**
     * 按 ID 集合查店铺分类，按层级升序。
     *
     * @param ids 店铺分类 ID 集合
     * @return 店铺分类列表
     */
    public List<StoreGoodsLabel> listByIdsOrderByLevel(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return storeGoodsLabelMapper.selectList(new LambdaQueryWrapper<StoreGoodsLabel>()
                .in(StoreGoodsLabel::getId, ids)
                .orderByAsc(StoreGoodsLabel::getLevel));
    }

    /**
     * 按 ID 集合只取指定列，按层级升序。
     *
     * @param ids     店铺分类 ID 集合
     * @param columns 逗号分隔的列名
     * @return 行映射列表
     */
    public List<Map<String, Object>> listMapsByIdsOrderByLevel(Collection<String> ids, String columns) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        QueryWrapper<StoreGoodsLabel> wrapper =
                new QueryWrapper<StoreGoodsLabel>().in("id", ids).orderByAsc("level");
        wrapper.select(columns);
        return storeGoodsLabelMapper.selectMaps(wrapper);
    }

    /**
     * 按店铺 + 主键更新店铺分类（店铺端越权保护：只更新本店数据）。
     *
     * @param label   店铺分类实体
     * @param storeId 店铺 ID
     * @return 影响行数
     */
    public int updateByIdAndStore(StoreGoodsLabel label, String storeId) {
        return storeGoodsLabelMapper.update(
                label,
                new LambdaUpdateWrapper<StoreGoodsLabel>()
                        .eq(StoreGoodsLabel::getStoreId, storeId)
                        .eq(StoreGoodsLabel::getId, label.getId()));
    }

    /**
     * 查店铺全部分类，按排序号倒序。
     *
     * @param storeId 店铺 ID
     * @return 店铺分类列表
     */
    public List<StoreGoodsLabel> listByStoreOrderBySortOrder(String storeId) {
        return storeGoodsLabelMapper.selectList(new LambdaQueryWrapper<StoreGoodsLabel>()
                .eq(StoreGoodsLabel::getStoreId, storeId)
                .orderByDesc(StoreGoodsLabel::getSortOrder));
    }

    /**
     * 新增店铺商品标签。
     *
     * @param label 标签
     * @return 是否成功
     */
    public boolean insert(StoreGoodsLabel label) {
        return storeGoodsLabelMapper.insert(label) > 0;
    }

    /**
     * 按主键查询标签。
     *
     * @param id 主键
     * @return 标签（不存在时为空）
     */
    public java.util.Optional<StoreGoodsLabel> findById(String id) {
        return java.util.Optional.ofNullable(storeGoodsLabelMapper.selectById(id));
    }

    /**
     * 按主键删除标签。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return storeGoodsLabelMapper.deleteById(id) > 0;
    }

    /**
     * 更新标签（校验归属店铺）。
     *
     * @param label   标签
     * @param storeId 店铺 ID
     * @return 受影响行数
     */
    public int updateByIdAndStoreChecked(StoreGoodsLabel label, String storeId) {
        return updateByIdAndStore(label, storeId);
    }
}
