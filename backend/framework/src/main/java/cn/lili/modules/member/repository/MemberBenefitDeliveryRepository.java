package cn.lili.modules.member.repository;

import cn.lili.modules.member.entity.dos.MemberBenefitDelivery;
import cn.lili.modules.member.mapper.MemberBenefitDeliveryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * MemberBenefitDelivery 数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class MemberBenefitDeliveryRepository {

    private final MemberBenefitDeliveryMapper memberBenefitDeliveryMapper;

    /**
     * 按主键游标扫描「待发放 / 失败未超次数」的记录（定时补发）。
     *
     * @param cursor    上次处理到的最大主键
     * @param maxAttempts 最大重试次数
     * @param limit     单批大小
     * @return 待发放记录
     */
    public java.util.List<MemberBenefitDelivery> listPendingAfterId(String cursor, int maxAttempts, int limit) {
        return memberBenefitDeliveryMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MemberBenefitDelivery>()
                        .in(MemberBenefitDelivery::getStatus, "PENDING", "FAILED")
                        .lt(MemberBenefitDelivery::getAttempts, maxAttempts)
                        .gt(MemberBenefitDelivery::getId, cursor)
                        .orderByAsc(MemberBenefitDelivery::getId)
                        .last("limit " + limit));
    }
}
