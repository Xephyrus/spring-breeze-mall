package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.Commodity;
import cn.breeze.modules.goods.mapper.CommodityMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Commodity 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class CommodityRepository {

    private final CommodityMapper commodityMapper;

    /**
     * 判断该 SKU 是否已添加为直播商品。
     *
     * @param skuId SKU 主键
     * @return 是否已添加
     */
    public boolean existsBySkuId(String skuId) {
        return commodityMapper.selectCount(new LambdaQueryWrapper<Commodity>().eq(Commodity::getSkuId, skuId)) > 0;
    }

    /**
     * 按微信直播商品 ID + 店铺删除直播商品。
     *
     * @param liveGoodsId 微信直播商品 ID
     * @param storeId     店铺 ID
     * @return 影响行数
     */
    public int deleteByLiveGoodsIdAndStore(String liveGoodsId, String storeId) {
        return commodityMapper.delete(new LambdaQueryWrapper<Commodity>()
                .eq(Commodity::getLiveGoodsId, liveGoodsId)
                .eq(Commodity::getStoreId, storeId));
    }

    /**
     * 按微信直播商品 ID 更新审核状态。
     *
     * @param liveGoodsId 微信直播商品 ID
     * @param auditStatus 审核状态
     * @return 影响行数
     */
    public int updateAuditStatus(String liveGoodsId, String auditStatus) {
        return commodityMapper.update(
                null,
                new LambdaUpdateWrapper<Commodity>()
                        .eq(Commodity::getLiveGoodsId, liveGoodsId)
                        .set(Commodity::getAuditStatus, auditStatus));
    }

    /**
     * 查出待审核的直播间商品 ID。
     *
     * @return 商品 ID 列表
     */
    public java.util.List<String> listAuditCommodityIds() {
        return commodityMapper.getAuditCommodity();
    }

    /**
     * 直播间商品分页（联表视图，可按名称/审核状态/店铺过滤）。
     *
     * @param page        分页参数
     * @param name        商品名（模糊），可为空
     * @param auditStatus 审核状态，可为空
     * @param storeId     店铺 ID；为空表示不限制（平台端）
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<cn.breeze.modules.goods.entity.vos.CommodityVO>
            pageCommodityVOByFilter(
                    com.baomidou.mybatisplus.core.metadata.IPage<cn.breeze.modules.goods.entity.vos.CommodityVO> page,
                    String name,
                    String auditStatus,
                    String storeId) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<cn.breeze.modules.goods.entity.vos.CommodityVO>
                wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        wrapper.like(name != null, "c.name", name);
        wrapper.eq(auditStatus != null, "c.audit_status", auditStatus);
        wrapper.eq(storeId != null, "c.store_id", storeId);
        wrapper.orderByDesc("create_time");
        return commodityMapper.commodityVOList(page, wrapper);
    }

    /**
     * 直播间商品分页（联表视图）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<cn.breeze.modules.goods.entity.vos.CommodityVO> pageCommodityVO(
            com.baomidou.mybatisplus.core.metadata.IPage<cn.breeze.modules.goods.entity.vos.CommodityVO> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<cn.breeze.modules.goods.entity.vos.CommodityVO> wrapper) {
        return commodityMapper.commodityVOList(page, wrapper);
    }

    /**
     * 按直播间查商品。
     *
     * @param roomId 直播间 ID
     * @return 商品列表
     */
    public java.util.List<Commodity> listByRoomId(Integer roomId) {
        return commodityMapper.getCommodityByRoomId(roomId);
    }

    /**
     * 按直播间查商品 ID。
     *
     * @param roomId 直播间 ID
     * @return 商品 ID 列表
     */
    public java.util.List<String> listIdsByRoomId(Integer roomId) {
        return commodityMapper.getSimpleCommodityByRoomId(roomId);
    }

    /**
     * 新增直播间商品。
     *
     * @param commodity 商品
     * @return 是否成功
     */
    public boolean insert(Commodity commodity) {
        return commodityMapper.insert(commodity) > 0;
    }
}
