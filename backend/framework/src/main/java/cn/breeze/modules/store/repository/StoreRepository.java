package cn.breeze.modules.store.repository;

import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.modules.store.mapper.StoreMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 店铺（主体）数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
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

    /**
     * 按搜索条件分页查店铺（联表视角，走 mapper 自定义 SQL）。
     *
     * @param page   分页参数
     * @param params 搜索条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<cn.breeze.modules.store.entity.vos.StoreVO> pageStores(
            com.baomidou.mybatisplus.core.metadata.IPage<cn.breeze.modules.store.entity.vos.StoreVO> page,
            cn.breeze.modules.store.entity.vos.StoreSearchParams params) {
        return storeMapper.getStoreList(page, params.queryWrapper());
    }

    /**
     * 查当前店铺详情视图（含店铺信息与详情）。
     *
     * @param storeId 店铺 ID
     * @return 店铺视图
     */
    public cn.breeze.modules.store.entity.vos.StoreVO findStoreVO(String storeId) {
        return storeMapper.getStoreDetail(storeId);
    }

    /**
     * 查指定状态的全部店铺（定时任务/群发用）。
     *
     * @param status 店铺状态
     * @return 店铺列表
     */
    public java.util.List<Store> listByStatus(String status) {
        return storeMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Store>()
                .eq(Store::getStoreDisable, status));
    }

    /**
     * 更新店铺三项评分（描述/物流/服务）。
     *
     * @param storeId          店铺 ID
     * @param descriptionScore 描述评分（字符串形式，沿用评分 VO 的类型）
     * @param deliveryScore    物流评分
     * @param serviceScore     服务评分
     * @return 受影响行数
     */
    public int updateRatings(String storeId, String descriptionScore, String deliveryScore, String serviceScore) {
        return storeMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<Store>lambdaUpdate()
                        .eq(Store::getId, storeId)
                        .set(Store::getDescriptionScore, descriptionScore)
                        .set(Store::getDeliveryScore, deliveryScore)
                        .set(Store::getServiceScore, serviceScore));
    }

    /**
     * 按主键集合批量查店铺。
     *
     * @param ids 主键集合
     * @return 店铺列表
     */
    public java.util.List<Store> listByIds(java.util.Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return java.util.List.of();
        }
        return storeMapper.selectByIds(ids);
    }

    /**
     * 按主键查询店铺。
     *
     * @param id 主键
     * @return 店铺（不存在时为空）
     */
    public Optional<Store> findById(String id) {
        return Optional.ofNullable(storeMapper.selectById(id));
    }

    /**
     * 新增店铺。
     *
     * @param store 店铺
     * @return 是否成功
     */
    public boolean insert(Store store) {
        return storeMapper.insert(store) > 0;
    }

    /**
     * 按主键更新店铺。
     *
     * @param store 店铺
     * @return 是否成功
     */
    public boolean updateById(Store store) {
        return storeMapper.updateById(store) > 0;
    }

    /**
     * 按主键更新店铺收藏数。
     *
     * @param storeId 店铺 ID
     * @param num     收藏数
     * @return 受影响行数
     */
    public void updateCollection(String storeId, Integer num) {
        storeMapper.updateCollection(storeId, num);
    }
}
