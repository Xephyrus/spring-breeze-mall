package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.PaidMemberOrder;
import cn.breeze.modules.member.mapper.PaidMemberOrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 付费会员订单数据访问。
 *
 * <p>这一层只管「按什么条件找单」和「找到后锁不锁」，**不碰金额、不判状态、不算有效期**。
 * 金额校验、续费起算点、幂等判定都留在业务层，因为它们是业务规则，不是查询条件。
 *
 * <p>带 {@code lock...} 前缀的方法会拼 {@code FOR UPDATE}，**调用方必须处于事务中**，
 * 否则锁在语句结束时即释放。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class PaidMemberOrderRepository {

    private final PaidMemberOrderMapper paidMemberOrderMapper;

    /**
     * 查会员当前有效的已支付订单（一个会员同一时刻最多一份有效资格）。
     *
     * @param memberId 会员主键
     * @param now      当前时间
     * @return 有效订单（不存在时为空）
     */
    public Optional<PaidMemberOrder> findActiveByMember(String memberId, Date now) {
        return Optional.ofNullable(paidMemberOrderMapper.selectOne(new LambdaQueryWrapper<PaidMemberOrder>()
                .eq(PaidMemberOrder::getMemberId, memberId)
                .eq(PaidMemberOrder::getStatus, "PAID")
                .le(PaidMemberOrder::getStartTime, now)
                .gt(PaidMemberOrder::getEndTime, now)
                .orderByDesc(PaidMemberOrder::getStartTime)
                .last("limit 1")));
    }

    /**
     * 查会员最近一份已支付订单（用于展示「已过期，到期时间 X」）。
     *
     * @param memberId 会员主键
     * @return 订单（不存在时为空）
     */
    public Optional<PaidMemberOrder> findLatestPaidByMember(String memberId) {
        return Optional.ofNullable(paidMemberOrderMapper.selectOne(new LambdaQueryWrapper<PaidMemberOrder>()
                .eq(PaidMemberOrder::getMemberId, memberId)
                .eq(PaidMemberOrder::getStatus, "PAID")
                .orderByDesc(PaidMemberOrder::getEndTime)
                .last("limit 1")));
    }

    /**
     * 按「会员 + 请求号」查单（购买幂等：同一请求号只产生一单）。
     *
     * @param memberId  会员主键
     * @param requestId 客户端请求号
     * @return 订单（不存在时为空）
     */
    public Optional<PaidMemberOrder> findByMemberAndRequestId(String memberId, String requestId) {
        return Optional.ofNullable(paidMemberOrderMapper.selectOne(new LambdaQueryWrapper<PaidMemberOrder>()
                .eq(PaidMemberOrder::getMemberId, memberId)
                .eq(PaidMemberOrder::getRequestId, requestId)));
    }

    /**
     * 按单号查单（不校验归属，调用方负责）。
     *
     * @param sn 会员订单号
     * @return 订单（不存在时为空）
     */
    public Optional<PaidMemberOrder> findBySn(String sn) {
        return Optional.ofNullable(paidMemberOrderMapper.selectOne(
                new LambdaQueryWrapper<PaidMemberOrder>().eq(PaidMemberOrder::getSn, sn)));
    }

    /**
     * 按「单号 + 会员」加锁查单（买家取消：同时完成归属校验与行锁）。
     *
     * @param sn       会员订单号
     * @param memberId 会员主键
     * @return 订单（不存在或不属于该会员时为空）
     */
    public Optional<PaidMemberOrder> lockBySnAndMember(String sn, String memberId) {
        return Optional.ofNullable(paidMemberOrderMapper.selectOne(new LambdaQueryWrapper<PaidMemberOrder>()
                .eq(PaidMemberOrder::getSn, sn)
                .eq(PaidMemberOrder::getMemberId, memberId)
                .last("FOR UPDATE")));
    }

    /**
     * 按单号加锁查单（支付回调：渠道已扣款，不能再按会员归属拦住）。
     *
     * @param sn 会员订单号
     * @return 订单（不存在时为空）
     */
    public Optional<PaidMemberOrder> lockBySn(String sn) {
        return Optional.ofNullable(paidMemberOrderMapper.selectOne(new LambdaQueryWrapper<PaidMemberOrder>()
                .eq(PaidMemberOrder::getSn, sn)
                .last("FOR UPDATE")));
    }

    /**
     * 购买记录分页。
     *
     * @param page     分页参数
     * @param memberId 会员主键，空不限制
     * @param keyword  会员名模糊条件，空不限制
     * @param status   状态，空不限制
     * @return 分页结果
     */
    public IPage<PaidMemberOrder> pageOrders(
            IPage<PaidMemberOrder> page, String memberId, String keyword, String status) {
        return paidMemberOrderMapper.selectPage(
                page,
                new LambdaQueryWrapper<PaidMemberOrder>()
                        .eq(memberId != null && !memberId.isBlank(), PaidMemberOrder::getMemberId, memberId)
                        .like(keyword != null && !keyword.isBlank(), PaidMemberOrder::getMemberName, keyword)
                        .eq(status != null && !status.isBlank(), PaidMemberOrder::getStatus, status)
                        .orderByDesc(PaidMemberOrder::getCreateTime)
                        .orderByDesc(PaidMemberOrder::getId));
    }

    /**
     * 按主键游标扫描当前有效的已支付订单（周期权益任务用）。
     *
     * @param cursor 上批最后一个主键，空表示从头
     * @param now    当前时间
     * @param limit  单批大小
     * @return 有效订单，主键升序
     */
    public List<PaidMemberOrder> listActiveAfterId(String cursor, Date now, int limit) {
        return paidMemberOrderMapper.selectList(new LambdaQueryWrapper<PaidMemberOrder>()
                .eq(PaidMemberOrder::getStatus, "PAID")
                .le(PaidMemberOrder::getStartTime, now)
                .gt(PaidMemberOrder::getEndTime, now)
                .gt(cursor != null && !cursor.isBlank(), PaidMemberOrder::getId, cursor)
                .orderByAsc(PaidMemberOrder::getId)
                .last("limit " + limit));
    }
}
