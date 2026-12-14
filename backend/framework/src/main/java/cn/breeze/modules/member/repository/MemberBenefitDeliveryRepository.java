package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.MemberBenefitDelivery;
import cn.breeze.modules.member.mapper.MemberBenefitDeliveryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * MemberBenefitDelivery 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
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

    /**
     * 发放记录分页（后台管理端）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<MemberBenefitDelivery> pageMatching(
            com.baomidou.mybatisplus.core.metadata.IPage<MemberBenefitDelivery> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<MemberBenefitDelivery> wrapper) {
        return memberBenefitDeliveryMapper.selectPage(page, wrapper);
    }

    /**
     * 按主键查询发放记录。
     *
     * @param id 主键
     * @return 记录（不存在时为空）
     */
    public java.util.Optional<MemberBenefitDelivery> findById(String id) {
        return java.util.Optional.ofNullable(memberBenefitDeliveryMapper.selectById(id));
    }

    /**
     * 抢占一条待发放权益（插入 created 记录，靠唯一键防重复发放）。
     *
     * @param record 记录
     * @return 受影响行数
     */
    public int reserve(MemberBenefitDelivery record) {
        return memberBenefitDeliveryMapper.reserve(record);
    }

    /**
     * 行锁读取一条记录（发放前先锁住，避免并发重复处理）。
     *
     * @param id 主键
     * @return 记录
     */
    public MemberBenefitDelivery lock(String id) {
        return memberBenefitDeliveryMapper.lock(id);
    }

    /**
     * 更新发放记录。
     *
     * @param record 记录
     * @return 是否成功
     */
    public boolean updateById(MemberBenefitDelivery record) {
        return memberBenefitDeliveryMapper.updateById(record) > 0;
    }

    /**
     * 标记发放失败并记录原因。
     *
     * @param id    主键
     * @param error 失败原因
     */
    public void failed(String id, String error) {
        memberBenefitDeliveryMapper.failed(id, error);
    }
}
