package cn.breeze.modules.store.service;

import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.modules.store.entity.dos.StoreDetail;
import cn.breeze.modules.store.entity.dto.*;
import cn.breeze.modules.store.entity.vos.StoreBasicInfoVO;
import cn.breeze.modules.store.entity.vos.StoreDetailVO;
import cn.breeze.modules.store.entity.vos.StoreManagementCategoryVO;
import cn.breeze.modules.store.entity.vos.StoreOtherVO;
import java.util.Date;
import java.util.List;

/**
 * 店铺详细业务层
 *
 * @author pikachu
 * @since 2020-03-07 09:24:33
 */
public interface StoreDetailService {

    /**
     * 新增店铺详情。
     *
     * @param storeDetail 详情
     * @return 是否成功
     */
    boolean save(StoreDetail storeDetail);

    /**
     * 按主键查询详情。
     *
     * @param id 主键
     * @return 详情，不存在时返回 null
     */
    StoreDetail getById(String id);

    /**
     * 按主键更新详情。
     *
     * @param storeDetail 详情
     * @return 是否成功
     */
    boolean updateById(StoreDetail storeDetail);
    /**
     * 根据店铺ID获取店铺信息VO
     *
     * @param storeId 店铺ID
     * @return 店铺信息VO
     */
    StoreDetailVO getStoreDetailVO(String storeId);

    /**
     * 根据客户ID获取店铺信息VO
     *
     * @param memberId 客户ID
     * @return 店铺信息VO
     */
    StoreDetailVO getStoreDetailVOByMemberId(String memberId);

    /**
     * 根据店铺ID获取店铺信息DO
     *
     * @param storeId 店铺ID
     * @return 店铺信息DO
     */
    StoreDetail getStoreDetail(String storeId);

    /**
     * 修改商家设置
     *
     * @param storeSettingDTO 店铺设置信息
     * @return 店铺详情
     */
    Boolean editStoreSetting(StoreSettingDTO storeSettingDTO);

    /**
     * 获取店铺基本信息
     * 用于前端店铺信息展示
     *
     * @param storeId 店铺ID
     * @return 店铺基本信息
     */
    StoreBasicInfoVO getStoreBasicInfoDTO(String storeId);

    /**
     * 获取当前登录店铺售后收件地址
     *
     * @return 店铺售后收件地址
     */
    StoreAfterSaleAddressDTO getStoreAfterSaleAddressDTO();

    /**
     * 获取某一个店铺的退货收件地址信息
     *
     * @param id 店铺ID
     * @return 店铺售后收件地址
     */
    StoreAfterSaleAddressDTO getStoreAfterSaleAddressDTO(String id);

    /**
     * 修改当前登录店铺售后收件地址
     *
     * @param storeAfterSaleAddressDTO 店铺售后DTO
     * @return 店铺售后收件地址
     */
    boolean editStoreAfterSaleAddressDTO(StoreAfterSaleAddressDTO storeAfterSaleAddressDTO);

    /**
     * 获取店铺经营范围
     *
     * @param storeId 店铺ID
     * @return 店铺经营范围
     */
    List<StoreManagementCategoryVO> goodsManagementCategory(String storeId);

    /**
     * 获取店铺其他信息
     *
     * @param storeId 店铺ID
     * @return 店铺其他信息
     */
    StoreOtherVO getStoreOtherVO(String storeId);

    /**
     * 更新店铺内所有商品信息
     *
     * @param store 店铺信息
     */
    void updateStoreGoodsInfo(Store store);

    /**
     * 修改店铺udesk字段设置
     *
     * @param merchantEuid 店铺客服信息
     */
    Boolean editMerchantEuid(String merchantEuid);

    /**
     * 获取待结算店铺列表
     *
     * @param day 结算日
     * @return 待结算店铺列表
     */
    List<StoreSettlementDay> getSettlementStore(int day);

    /**
     * 修改店铺的结算日
     *
     * @param storeId  店铺ID
     * @param dateTime 结算日
     */
    void updateSettlementDay(String storeId, Date dateTime);

    /**
     * 条件推进结算日，抢到推进权的实例才继续生成结算单。
     *
     * @param storeId  店铺ID
     * @param oldDay   读取到的旧结算日
     * @param newDay   新的结算日
     * @return true 表示本次推进成功
     */
    boolean claimSettlementDay(String storeId, java.util.Date oldDay, Date newDay);

    /**
     * 回滚结算日，结算单生成失败时保证下一轮还能补。
     *
     * @param storeId    店铺ID
     * @param claimedDay 本实例推进后的结算日
     * @param oldDay     需要恢复的旧结算日
     */
    void revertSettlementDay(String storeId, Date claimedDay, java.util.Date oldDay);

    /**
     * 获取当前登录店铺发件地址
     *
     * @return 店铺售后发件地址
     */
    StoreDeliverGoodsAddressDTO getStoreDeliverGoodsAddressDto();

    /**
     * 获取某一个店铺的发货寄件地址信息
     *
     * @param id 店铺ID
     * @return 店铺发件地址
     */
    StoreDeliverGoodsAddressDTO getStoreDeliverGoodsAddressDto(String id);

    /**
     * 修改当前登录店铺发件地址
     *
     * @param storeDeliverGoodsAddressDto 店铺发货信息DTO
     * @return 店铺售后发件地址
     */
    boolean editStoreDeliverGoodsAddressDTO(StoreDeliverGoodsAddressDTO storeDeliverGoodsAddressDto);
}
