package cn.breeze.modules.im.repository;

import cn.breeze.modules.im.entity.dos.Seat;
import cn.breeze.modules.im.entity.dos.SeatSetting;
import cn.breeze.modules.im.mapper.SeatMapper;
import cn.breeze.modules.im.mapper.SeatSettingMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 坐席与其设置的数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class SeatRepository {

    private final SeatMapper seatMapper;
    private final SeatSettingMapper seatSettingMapper;

    /**
     * 查某租户（店铺）下的全部坐席。
     *
     * @param tenantId 租户主键
     * @return 坐席列表
     */
    public List<Seat> listByTenantId(String tenantId) {
        return seatMapper.selectList(new LambdaQueryWrapper<Seat>().eq(Seat::getTenantId, tenantId));
    }

    /**
     * 按用户名查坐席（登录/快捷登录用）。
     *
     * <p>沿用 `selectOne`：用户名重复属于数据错误，这里暴露而不是随机取一条，
     * 否则会出现「两个坐席共用一个账号，互相顶掉登录态」。
     *
     * @param username 用户名
     * @return 坐席（不存在时为空）
     */
    public Optional<Seat> findByUsername(String username) {
        return Optional.ofNullable(
                seatMapper.selectOne(new LambdaQueryWrapper<Seat>().eq(Seat::getUsername, username)));
    }

    /**
     * 查某租户（店铺）的坐席设置。
     *
     * <p>设置是按**租户**而不是按坐席存的：一个店铺一套欢迎语/自动回复。
     *
     * @param tenantId 租户主键
     * @return 设置（不存在时为空）
     */
    /**
     * 按主键查坐席设置。
     *
     * @param id 主键
     * @return 设置（不存在时为空）
     */
    public Optional<SeatSetting> findSettingById(String id) {
        return Optional.ofNullable(seatSettingMapper.selectById(id));
    }

    /**
     * 新增坐席设置。
     *
     * @param seatSetting 设置
     * @return 是否成功
     */
    public boolean insertSetting(SeatSetting seatSetting) {
        return seatSettingMapper.insert(seatSetting) > 0;
    }

    /**
     * 按主键更新坐席设置。
     *
     * @param seatSetting 设置
     * @return 是否成功
     */
    public boolean updateSetting(SeatSetting seatSetting) {
        return seatSettingMapper.updateById(seatSetting) > 0;
    }

    public Optional<SeatSetting> findSettingByTenantId(String tenantId) {
        return Optional.ofNullable(seatSettingMapper.selectOne(
                new LambdaQueryWrapper<SeatSetting>().eq(SeatSetting::getTenantId, tenantId)));
    }
}
