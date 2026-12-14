package cn.breeze.modules.procurement.repository;

import cn.breeze.modules.procurement.entity.dos.InventoryCount;
import cn.breeze.modules.procurement.entity.dos.InventoryCountItem;
import cn.breeze.modules.procurement.mapper.InventoryCountItemMapper;
import cn.breeze.modules.procurement.mapper.InventoryCountMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 盘点单与其明细的数据访问。
 *
 * <p>盘点单按店铺隔离：平台端（storeId 为空）看全部，店铺端只看自己。
 * 明细不单独按店铺过滤——它一定挂在某张盘点单下，越权由盘点单那一层拦住。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class InventoryCountRepository {

    private final InventoryCountMapper inventoryCountMapper;
    private final InventoryCountItemMapper inventoryCountItemMapper;

    /**
     * 盘点单分页，创建时间倒序；storeId 为空时不过滤店铺。
     *
     * @param page    分页参数
     * @param storeId 店铺主键，可为空
     * @return 分页结果
     */
    /**
     * 新增盘点单。
     *
     * @param inventoryCount 盘点单
     * @return 是否成功
     */
    public boolean insert(InventoryCount inventoryCount) {
        return inventoryCountMapper.insert(inventoryCount) > 0;
    }

    /**
     * 按主键更新盘点单。
     *
     * @param inventoryCount 盘点单
     * @return 是否成功
     */
    public boolean updateById(InventoryCount inventoryCount) {
        return inventoryCountMapper.updateById(inventoryCount) > 0;
    }

    /**
     * 按主键查询盘点单。
     *
     * @param id 主键
     * @return 盘点单（不存在时为空）
     */
    public java.util.Optional<InventoryCount> findById(String id) {
        return java.util.Optional.ofNullable(inventoryCountMapper.selectById(id));
    }

    /**
     * 批量写入盘点明细。
     *
     * @param items 明细列表
     * @return 是否全部成功
     */
    public boolean saveItems(List<InventoryCountItem> items) {
        if (items == null || items.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (InventoryCountItem item : items) {
            inserted += inventoryCountItemMapper.insert(item);
        }
        return inserted == items.size();
    }

    public IPage<InventoryCount> pageByStore(IPage<InventoryCount> page, String storeId) {
        return inventoryCountMapper.selectPage(
                page,
                new LambdaQueryWrapper<InventoryCount>()
                        .eq(storeId != null && !storeId.isBlank(), InventoryCount::getStoreId, storeId)
                        .orderByDesc(InventoryCount::getCreateTime));
    }

    /**
     * 盘点明细分页，创建时间倒序；goodsName 为空时不过滤商品名。
     *
     * @param page      分页参数
     * @param countId   盘点单主键
     * @param goodsName 商品名模糊条件，可为空
     * @return 分页结果
     */
    public IPage<InventoryCountItem> pageItemsByCountId(
            IPage<InventoryCountItem> page, String countId, String goodsName) {
        return inventoryCountItemMapper.selectPage(
                page,
                new LambdaQueryWrapper<InventoryCountItem>()
                        .eq(InventoryCountItem::getCountId, countId)
                        .like(goodsName != null && !goodsName.isBlank(), InventoryCountItem::getGoodsName, goodsName)
                        .orderByDesc(InventoryCountItem::getCreateTime));
    }

    /**
     * 查盘点单的全部明细（导出用）。
     *
     * @param countId 盘点单主键
     * @return 明细列表
     */
    public List<InventoryCountItem> listItemsByCountId(String countId) {
        return inventoryCountItemMapper.selectList(
                new LambdaQueryWrapper<InventoryCountItem>().eq(InventoryCountItem::getCountId, countId));
    }
}
