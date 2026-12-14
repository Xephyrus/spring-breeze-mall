package cn.breeze.modules.appointment.repository;

import cn.breeze.modules.appointment.entity.dos.AppointmentOrderExt;
import cn.breeze.modules.appointment.mapper.AppointmentOrderExtMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 预约订单扩展数据访问（订单号 ↔ 商品/服务模式/表单等预约专属字段）。
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
@Repository
@RequiredArgsConstructor
public class AppointmentOrderExtRepository {

    private final AppointmentOrderExtMapper orderExtMapper;

    /**
     * 按订单号查预约扩展（**不过滤删除标记**，用于结账上下文回放）。
     *
     * @param orderSn 订单编号
     * @return 扩展记录（不存在时为空）
     */
    public Optional<AppointmentOrderExt> findByOrderSnIncludingDeleted(String orderSn) {
        return Optional.ofNullable(orderExtMapper.selectOne(
                new LambdaQueryWrapper<AppointmentOrderExt>().eq(AppointmentOrderExt::getOrderSn, orderSn)));
    }

    /**
     * 某订单是否存在预约扩展（**不过滤删除标记**）。
     *
     * @param orderSn 订单编号
     * @return 存在返回 true
     */
    public boolean existsByOrderSn(String orderSn) {
        Long count = orderExtMapper.selectCount(
                new LambdaQueryWrapper<AppointmentOrderExt>().eq(AppointmentOrderExt::getOrderSn, orderSn));
        return count != null && count > 0;
    }

    /**
     * 全部未删除的预约扩展（到期扫描等批处理场景）。
     *
     * @return 扩展列表
     */
    public java.util.List<AppointmentOrderExt> listAllActive() {
        return orderExtMapper.selectList(
                new LambdaQueryWrapper<AppointmentOrderExt>().eq(AppointmentOrderExt::getDeleteFlag, false));
    }

    /**
     * 店铺在日期区间内（按预约日）未删除的预约扩展。
     *
     * @param storeId 店铺 ID
     * @param start   起（含）
     * @param end     止（含）
     * @return 扩展列表
     */
    public java.util.List<AppointmentOrderExt> listActiveByStoreBetweenDates(
            String storeId, java.util.Date start, java.util.Date end) {
        return orderExtMapper.selectList(new LambdaQueryWrapper<AppointmentOrderExt>()
                .eq(AppointmentOrderExt::getStoreId, storeId)
                .eq(AppointmentOrderExt::getDeleteFlag, false)
                .ge(AppointmentOrderExt::getSlotDate, start)
                .le(AppointmentOrderExt::getSlotDate, end));
    }

    /**
     * 店铺某天的未删除预约扩展，按开始时间升序。
     *
     * @param storeId 店铺 ID
     * @param date    日期
     * @return 扩展列表
     */
    public java.util.List<AppointmentOrderExt> listActiveByStoreAndDate(String storeId, java.util.Date date) {
        return orderExtMapper.selectList(new LambdaQueryWrapper<AppointmentOrderExt>()
                .eq(AppointmentOrderExt::getStoreId, storeId)
                .eq(AppointmentOrderExt::getSlotDate, date)
                .eq(AppointmentOrderExt::getDeleteFlag, false)
                .orderByAsc(AppointmentOrderExt::getSlotStartTime));
    }

    /**
     * 按订单号查未删除的预约扩展。
     *
     * @param orderSn 订单编号
     * @return 扩展记录（不存在时为空）
     */
    public Optional<AppointmentOrderExt> findActiveByOrderSn(String orderSn) {
        return Optional.ofNullable(orderExtMapper.selectOne(new LambdaQueryWrapper<AppointmentOrderExt>()
                .eq(AppointmentOrderExt::getOrderSn, orderSn)
                .eq(AppointmentOrderExt::getDeleteFlag, false)));
    }
}
