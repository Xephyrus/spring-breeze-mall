package cn.lili.modules.store.repository;

import cn.lili.modules.store.entity.dos.StoreDetail;
import cn.lili.modules.store.mapper.StoreDetailMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Date;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 店铺详情（含发货/售后地址、结算日）数据访问。
 *
 * <p>两个地址更新的字段集合是**固定 5 个**（名称、手机、地址 ID、地址路径、详细地址）：
 * 少写一个就会出现「改了收货人但手机还是旧的」这类半更新，所以方法签名把 5 个字段都列出来，
 * **不接受 web 层的 DTO**——数据层不该认识 controller 的入参类型。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class StoreDetailRepository {

    private final StoreDetailMapper storeDetailMapper;

    /**
     * 按店铺查详情。
     *
     * @param storeId 店铺主键
     * @return 详情（不存在时为空）
     */
    public Optional<StoreDetail> findByStoreId(String storeId) {
        return Optional.ofNullable(storeDetailMapper.selectOne(
                new LambdaQueryWrapper<StoreDetail>().eq(StoreDetail::getStoreId, storeId)));
    }

    /**
     * 设置店铺结算日（开店审核通过时初始化）。
     *
     * @param storeId  店铺主键
     * @param settleDay 结算日
     * @return 影响行数
     */
    public int markSettlementDay(String storeId, Date settleDay) {
        return storeDetailMapper.update(
                null,
                new LambdaUpdateWrapper<StoreDetail>()
                        .eq(StoreDetail::getStoreId, storeId)
                        .set(StoreDetail::getSettlementDay, settleDay));
    }

    /**
     * 更新发货地址（5 个字段必须一起写）。
     *
     * @param storeId   店铺主键
     * @param name      发货人
     * @param mobile    发货人手机
     * @param addressId 地址 ID
     * @param path      地址路径
     * @param detail    详细地址
     * @return 影响行数
     */
    public int updateSalesConsignor(
            String storeId, String name, String mobile, String addressId, String path, String detail) {
        return storeDetailMapper.update(
                null,
                new LambdaUpdateWrapper<StoreDetail>()
                        .eq(StoreDetail::getStoreId, storeId)
                        .set(StoreDetail::getSalesConsignorName, name)
                        .set(StoreDetail::getSalesConsignorMobile, mobile)
                        .set(StoreDetail::getSalesConsignorAddressId, addressId)
                        .set(StoreDetail::getSalesConsignorAddressPath, path)
                        .set(StoreDetail::getSalesConsignorDetail, detail));
    }

    /**
     * 更新售后收货地址（5 个字段必须一起写）。
     *
     * @param storeId   店铺主键
     * @param name      收货人
     * @param mobile    收货人手机
     * @param addressId 地址 ID
     * @param path      地址路径
     * @param detail    详细地址
     * @return 影响行数
     */
    public int updateSalesConsignee(
            String storeId, String name, String mobile, String addressId, String path, String detail) {
        return storeDetailMapper.update(
                null,
                new LambdaUpdateWrapper<StoreDetail>()
                        .eq(StoreDetail::getStoreId, storeId)
                        .set(StoreDetail::getSalesConsigneeName, name)
                        .set(StoreDetail::getSalesConsigneeMobile, mobile)
                        .set(StoreDetail::getSalesConsigneeAddressId, addressId)
                        .set(StoreDetail::getSalesConsigneeAddressPath, path)
                        .set(StoreDetail::getSalesConsigneeDetail, detail));
    }

    /**
     * 按店铺主键用实体整字段更新详情（调用方只填要改的字段）。
     *
     * @param storeDetail 详情实体（需带 storeId）
     * @return 影响行数
     */
    public int updateByStoreId(StoreDetail storeDetail) {
        return storeDetailMapper.update(
                storeDetail,
                new LambdaUpdateWrapper<StoreDetail>().eq(StoreDetail::getStoreId, storeDetail.getStoreId()));
    }
}
