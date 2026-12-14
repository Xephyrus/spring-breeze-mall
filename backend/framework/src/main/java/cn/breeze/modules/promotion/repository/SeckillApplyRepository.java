package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.SeckillApply;
import cn.breeze.modules.promotion.mapper.SeckillApplyMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 秒杀申请（活动下的商品报名记录）数据访问。
 *
 * <p>这张表的删除几乎都带 {@code seckillId}：秒杀活动重配商品时按活动清空再重建，
 * 所以方法签名一律把 {@code seckillId} 放在前面，避免「只按 skuId 删」误伤其它活动。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class SeckillApplyRepository {

    private final SeckillApplyMapper seckillApplyMapper;

    /**
     * 查某秒杀活动下的全部申请记录。
     *
     * @param seckillId 秒杀活动主键
     * @return 申请记录
     */
    public List<SeckillApply> listBySeckillId(String seckillId) {
        return seckillApplyMapper.selectList(
                new LambdaQueryWrapper<SeckillApply>().eq(SeckillApply::getSeckillId, seckillId));
    }

    /**
     * 按活动 + SKU 删除申请记录（重配商品时先清旧记录）。
     *
     * @param seckillId 秒杀活动主键
     * @param skuIds    SKU 主键集合
     * @return 影响行数
     */
    public int deleteBySeckillIdAndSkuIds(String seckillId, Collection<String> skuIds) {
        if (skuIds == null || skuIds.isEmpty()) {
            return 0;
        }
        return seckillApplyMapper.delete(new LambdaQueryWrapper<SeckillApply>()
                .eq(SeckillApply::getSeckillId, seckillId)
                .in(SeckillApply::getSkuId, skuIds));
    }

    /**
     * 按活动 + 主键删除申请记录。
     *
     * @param seckillId 秒杀活动主键
     * @param ids       申请记录主键集合
     * @return 影响行数
     */
    public int deleteBySeckillIdAndIds(String seckillId, Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return seckillApplyMapper.delete(new LambdaQueryWrapper<SeckillApply>()
                .eq(SeckillApply::getSeckillId, seckillId)
                .in(SeckillApply::getId, ids));
    }

    /**
     * 删除活动下「不在保留清单里」的申请记录（活动时间调整后清理失效商品）。
     *
     * @param seckillId   秒杀活动主键
     * @param keepSkuIds  需要保留的 SKU 主键集合
     * @return 影响行数
     */
    public int deleteBySeckillIdExcludingSkuIds(String seckillId, Collection<String> keepSkuIds) {
        if (keepSkuIds == null || keepSkuIds.isEmpty()) {
            return 0;
        }
        return seckillApplyMapper.delete(new LambdaQueryWrapper<SeckillApply>()
                .eq(SeckillApply::getSeckillId, seckillId)
                .notIn(SeckillApply::getSkuId, keepSkuIds));
    }

    /**
     * 店铺改名后同步更新秒杀报名里的店铺名称。
     *
     * @param storeId   店铺 ID
     * @param storeName 新店铺名
     * @return 受影响行数
     */
    public int renameStore(String storeId, String storeName) {
        return seckillApplyMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<SeckillApply>lambdaUpdate()
                        .eq(SeckillApply::getStoreId, storeId)
                        .set(SeckillApply::getStoreName, storeName));
    }

    /**
     * 按条件查单条秒杀报名（多行时不抛异常）。
     *
     * @param wrapper 查询条件
     * @return 报名（不存在时为空）
     */
    public java.util.Optional<SeckillApply> findOneMatching(
            com.baomidou.mybatisplus.core.conditions.Wrapper<SeckillApply> wrapper) {
        return java.util.Optional.ofNullable(seckillApplyMapper.selectOne(wrapper, false));
    }

    /**
     * 分页查询秒杀报名（条件由查询参数提供）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<SeckillApply> pageMatching(
            com.baomidou.mybatisplus.core.metadata.IPage<SeckillApply> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<SeckillApply> wrapper) {
        return seckillApplyMapper.selectPage(page, wrapper);
    }

    /**
     * 按条件查询秒杀报名列表。
     *
     * @param wrapper 查询条件
     * @return 报名列表
     */
    public List<SeckillApply> listMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<SeckillApply> wrapper) {
        return seckillApplyMapper.selectList(wrapper);
    }

    /**
     * 按条件统计秒杀报名数。
     *
     * @param wrapper 查询条件
     * @return 数量
     */
    public long countMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<SeckillApply> wrapper) {
        return seckillApplyMapper.selectCount(wrapper);
    }

    /**
     * 按主键查询秒杀报名。
     *
     * @param id 主键
     * @return 报名（不存在时为空）
     */
    public java.util.Optional<SeckillApply> findById(String id) {
        return java.util.Optional.ofNullable(seckillApplyMapper.selectById(id));
    }

    /**
     * 批量新增秒杀报名。
     *
     * @param applies 报名列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<SeckillApply> applies) {
        if (applies == null || applies.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (SeckillApply apply : applies) {
            inserted += seckillApplyMapper.insert(apply);
        }
        return inserted == applies.size();
    }
}
