package cn.breeze.modules.store.repository;

import cn.breeze.modules.store.entity.dos.Bill;
import cn.breeze.modules.store.entity.enums.BillStatusEnum;
import cn.breeze.modules.store.mapper.BillMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Date;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 结算单数据访问。
 *
 * <p>结算单的两个状态推进（出账→已核对、已核对→已完成）都做成**条件更新**：
 * `WHERE id = ? AND bill_status = 期望状态`。这样重复点击、并发请求里只有一条能改成功，
 * 业务层据此返回 true/false，不需要额外加锁。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class BillRepository {

    private final BillMapper billMapper;

    /**
     * 同一店铺 + 同一结算周期起点是否已有结算单（幂等判断）。
     *
     * <p>定时任务与运营手工触发可能落在同一天；没有这个检查会生成两张结算单，
     * 等于给商家结算两次。
     *
     * @param storeId   店铺 ID
     * @param startTime 结算周期起点
     * @return 已存在的数量
     */
    public long countByStoreAndStartTime(String storeId, Date startTime) {
        return billMapper.selectCount(
                new LambdaQueryWrapper<Bill>().eq(Bill::getStoreId, storeId).eq(Bill::getStartTime, startTime));
    }

    /**
     * 店铺改名后同步结算单里的店铺名称。
     *
     * @param storeId   店铺 ID
     * @param storeName 新店铺名
     * @return 受影响行数
     */
    public int renameStore(String storeId, String storeName) {
        LambdaUpdateWrapper<Bill> wrapper =
                Wrappers.<Bill>lambdaUpdate().eq(Bill::getStoreId, storeId).set(Bill::getStoreName, storeName);
        return billMapper.update(null, wrapper);
    }

    /**
     * 按主键查询结算单。
     *
     * @param id 主键
     * @return 结算单（不存在时为空）
     */
    public Optional<Bill> findById(String id) {
        return Optional.ofNullable(billMapper.selectById(id));
    }

    /**
     * 新增结算单。
     *
     * @param bill 结算单
     * @return 是否成功
     */
    public boolean insert(Bill bill) {
        return billMapper.insert(bill) > 0;
    }

    /**
     * 出账 → 已核对（条件更新，只有出账状态才会被改）。
     *
     * @param id 主键
     * @return 是否成功（false 表示状态已不是「出账」，可能已被别人操作）
     */
    public boolean markChecked(String id) {
        LambdaUpdateWrapper<Bill> wrapper = Wrappers.<Bill>lambdaUpdate()
                .eq(Bill::getId, id)
                .eq(Bill::getBillStatus, BillStatusEnum.OUT.name())
                .set(Bill::getBillStatus, BillStatusEnum.CHECK.name());
        return billMapper.update(null, wrapper) > 0;
    }

    /**
     * 已核对 → 已完成（条件更新，同时写入打款时间）。
     *
     * @param id 主键
     * @return 是否成功（false 表示状态已不是「已核对」）
     */
    public boolean markCompleted(String id) {
        LambdaUpdateWrapper<Bill> wrapper = Wrappers.<Bill>lambdaUpdate()
                .eq(Bill::getId, id)
                .eq(Bill::getBillStatus, BillStatusEnum.CHECK.name())
                .set(Bill::getPayTime, new Date())
                .set(Bill::getBillStatus, BillStatusEnum.COMPLETE.name());
        return billMapper.update(null, wrapper) > 0;
    }
}
