package cn.lili.modules.appointment.repository;

import cn.lili.common.vo.PageVO;
import cn.lili.modules.appointment.entity.dos.AppointmentServiceStaff;
import cn.lili.modules.appointment.mapper.AppointmentServiceStaffMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 预约服务技师数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
@Repository
@RequiredArgsConstructor
public class AppointmentStaffRepository {

    /** 技师启用状态 */
    private static final String STATUS_ENABLED = "ENABLED";

    private final AppointmentServiceStaffMapper serviceStaffMapper;

    /**
     * 店铺技师分页（未删除，按排序号升序、创建时间倒序）。
     *
     * @param storeId 店铺 ID
     * @param page    分页参数
     * @return 技师分页
     */
    public IPage<AppointmentServiceStaff> pageByStore(String storeId, PageVO page) {
        return serviceStaffMapper.selectPage(
                new Page<>(page.getPageNumber(), page.getPageSize()),
                new LambdaQueryWrapper<AppointmentServiceStaff>()
                        .eq(AppointmentServiceStaff::getStoreId, storeId)
                        .eq(AppointmentServiceStaff::getDeleteFlag, false)
                        .orderByAsc(AppointmentServiceStaff::getSortOrder)
                        .orderByDesc(AppointmentServiceStaff::getCreateTime));
    }

    /**
     * 按店铺 + 店员用户查技师（换绑时取占用记录）。
     *
     * @param storeId     店铺 ID
     * @param clerkUserId 店员用户 ID
     * @return 技师（不存在时为空）
     */
    public Optional<AppointmentServiceStaff> findByClerk(String storeId, String clerkUserId) {
        List<AppointmentServiceStaff> found =
                serviceStaffMapper.selectList(new LambdaQueryWrapper<AppointmentServiceStaff>()
                        .eq(AppointmentServiceStaff::getStoreId, storeId)
                        .eq(AppointmentServiceStaff::getClerkUserId, clerkUserId)
                        .last("LIMIT 1"));
        return found.isEmpty() ? Optional.empty() : Optional.of(found.get(0));
    }

    /**
     * 店铺启用的技师列表。
     *
     * @param storeId 店铺 ID
     * @return 技师列表
     */
    public List<AppointmentServiceStaff> listEnabled(String storeId) {
        return serviceStaffMapper.selectList(new LambdaQueryWrapper<AppointmentServiceStaff>()
                .eq(AppointmentServiceStaff::getStoreId, storeId)
                .eq(AppointmentServiceStaff::getStatus, STATUS_ENABLED)
                .eq(AppointmentServiceStaff::getDeleteFlag, false)
                .orderByAsc(AppointmentServiceStaff::getSortOrder)
                .orderByDesc(AppointmentServiceStaff::getCreateTime));
    }
}
