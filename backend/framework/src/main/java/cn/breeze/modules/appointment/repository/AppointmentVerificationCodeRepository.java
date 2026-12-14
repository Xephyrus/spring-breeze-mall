package cn.breeze.modules.appointment.repository;

import cn.breeze.modules.appointment.entity.dos.AppointmentVerificationCode;
import cn.breeze.modules.appointment.entity.enums.AppointmentVerificationCodeStatusEnum;
import cn.breeze.modules.appointment.mapper.AppointmentVerificationCodeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 预约核销码数据访问。
 *
 * <p>核销相关的状态流转（置为已核销 / 作废）都在这里用 **条件更新** 实现：
 * 只有状态仍是 UNUSED 的记录才会被改，返回值可以直接用来判断「是不是我抢到了这一次」。
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
@Repository
@RequiredArgsConstructor
public class AppointmentVerificationCodeRepository {

    private final AppointmentVerificationCodeMapper verificationCodeMapper;

    /**
     * 店铺下是否已存在该核销码（未删除）。
     *
     * @param storeId 店铺 ID
     * @param code    核销码
     * @return 存在返回 true
     */
    public boolean existsActiveCode(String storeId, String code) {
        Long count = verificationCodeMapper.selectCount(new LambdaQueryWrapper<AppointmentVerificationCode>()
                .eq(AppointmentVerificationCode::getStoreId, storeId)
                .eq(AppointmentVerificationCode::getCode, code.trim())
                .eq(AppointmentVerificationCode::getDeleteFlag, false));
        return count != null && count > 0;
    }

    /**
     * 店铺下是否已存在该核销码（**不过滤删除标记**，生成新码时用于避重）。
     *
     * @param storeId 店铺 ID
     * @param code    核销码
     * @return 存在返回 true
     */
    public boolean existsAnyCode(String storeId, String code) {
        Long count = verificationCodeMapper.selectCount(new LambdaQueryWrapper<AppointmentVerificationCode>()
                .eq(AppointmentVerificationCode::getStoreId, storeId)
                .eq(AppointmentVerificationCode::getCode, code));
        return count != null && count > 0;
    }

    /**
     * 按店铺 + 核销码取未删除的记录（只取一条，避免脏数据导致 selectOne 抛异常）。
     *
     * @param storeId 店铺 ID
     * @param code    核销码
     * @return 核销码记录（不存在时为空）
     */
    public Optional<AppointmentVerificationCode> findActiveByCode(String storeId, String code) {
        return Optional.ofNullable(
                verificationCodeMapper.selectOne(new LambdaQueryWrapper<AppointmentVerificationCode>()
                        .eq(AppointmentVerificationCode::getStoreId, storeId)
                        .eq(AppointmentVerificationCode::getCode, code.trim())
                        .eq(AppointmentVerificationCode::getDeleteFlag, false)
                        .last("LIMIT 1")));
    }

    /**
     * 抢占式核销：仅当状态仍为 UNUSED 时置为 USED。
     *
     * @param codeId    核销码主键
     * @param verifiedAt 核销时间
     * @param userId    核销人
     * @param withStaff 是否记录技师
     * @param staffId   技师 ID（withStaff=true 时生效）
     * @return 影响行数；0 表示已被别人核销
     */
    public int markUsed(String codeId, Date verifiedAt, String userId, boolean withStaff, String staffId) {
        return verificationCodeMapper.update(
                null,
                new LambdaUpdateWrapper<AppointmentVerificationCode>()
                        .eq(AppointmentVerificationCode::getId, codeId)
                        .eq(AppointmentVerificationCode::getStatus, AppointmentVerificationCodeStatusEnum.UNUSED.name())
                        .set(AppointmentVerificationCode::getStatus, AppointmentVerificationCodeStatusEnum.USED.name())
                        .set(AppointmentVerificationCode::getVerifiedTime, verifiedAt)
                        .set(AppointmentVerificationCode::getVerifiedByUserId, userId)
                        .set(withStaff, AppointmentVerificationCode::getStaffId, staffId));
    }

    /**
     * 作废订单下所有未核销的核销码。
     *
     * @param orderSn 订单编号
     * @return 影响行数
     */
    public int voidUnusedByOrderSn(String orderSn) {
        return verificationCodeMapper.update(
                null,
                new LambdaUpdateWrapper<AppointmentVerificationCode>()
                        .eq(AppointmentVerificationCode::getOrderSn, orderSn)
                        .eq(AppointmentVerificationCode::getStatus, AppointmentVerificationCodeStatusEnum.UNUSED.name())
                        .set(
                                AppointmentVerificationCode::getStatus,
                                AppointmentVerificationCodeStatusEnum.VOIDED.name()));
    }

    /**
     * 订单下已被核销的核销码（用于校验「同一单只能由同一技师核销」）。
     *
     * @param orderSn 订单编号
     * @return 核销码列表
     */
    public List<AppointmentVerificationCode> listUsedByOrderSn(String orderSn) {
        return verificationCodeMapper.selectList(new LambdaQueryWrapper<AppointmentVerificationCode>()
                .eq(AppointmentVerificationCode::getOrderSn, orderSn)
                .eq(AppointmentVerificationCode::getStatus, AppointmentVerificationCodeStatusEnum.USED.name())
                .eq(AppointmentVerificationCode::getDeleteFlag, false));
    }

    /**
     * 订单下未删除的核销码总数。
     *
     * @param orderSn 订单编号
     * @return 数量
     */
    public long countActiveByOrderSn(String orderSn) {
        Long count = verificationCodeMapper.selectCount(new LambdaQueryWrapper<AppointmentVerificationCode>()
                .eq(AppointmentVerificationCode::getOrderSn, orderSn)
                .eq(AppointmentVerificationCode::getDeleteFlag, false));
        return count == null ? 0L : count;
    }

    /**
     * 订单下未删除且未核销的核销码数量。
     *
     * @param orderSn 订单编号
     * @return 数量
     */
    public long countActiveUnusedByOrderSn(String orderSn) {
        Long count = verificationCodeMapper.selectCount(new LambdaQueryWrapper<AppointmentVerificationCode>()
                .eq(AppointmentVerificationCode::getOrderSn, orderSn)
                .eq(AppointmentVerificationCode::getStatus, AppointmentVerificationCodeStatusEnum.UNUSED.name())
                .eq(AppointmentVerificationCode::getDeleteFlag, false));
        return count == null ? 0L : count;
    }

    /**
     * 订单下全部核销码（按序号升序）。
     *
     * @param orderSn 订单编号
     * @return 核销码列表
     */
    public List<AppointmentVerificationCode> listByOrderSn(String orderSn) {
        return verificationCodeMapper.selectList(new LambdaQueryWrapper<AppointmentVerificationCode>()
                .eq(AppointmentVerificationCode::getOrderSn, orderSn)
                .eq(AppointmentVerificationCode::getDeleteFlag, false)
                .orderByAsc(AppointmentVerificationCode::getSeqNo));
    }
}
