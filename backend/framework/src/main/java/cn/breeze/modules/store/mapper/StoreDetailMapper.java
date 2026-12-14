package cn.breeze.modules.store.mapper;

import cn.breeze.modules.store.entity.dos.StoreDetail;
import cn.breeze.modules.store.entity.dto.StoreAfterSaleAddressDTO;
import cn.breeze.modules.store.entity.dto.StoreDeliverGoodsAddressDTO;
import cn.breeze.modules.store.entity.dto.StoreSettlementDay;
import cn.breeze.modules.store.entity.vos.StoreBasicInfoVO;
import cn.breeze.modules.store.entity.vos.StoreDetailVO;
import cn.breeze.modules.store.entity.vos.StoreOtherVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.Date;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 店铺详细数据处理层
 *
 * @author pikachu
 * @since 2020-03-07 09:18:56
 */
public interface StoreDetailMapper extends BaseMapper<StoreDetail> {

    /**
     * 获取店铺详情VO
     *
     * @param storeId 店铺ID
     * @return 店铺详情VO
     */
    @Select(
            "select s.store_logo,s.member_name,s.store_name,s.store_disable,s.self_operated,s.store_address_detail,s.store_address_path,s.store_address_id_path,s.store_center,s.store_desc,s.yzf_sign,s.yzf_mp_sign,s.create_time,"
                    + "d.* from breeze_store s inner join breeze_store_detail d on s.id=d.store_id where s.id=#{storeId}")
    StoreDetailVO getStoreDetail(String storeId);

    /**
     * 根据客户ID获取店铺详情
     *
     * @param memberId 客户ID
     * @return 店铺详情
     */
    @Select(
            "select s.member_name,s.store_name,s.store_disable,s.self_operated,s.store_center,s.store_logo,s.store_desc,s.store_address_detail,s.store_address_path,s.store_address_id_path,s.create_time,d.* "
                    + "from breeze_store s inner join breeze_store_detail d on s.id=d.store_id where s.member_id=#{memberId}")
    StoreDetailVO getStoreDetailByMemberId(String memberId);

    /**
     * 获取店铺基础信息DTO
     *
     * @param storeId 店铺ID
     * @return 店铺基础信息DTO
     */
    @Select("SELECT s.id as storeId,s.* FROM breeze_store s WHERE s.id=#{storeId}")
    StoreBasicInfoVO getStoreBasicInfoDTO(String storeId);

    /**
     * 获取店铺售后地址DTO
     *
     * @param storeId 店铺ID
     * @return 店铺售后地址DTO
     */
    @Select(
            "select s.sales_consignee_name,s.sales_consignee_mobile,s.sales_consignee_address_id,s.sales_consignee_address_path,s.sales_consignee_detail "
                    + "from breeze_store_detail s  where s.store_id=#{storeId}")
    StoreAfterSaleAddressDTO getStoreAfterSaleAddressDTO(String storeId);

    /**
     * 获取待结算店铺列表
     *
     * @param day 结算日
     * @return 待结算店铺列表
     */
    @Select("SELECT store_id,settlement_day FROM breeze_store_detail "
            + "WHERE settlement_cycle LIKE concat(#{day},',%')  "
            + "OR settlement_cycle LIKE concat('%,',#{day},',%') "
            + "OR settlement_cycle LIKE concat('%,',#{day})"
            + "OR settlement_cycle = #{day}")
    List<StoreSettlementDay> getSettlementStore(int day);

    /**
     * 修改店铺的结算日
     *
     * @param storeId  店铺ID
     * @param dateTime 结算日
     */
    @Update("UPDATE breeze_store_detail SET settlement_day=#{dateTime} WHERE store_id=#{storeId}")
    void updateSettlementDay(String storeId, Date dateTime);

    /**
     * 条件推进结算日：只有当前结算日仍是读取时的旧值才更新。
     *
     * <p>多个实例/手工触发同时跑结算任务时，只有抢到这次更新的实例才去生成结算单，
     * 避免同一周期生成两张结算单。
     *
     * @param storeId  店铺ID
     * @param oldDay   读取到的旧结算日
     * @param dateTime 新的结算日
     * @return 影响行数，0 表示已被别的实例推进
     */
    @Update("UPDATE breeze_store_detail SET settlement_day=#{dateTime} WHERE store_id=#{storeId} "
            + "AND (settlement_day = #{oldDay} OR (settlement_day IS NULL AND #{oldDay} IS NULL))")
    int updateSettlementDayIfUnchanged(
            @Param("storeId") String storeId, @Param("oldDay") java.util.Date oldDay, @Param("dateTime") Date dateTime);

    /**
     * 回滚结算日：仅当结算日仍是被本实例推进后的值时才回退，避免覆盖后续正常推进。
     *
     * @param storeId    店铺ID
     * @param claimedDay 本实例推进后的结算日
     * @param oldDay     需要恢复的旧结算日
     * @return 影响行数
     */
    @Update(
            "UPDATE breeze_store_detail SET settlement_day=#{oldDay} WHERE store_id=#{storeId} AND settlement_day=#{claimedDay}")
    int revertSettlementDay(
            @Param("storeId") String storeId,
            @Param("claimedDay") Date claimedDay,
            @Param("oldDay") java.util.Date oldDay);

    /**
     * 查看店铺营业执照信息
     * @param storeId 店铺ID
     * @return 店铺营业执照
     */
    @Select("SELECT * FROM breeze_store_detail WHERE store_id=#{storeId}")
    StoreOtherVO getLicencePhoto(String storeId);

    /***
     * 获取店铺发货地址
     * @param storeId 店铺ID
     * @return 店铺发货地址DTO
     */
    @Select(
            "select s.sales_consignor_name,s.sales_consignor_mobile,s.sales_consignor_address_id,s.sales_consignor_address_path,s.sales_consignor_detail "
                    + "from breeze_store_detail s  where s.store_id=#{storeId}")
    StoreDeliverGoodsAddressDTO getStoreDeliverGoodsAddressDto(String storeId);
}
