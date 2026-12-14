package cn.breeze.modules.order.order.repository;

import cn.breeze.modules.order.order.entity.dos.OrderComplaint;
import cn.breeze.modules.order.order.mapper.OrderComplaintMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 交易投诉数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class OrderComplaintRepository {

    private final OrderComplaintMapper orderComplaintMapper;

    /**
     * 投诉分页（条件由搜索参数提供）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<OrderComplaint> pageMatching(
            IPage<OrderComplaint> page, com.baomidou.mybatisplus.core.conditions.Wrapper<OrderComplaint> wrapper) {
        return orderComplaintMapper.selectPage(page, wrapper);
    }

    /**
     * 按条件统计投诉数。
     *
     * @param wrapper 查询条件
     * @return 数量
     */
    public long countMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<OrderComplaint> wrapper) {
        return orderComplaintMapper.selectCount(wrapper);
    }

    /**
     * 店铺改名后同步更新投诉里的店铺名称。
     *
     * @param storeId   店铺 ID
     * @param storeName 新店铺名
     * @return 受影响行数
     */
    public int renameStore(String storeId, String storeName) {
        return orderComplaintMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<OrderComplaint>lambdaUpdate()
                        .eq(OrderComplaint::getStoreId, storeId)
                        .set(OrderComplaint::getStoreName, storeName));
    }

    /**
     * 按店铺查投诉（一个店铺同时只有一条进行中的投诉）。
     *
     * @param storeId 店铺 ID
     * @return 投诉（不存在时为空）
     */
    public Optional<OrderComplaint> findByStoreId(String storeId) {
        return Optional.ofNullable(orderComplaintMapper.selectOne(
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<OrderComplaint>lambdaQuery()
                        .eq(OrderComplaint::getStoreId, storeId)));
    }

    /**
     * 按主键查询投诉。
     *
     * @param id 主键
     * @return 投诉（不存在时为空）
     */
    public Optional<OrderComplaint> findById(String id) {
        return Optional.ofNullable(orderComplaintMapper.selectById(id));
    }

    /**
     * 新增投诉。
     *
     * @param orderComplaint 投诉
     * @return 是否成功
     */
    public boolean insert(OrderComplaint orderComplaint) {
        return orderComplaintMapper.insert(orderComplaint) > 0;
    }

    /**
     * 按主键更新投诉。
     *
     * @param orderComplaint 投诉
     * @return 是否成功
     */
    public boolean updateById(OrderComplaint orderComplaint) {
        return orderComplaintMapper.updateById(orderComplaint) > 0;
    }

    /**
     * 按条件更新投诉（状态流转等）。
     *
     * @param orderComplaint 投诉
     * @param wrapper        更新条件与赋值
     * @return 是否成功
     */
    public boolean updateMatching(
            OrderComplaint orderComplaint, com.baomidou.mybatisplus.core.conditions.Wrapper<OrderComplaint> wrapper) {
        return orderComplaintMapper.update(orderComplaint, wrapper) > 0;
    }
}
