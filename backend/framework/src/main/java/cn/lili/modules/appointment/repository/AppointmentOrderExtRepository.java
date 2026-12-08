package cn.lili.modules.appointment.repository;

import cn.lili.modules.appointment.entity.dos.AppointmentOrderExt;
import cn.lili.modules.appointment.mapper.AppointmentOrderExtMapper;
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
