package cn.breeze.modules.store.repository;

import cn.breeze.modules.store.entity.dos.StoreDetail;
import cn.breeze.modules.store.mapper.StoreDetailMapper;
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
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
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
    /**
     * 新增店铺详情。
     *
     * @param storeDetail 详情
     * @return 是否成功
     */
    public boolean insert(StoreDetail storeDetail) {
        return storeDetailMapper.insert(storeDetail) > 0;
    }

    /**
     * 按主键查询详情。
     *
     * @param id 主键
     * @return 详情（不存在时为空）
     */
    public Optional<StoreDetail> findById(String id) {
        return Optional.ofNullable(storeDetailMapper.selectById(id));
    }

    /**
     * 按主键更新详情。
     *
     * @param storeDetail 详情
     * @return 是否成功
     */
    public boolean updateById(StoreDetail storeDetail) {
        return storeDetailMapper.updateById(storeDetail) > 0;
    }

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

    /**
     * 查店铺详情视图（联表：店铺 + 详情）。
     *
     * @param storeId 店铺 ID
     * @return 详情视图
     */
    public cn.breeze.modules.store.entity.vos.StoreDetailVO findStoreDetailVO(String storeId) {
        return storeDetailMapper.getStoreDetail(storeId);
    }

    /**
     * 按会员查店铺详情视图。
     *
     * @param memberId 会员 ID
     * @return 详情视图
     */
    public cn.breeze.modules.store.entity.vos.StoreDetailVO findStoreDetailVOByMemberId(String memberId) {
        return storeDetailMapper.getStoreDetailByMemberId(memberId);
    }

    /**
     * 查结算日等于指定值的店铺（定时结算用）。
     *
     * @param day 结算日
     * @return 店铺结算日列表
     */
    public java.util.List<cn.breeze.modules.store.entity.dto.StoreSettlementDay> listSettlementStores(int day) {
        return storeDetailMapper.getSettlementStore(day);
    }

    /**
     * 查店铺发货地址。
     *
     * @param storeId 店铺 ID
     * @return 发货地址
     */
    public cn.breeze.modules.store.entity.dto.StoreDeliverGoodsAddressDTO findDeliverGoodsAddress(String storeId) {
        return storeDetailMapper.getStoreDeliverGoodsAddressDto(storeId);
    }

    /**
     * 更新结算日。
     *
     * @param storeId 店铺 ID
     * @param day     新结算日
     */
    public void updateSettlementDay(String storeId, java.util.Date day) {
        storeDetailMapper.updateSettlementDay(storeId, day);
    }

    /**
     * 结算日条件更新：只有当库里仍是 oldDay 时才改成 newDay（抢占式，防并发重复结算）。
     *
     * @param storeId 店铺 ID
     * @param oldDay  期望的旧结算日
     * @param newDay  新结算日
     * @return 受影响行数
     */
    public int claimSettlementDay(String storeId, java.util.Date oldDay, java.util.Date newDay) {
        return storeDetailMapper.updateSettlementDayIfUnchanged(storeId, oldDay, newDay);
    }

    /**
     * 结算日回滚：从 claimedDay 还原成 oldDay。
     *
     * @param storeId    店铺 ID
     * @param claimedDay 已抢占的结算日
     * @param oldDay     要还原成的结算日
     */
    public void revertSettlementDay(String storeId, java.util.Date claimedDay, java.util.Date oldDay) {
        storeDetailMapper.revertSettlementDay(storeId, claimedDay, oldDay);
    }

    /**
     * 查店铺基本信息。
     *
     * @param storeId 店铺 ID
     * @return 基本信息
     */
    public cn.breeze.modules.store.entity.vos.StoreBasicInfoVO findBasicInfo(String storeId) {
        return storeDetailMapper.getStoreBasicInfoDTO(storeId);
    }

    /**
     * 查店铺售后地址。
     *
     * @param storeId 店铺 ID
     * @return 售后地址
     */
    public cn.breeze.modules.store.entity.dto.StoreAfterSaleAddressDTO findAfterSaleAddress(String storeId) {
        return storeDetailMapper.getStoreAfterSaleAddressDTO(storeId);
    }

    /**
     * 查店铺营业执照等信息。
     *
     * @param storeId 店铺 ID
     * @return 其它信息
     */
    public cn.breeze.modules.store.entity.vos.StoreOtherVO findLicencePhoto(String storeId) {
        return storeDetailMapper.getLicencePhoto(storeId);
    }
}
