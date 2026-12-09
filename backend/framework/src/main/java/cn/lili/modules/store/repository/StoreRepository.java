package cn.lili.modules.store.repository;

import cn.lili.modules.store.entity.dos.Store;
import cn.lili.modules.store.mapper.StoreMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 店铺（主体）数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class StoreRepository {

    private final StoreMapper storeMapper;

    /**
     * 按店铺名查店铺（新增/编辑时的重名校验）。
     *
     * <p>店铺名是全局唯一标识，调用方需要区分「重名的是自己」还是「重名的是别人」，
     * 所以返回实体而不是布尔值。
     *
     * @param storeName 店铺名
     * @return 店铺（不存在时为空）
     */
    public Optional<Store> findByStoreName(String storeName) {
        return Optional.ofNullable(
                storeMapper.selectOne(new LambdaQueryWrapper<Store>().eq(Store::getStoreName, storeName)));
    }

    /**
     * 按会员查店铺（一个会员最多一个店铺）。
     *
     * @param memberId 会员主键
     * @return 店铺（不存在时为空）
     */
    public Optional<Store> findByMemberId(String memberId) {
        return Optional.ofNullable(storeMapper.selectOne(
                new LambdaQueryWrapper<Store>().eq(Store::getMemberId, memberId).last("limit 1")));
    }

    /**
     * 查所有营业中的店铺。
     *
     * @param openStatus 营业状态
     * @return 店铺列表
     */
    public List<Store> listOpen(String openStatus) {
        return storeMapper.selectList(new LambdaQueryWrapper<Store>().eq(Store::getStoreDisable, openStatus));
    }

    /**
     * 查所有「未删除且营业中」的店铺（重建店员时用）。
     *
     * @param openStatus 营业状态
     * @return 店铺列表
     */
    public List<Store> listOpenNotDeleted(String openStatus) {
        return storeMapper.selectList(
                new LambdaQueryWrapper<Store>().eq(Store::getDeleteFlag, false).eq(Store::getStoreDisable, openStatus));
    }

    /**
     * 改店铺营业状态（关店/开店）。
     *
     * @param storeId 店铺主键
     * @param status  目标状态
     * @return 影响行数
     */
    public int updateStoreDisable(String storeId, String status) {
        return storeMapper.update(
                null, new LambdaUpdateWrapper<Store>().eq(Store::getId, storeId).set(Store::getStoreDisable, status));
    }

    /**
     * 回写店铺商品数。
     *
     * @param storeId 店铺主键
     * @param num     商品数
     * @return 影响行数
     */
    public int updateGoodsNum(String storeId, Long num) {
        return storeMapper.update(
                null,
                new LambdaUpdateWrapper<Store>().set(Store::getGoodsNum, num).eq(Store::getId, storeId));
    }
}
