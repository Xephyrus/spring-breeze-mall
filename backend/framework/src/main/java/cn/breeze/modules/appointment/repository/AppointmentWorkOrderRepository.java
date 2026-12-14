package cn.breeze.modules.appointment.repository;

import cn.breeze.common.utils.DateUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.appointment.entity.dos.AppointmentWorkOrder;
import cn.breeze.modules.appointment.entity.dto.search.AppointmentWorkOrderSearchParams;
import cn.breeze.modules.appointment.entity.enums.AppointmentWorkOrderStatusEnum;
import cn.breeze.modules.appointment.mapper.AppointmentWorkOrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 预约工单数据访问。
 *
 * <p>查询条件集中在这里：工单分页的可选筛选（店铺/状态/单号/服务方式/会员/预约日期区间）
 * 原来散在 {@code AppointmentWorkOrderSupport} 里，改条件要翻业务代码。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}：方法名描述意图，
 * 不对外暴露 Wrapper；读返回实体/分页，写返回 void。
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
@Repository
@RequiredArgsConstructor
public class AppointmentWorkOrderRepository {

    private final AppointmentWorkOrderMapper workOrderMapper;

    /**
     * 工单分页。
     *
     * @param params       查询条件
     * @param managerScope 是否管理端全局视角（false 时按店铺收口）
     * @return 工单分页
     */
    public IPage<AppointmentWorkOrder> page(AppointmentWorkOrderSearchParams params, boolean managerScope) {
        Page<AppointmentWorkOrder> page = new Page<>(params.getPageNumber(), params.getPageSize());
        LambdaQueryWrapper<AppointmentWorkOrder> wrapper = new LambdaQueryWrapper<AppointmentWorkOrder>()
                .eq(AppointmentWorkOrder::getDeleteFlag, false)
                .orderByDesc(AppointmentWorkOrder::getCreateTime);
        if (!managerScope && Strings.isNotBlank(params.getStoreId())) {
            wrapper.eq(AppointmentWorkOrder::getStoreId, params.getStoreId());
        }
        if ("OPEN".equals(params.getServiceStatus())) {
            wrapper.in(AppointmentWorkOrder::getServiceStatus, AppointmentWorkOrderStatusEnum.unfinishedNames());
        } else if (Strings.isNotBlank(params.getServiceStatus())) {
            wrapper.eq(AppointmentWorkOrder::getServiceStatus, params.getServiceStatus());
        }
        if (Strings.isNotBlank(params.getWorkOrderSn())) {
            wrapper.like(AppointmentWorkOrder::getWorkOrderSn, params.getWorkOrderSn());
        }
        if (Strings.isNotBlank(params.getOrderSn())) {
            wrapper.like(AppointmentWorkOrder::getOrderSn, params.getOrderSn());
        }
        if (Strings.isNotBlank(params.getServiceMode())) {
            wrapper.eq(AppointmentWorkOrder::getServiceMode, params.getServiceMode());
        }
        if (Strings.isNotBlank(params.getMemberId())) {
            wrapper.eq(AppointmentWorkOrder::getMemberId, params.getMemberId());
        }
        if (params.getAppointmentDateStart() != null) {
            wrapper.ge(AppointmentWorkOrder::getAppointmentTime, params.getAppointmentDateStart());
        }
        if (params.getAppointmentDateEnd() != null) {
            wrapper.le(AppointmentWorkOrder::getAppointmentTime, DateUtil.endOfDay(params.getAppointmentDateEnd()));
        }
        return workOrderMapper.selectPage(page, wrapper);
    }

    /**
     * 查店铺下未删除的工单（用于状态统计）。
     *
     * @param storeId 店铺 ID
     * @return 工单列表
     */
    public List<AppointmentWorkOrder> listActiveByStore(String storeId) {
        return workOrderMapper.selectList(new LambdaQueryWrapper<AppointmentWorkOrder>()
                .eq(AppointmentWorkOrder::getStoreId, storeId)
                .eq(AppointmentWorkOrder::getDeleteFlag, false));
    }

    /**
     * 按状态集合查未删除工单。
     *
     * @param statuses 状态集合
     * @return 工单列表
     */
    public List<AppointmentWorkOrder> listActiveByStatuses(java.util.Collection<String> statuses) {
        if (statuses == null || statuses.isEmpty()) {
            return List.of();
        }
        return workOrderMapper.selectList(new LambdaQueryWrapper<AppointmentWorkOrder>()
                .in(AppointmentWorkOrder::getServiceStatus, statuses)
                .eq(AppointmentWorkOrder::getDeleteFlag, false));
    }

    /**
     * 按订单编号把工单状态改成指定值（退款完结等场景）。
     *
     * @param orderSn 订单编号
     * @param status  目标状态
     * @return 影响行数
     */
    public int updateStatusByOrderSn(String orderSn, String status) {
        return workOrderMapper.update(
                null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<AppointmentWorkOrder>()
                        .eq(AppointmentWorkOrder::getOrderSn, orderSn)
                        .set(AppointmentWorkOrder::getServiceStatus, status));
    }

    /**
     * 某订单是否已有工单（**不过滤删除标记**）。
     *
     * @param orderSn 订单编号
     * @return 存在返回 true
     */
    public boolean existsByOrderSn(String orderSn) {
        Long count = workOrderMapper.selectCount(
                new LambdaQueryWrapper<AppointmentWorkOrder>().eq(AppointmentWorkOrder::getOrderSn, orderSn));
        return count != null && count > 0;
    }

    /**
     * 按订单编号批量查未删除工单。
     *
     * @param orderSns 订单编号集合
     * @return 工单列表
     */
    public List<AppointmentWorkOrder> listActiveByOrderSns(java.util.Collection<String> orderSns) {
        if (orderSns == null || orderSns.isEmpty()) {
            return List.of();
        }
        return workOrderMapper.selectList(new LambdaQueryWrapper<AppointmentWorkOrder>()
                .in(AppointmentWorkOrder::getOrderSn, orderSns)
                .eq(AppointmentWorkOrder::getDeleteFlag, false));
    }

    /**
     * 按订单编号查工单（**不过滤删除标记**，用于详情展示的历史数据）。
     *
     * @param orderSn 订单编号
     * @return 工单（不存在时为空）
     */
    public Optional<AppointmentWorkOrder> findByOrderSn(String orderSn) {
        return Optional.ofNullable(workOrderMapper.selectOne(new LambdaQueryWrapper<AppointmentWorkOrder>()
                .eq(AppointmentWorkOrder::getOrderSn, orderSn)
                .eq(AppointmentWorkOrder::getDeleteFlag, false)));
    }

    /**
     * 按订单编号查未删除的工单。
     *
     * @param orderSn 订单编号
     * @return 工单（不存在时为空）
     */
    public Optional<AppointmentWorkOrder> findActiveByOrderSn(String orderSn) {
        return Optional.ofNullable(workOrderMapper.selectOne(new LambdaQueryWrapper<AppointmentWorkOrder>()
                .eq(AppointmentWorkOrder::getOrderSn, orderSn)
                .eq(AppointmentWorkOrder::getDeleteFlag, false)));
    }
}
