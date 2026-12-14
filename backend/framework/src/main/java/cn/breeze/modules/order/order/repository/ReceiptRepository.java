package cn.breeze.modules.order.order.repository;

import cn.breeze.modules.order.order.entity.dos.Receipt;
import cn.breeze.modules.order.order.entity.dto.OrderReceiptDTO;
import cn.breeze.modules.order.order.entity.dto.ReceiptSearchParams;
import cn.breeze.modules.order.order.entity.vo.OrderSimpleVO;
import cn.breeze.modules.order.order.mapper.ReceiptMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 订单发票数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class ReceiptRepository {

    private final ReceiptMapper receiptMapper;

    /**
     * 发票分页（联表视图：发票 + 订单）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<OrderReceiptDTO> pageMatching(IPage<OrderSimpleVO> page, Wrapper<ReceiptSearchParams> wrapper) {
        return receiptMapper.getReceipt(page, wrapper);
    }

    /**
     * 店铺改名后同步更新发票里的店铺名称。
     *
     * @param storeId   店铺 ID
     * @param storeName 新店铺名
     * @return 受影响行数
     */
    public int renameStore(String storeId, String storeName) {
        return receiptMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<Receipt>lambdaUpdate()
                        .eq(Receipt::getStoreId, storeId)
                        .set(Receipt::getStoreName, storeName));
    }

    /**
     * 批量保存发票。
     *
     * @param receipts 发票列表
     * @return 是否全部成功
     */
    public boolean saveBatch(java.util.List<Receipt> receipts) {
        if (receipts == null || receipts.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (Receipt receipt : receipts) {
            inserted += receiptMapper.insert(receipt);
        }
        return inserted == receipts.size();
    }

    /**
     * 按订单号查发票。
     *
     * @param orderSn 订单号
     * @return 发票（不存在时为空）
     */
    public Optional<Receipt> findByOrderSn(String orderSn) {
        return Optional.ofNullable(
                receiptMapper.selectOne(com.baomidou.mybatisplus.core.toolkit.Wrappers.<Receipt>lambdaQuery()
                        .eq(Receipt::getOrderSn, orderSn)));
    }

    /**
     * 判断是否已存在同抬头同会员的发票（排除指定主键）。
     *
     * @param memberId 会员 ID
     * @param title    发票抬头
     * @param excludeId 需排除的主键，可为空
     * @return 是否已存在
     */
    public boolean existsByMemberAndTitle(String memberId, String title, String excludeId) {
        return receiptMapper.selectOne(com.baomidou.mybatisplus.core.toolkit.Wrappers.<Receipt>lambdaQuery()
                        .eq(Receipt::getReceiptTitle, title)
                        .eq(Receipt::getMemberId, memberId)
                        .ne(excludeId != null, Receipt::getId, excludeId))
                != null;
    }

    /**
     * 按主键更新发票。
     *
     * @param receipt 发票
     * @return 是否成功
     */
    public boolean updateById(Receipt receipt) {
        return receiptMapper.updateById(receipt) > 0;
    }

    /**
     * 按主键查询发票。
     *
     * @param id 主键
     * @return 发票（不存在时为空）
     */
    public Optional<Receipt> findById(String id) {
        return Optional.ofNullable(receiptMapper.selectById(id));
    }

    /**
     * 新增发票。
     *
     * @param receipt 发票
     * @return 是否成功
     */
    public boolean insert(Receipt receipt) {
        return receiptMapper.insert(receipt) > 0;
    }
}
