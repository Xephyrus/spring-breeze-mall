package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.CardKey;
import cn.breeze.modules.goods.mapper.CardKeyMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 电子卡券卡密数据访问。
 *
 * <p>**这个类里没有任何「分配」逻辑**：FIFO 取卡、行锁、状态机推进都留在
 * {@code CardKeyAllocationSupport}，因为它依赖调用方持有的订单行锁。
 * 这里只放「按条件查」「按主键改状态并清绑定」这类幂等、无时序假设的动作。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class CardKeyRepository {

    private final CardKeyMapper cardKeyMapper;

    /**
     * 按 SKU + 卡号查一条未删除卡密（导入后回查）。
     *
     * @param skuId  SKU 主键
     * @param cardNo 卡号
     * @return 卡密（不存在时为空）
     */
    public Optional<CardKey> findActiveBySkuAndCardNo(String skuId, String cardNo) {
        return Optional.ofNullable(cardKeyMapper.selectOne(new LambdaQueryWrapper<CardKey>()
                .eq(CardKey::getSkuId, skuId)
                .eq(CardKey::getCardNo, cardNo)
                .eq(CardKey::getDeleteFlag, false)
                .last("LIMIT 1")));
    }

    /**
     * 判断 SKU 下是否已存在同卡号的有效卡密（导入去重）。
     *
     * @param skuId  SKU 主键
     * @param cardNo 卡号
     * @return 是否存在
     */
    public boolean existsActiveBySkuAndCardNo(String skuId, String cardNo) {
        return cardKeyMapper.selectCount(new LambdaQueryWrapper<CardKey>()
                        .eq(CardKey::getSkuId, skuId)
                        .eq(CardKey::getCardNo, cardNo)
                        .eq(CardKey::getDeleteFlag, false))
                > 0;
    }

    /**
     * 作废单张卡密（只改状态，不清绑定信息；调用方已校验过状态）。
     *
     * @param id 卡密主键
     * @return 影响行数
     */
    public int markVoided(String id) {
        return cardKeyMapper.update(
                null, new LambdaUpdateWrapper<CardKey>().eq(CardKey::getId, id).set(CardKey::getStatus, "VOIDED"));
    }

    /**
     * 统计某 SKU 下指定状态的有效卡密数量。
     *
     * @param skuId  SKU 主键
     * @param status 卡密状态
     * @return 数量
     */
    public long countBySkuAndStatus(String skuId, String status) {
        return cardKeyMapper.selectCount(new LambdaQueryWrapper<CardKey>()
                .eq(CardKey::getSkuId, skuId)
                .eq(CardKey::getStatus, status)
                .eq(CardKey::getDeleteFlag, false));
    }

    /**
     * 统计某订单下指定状态的有效卡密数量（判断是否已绑定/已交付）。
     *
     * @param orderSn 订单号
     * @param status  卡密状态
     * @return 数量
     */
    public long countByOrderSnAndStatus(String orderSn, String status) {
        return cardKeyMapper.selectCount(new LambdaQueryWrapper<CardKey>()
                .eq(CardKey::getOrderSn, orderSn)
                .eq(CardKey::getStatus, status)
                .eq(CardKey::getDeleteFlag, false));
    }

    /**
     * 统计某 SKU 下未删除且未使用的卡密数量（电子卡券唯一可售库存）。
     *
     * @param skuId SKU 主键
     * @return 数量
     */
    public long countUnusedBySku(String skuId) {
        return countBySkuAndStatus(skuId, "UNUSED");
    }

    /**
     * 释放预占：状态回退为未使用，并清空订单/会员/分配时间绑定。
     *
     * <p>逐张按主键更新（不是批量按订单号），与原实现一致：调用方持有订单行锁，
     * 这里只负责把这一张改回去。
     *
     * @param cardId 卡密主键
     * @return 影响行数
     */
    public int releaseReservation(String cardId) {
        return cardKeyMapper.update(
                null,
                new LambdaUpdateWrapper<CardKey>()
                        .eq(CardKey::getId, cardId)
                        .set(CardKey::getStatus, "UNUSED")
                        .set(CardKey::getOrderSn, null)
                        .set(CardKey::getOrderItemSn, null)
                        .set(CardKey::getMemberId, null)
                        .set(CardKey::getAllocatedTime, null));
    }

    /**
     * 作废并解绑：状态置为已作废，同时清空订单/明细/会员绑定与分配时间。
     *
     * <p>四个字段必须一起清：只清状态会留下「已作废但仍挂在订单上」的记录，
     * 后续按订单查已分配卡密时会把它带出来。
     *
     * @param cardId 卡密主键
     * @return 影响行数
     */
    public int voidAndUnbind(String cardId) {
        return cardKeyMapper.update(
                null,
                new LambdaUpdateWrapper<CardKey>()
                        .eq(CardKey::getId, cardId)
                        .set(CardKey::getStatus, "VOIDED")
                        .set(CardKey::getOrderSn, null)
                        .set(CardKey::getOrderItemSn, null)
                        .set(CardKey::getMemberId, null)
                        .set(CardKey::getAllocatedTime, null));
    }

    /**
     * 查某订单下已分配的有效卡密（作废流程用）。
     *
     * @param orderSn 订单号
     * @param status  卡密状态
     * @return 卡密列表
     */
    public List<CardKey> listByOrderSnAndStatus(String orderSn, String status) {
        return cardKeyMapper.selectList(new LambdaQueryWrapper<CardKey>()
                .eq(CardKey::getOrderSn, orderSn)
                .eq(CardKey::getStatus, status)
                .eq(CardKey::getDeleteFlag, false));
    }

    /**
     * 查某订单明细下已分配的卡密，按分配时间升序（展示用）。
     *
     * @param orderItemSn 订单明细号
     * @return 卡密列表
     */
    public List<CardKey> listAllocatedByOrderItemSn(String orderItemSn) {
        return cardKeyMapper.selectList(new LambdaQueryWrapper<CardKey>()
                .eq(CardKey::getOrderItemSn, orderItemSn)
                .eq(CardKey::getStatus, "ALLOCATED")
                .eq(CardKey::getDeleteFlag, false)
                .orderByAsc(CardKey::getAllocatedTime));
    }

    /**
     * SKU 删除时软删其「未使用 / 已作废」的卡密（已售卡密不动）。
     *
     * @param skuId SKU 主键
     * @return 影响行数
     */
    public int softDeleteUnusedOrVoidedBySku(String skuId) {
        return cardKeyMapper.update(
                null,
                new LambdaUpdateWrapper<CardKey>()
                        .eq(CardKey::getSkuId, skuId)
                        .inSql(CardKey::getStatus, "'UNUSED', 'VOIDED'")
                        .eq(CardKey::getDeleteFlag, false)
                        .set(CardKey::getDeleteFlag, true));
    }

    /**
     * 批量写入分配结果（FIFO 取卡之后逐张回写，保持与原实现一致的逐条 updateById 语义）。
     *
     * <p>之所以不合并成一条 CAS 批量更新：卡密分配依赖调用方持有的订单行锁，
     * 逐张回写能让「部分失败」保留原有异常语义。
     *
     * @param cards 已设置好状态与绑定信息的卡密
     * @return 影响行数
     */
    public int updateAllocatedBatch(Collection<CardKey> cards) {
        int affected = 0;
        if (cards == null) {
            return 0;
        }
        for (CardKey card : cards) {
            affected += cardKeyMapper.updateById(card);
        }
        return affected;
    }

    /**
     * 记录分配时间（供调用方在绑定后补时间戳，保持与逐张更新一致）。
     *
     * @param cardId        卡密主键
     * @param allocatedTime 分配时间
     * @return 影响行数
     */
    public int markAllocatedTime(String cardId, Date allocatedTime) {
        return cardKeyMapper.update(
                null,
                new LambdaUpdateWrapper<CardKey>()
                        .eq(CardKey::getId, cardId)
                        .set(CardKey::getAllocatedTime, allocatedTime));
    }

    /**
     * 卡密池分页（条件由导入支撑类构造）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<CardKey> pageMatching(
            com.baomidou.mybatisplus.core.metadata.IPage<CardKey> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<CardKey> wrapper) {
        return cardKeyMapper.selectPage(page, wrapper);
    }

    /**
     * 按条件统计卡密数量（导出前先判上限）。
     *
     * @param wrapper 查询条件
     * @return 数量
     */
    public long countMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<CardKey> wrapper) {
        return cardKeyMapper.selectCount(wrapper);
    }

    /**
     * 按条件查询卡密列表（导出用）。
     *
     * @param wrapper 查询条件
     * @return 卡密列表
     */
    public List<CardKey> listMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<CardKey> wrapper) {
        return cardKeyMapper.selectList(wrapper);
    }

    /**
     * 按主键查询卡密。
     *
     * @param id 主键
     * @return 卡密（不存在时为空）
     */
    public java.util.Optional<CardKey> findById(String id) {
        return java.util.Optional.ofNullable(cardKeyMapper.selectById(id));
    }

    /**
     * 批量写入卡密。
     *
     * @param list 卡密列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<CardKey> list) {
        if (list == null || list.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (CardKey cardKey : list) {
            inserted += cardKeyMapper.insert(cardKey);
        }
        return inserted == list.size();
    }
}
