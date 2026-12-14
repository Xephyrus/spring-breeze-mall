package cn.breeze.modules.wallet.repository;

import cn.breeze.modules.wallet.entity.dos.MemberWallet;
import cn.breeze.modules.wallet.entity.dos.MemberWithdrawApply;
import cn.breeze.modules.wallet.entity.dos.Recharge;
import cn.breeze.modules.wallet.entity.dos.WalletLog;
import cn.breeze.modules.wallet.mapper.MemberWalletMapper;
import cn.breeze.modules.wallet.mapper.MemberWithdrawApplyMapper;
import cn.breeze.modules.wallet.mapper.RechargeMapper;
import cn.breeze.modules.wallet.mapper.WalletLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Date;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 钱包域数据访问（余额 / 提现申请 / 充值单 / 余额流水）。
 *
 * <p>**这个 Repository 只做「按主键或业务单号查改」，不碰金额计算**——
 * 加/减余额、冻结/解冻、金额校验全部留在业务层，因为它们是资金规则，不是查询条件。
 *
 * <p>提现审核与转账确认都是**条件更新（CAS）**：返回 false 表示状态已被别人改过，
 * 调用方必须据此拒绝而不是继续发消息 / 再次打款。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class WalletRepository {

    private final MemberWalletMapper memberWalletMapper;
    private final MemberWithdrawApplyMapper memberWithdrawApplyMapper;
    private final RechargeMapper rechargeMapper;
    private final WalletLogMapper walletLogMapper;

    /**
     * 按会员查钱包（一个会员一条，取不到返回空而不是报错）。
     *
     * @param memberId 会员主键
     * @return 钱包（不存在时为空）
     */
    /**
     * 写入一条预存款（钱包）流水。
     *
     * <p>流水是**只追加**的账本：没有更新、没有删除，只有 insert。
     *
     * @param walletLog 流水
     * @return 是否成功
     */
    public boolean insertLog(WalletLog walletLog) {
        return walletLogMapper.insert(walletLog) > 0;
    }

    /**
     * 新增钱包。
     *
     * @param wallet 钱包
     * @return 是否成功
     */
    public boolean insertWallet(MemberWallet wallet) {
        return memberWalletMapper.insert(wallet) > 0;
    }

    /**
     * 按主键更新钱包。
     *
     * @param wallet 钱包
     * @return 是否成功
     */
    public boolean updateWallet(MemberWallet wallet) {
        return memberWalletMapper.updateById(wallet) > 0;
    }

    /**
     * 余额原子增加（SQL 里做加法，避免读改写丢失更新）。
     *
     * @param memberId 会员 ID
     * @param money    金额
     * @return 受影响行数
     */
    public int increaseWallet(String memberId, Double money) {
        return memberWalletMapper.increaseWallet(memberId, money);
    }

    /**
     * 余额原子扣减；余额不足时影响行数为 0。
     *
     * @param memberId 会员 ID
     * @param money    金额
     * @return 受影响行数
     */
    public int reduceWallet(String memberId, Double money) {
        return memberWalletMapper.reduceWallet(memberId, money);
    }

    /**
     * 余额原子转入冻结；余额不足时影响行数为 0。
     *
     * @param memberId 会员 ID
     * @param money    金额
     * @return 受影响行数
     */
    public int moveWalletToFrozen(String memberId, Double money) {
        return memberWalletMapper.moveWalletToFrozen(memberId, money);
    }

    /**
     * 冻结金额原子退回余额；冻结不足时影响行数为 0。
     *
     * @param memberId 会员 ID
     * @param money    金额
     * @return 受影响行数
     */
    public int releaseFrozenToWallet(String memberId, Double money) {
        return memberWalletMapper.releaseFrozenToWallet(memberId, money);
    }

    /**
     * 冻结金额原子扣减；冻结不足时影响行数为 0。
     *
     * @param memberId 会员 ID
     * @param money    金额
     * @return 受影响行数
     */
    public int reduceFrozenWallet(String memberId, Double money) {
        return memberWalletMapper.reduceFrozenWallet(memberId, money);
    }

    public Optional<MemberWallet> findWalletByMemberId(String memberId) {
        return Optional.ofNullable(
                memberWalletMapper.selectOne(new QueryWrapper<MemberWallet>().eq("member_id", memberId), false));
    }

    /**
     * 提现审核：仅「待审核」可推进，同时写审核备注与审核时间。
     *
     * @param applyId   申请主键
     * @param fromStatus 允许审核的当前状态
     * @param toStatus   审核结果状态
     * @param remark     审核备注
     * @param inspectTime 审核时间
     * @return true 表示本次抢到审核权
     */
    public boolean markAudited(String applyId, String fromStatus, String toStatus, String remark, Date inspectTime) {
        return memberWithdrawApplyMapper.update(
                        null,
                        new LambdaUpdateWrapper<MemberWithdrawApply>()
                                .eq(MemberWithdrawApply::getId, applyId)
                                .eq(MemberWithdrawApply::getApplyStatus, fromStatus)
                                .set(MemberWithdrawApply::getApplyStatus, toStatus)
                                .set(MemberWithdrawApply::getInspectRemark, remark)
                                .set(MemberWithdrawApply::getInspectTime, inspectTime))
                > 0;
    }

    /**
     * 转账成功确认：仅「待用户确认」可推进到成功。
     *
     * @param applyId    申请主键
     * @param fromStatus 允许推进的当前状态
     * @param toStatus   目标状态
     * @return true 表示本次抢到确认权
     */
    public boolean markTransferSuccess(String applyId, String fromStatus, String toStatus) {
        return memberWithdrawApplyMapper.update(
                        null,
                        new LambdaUpdateWrapper<MemberWithdrawApply>()
                                .eq(MemberWithdrawApply::getId, applyId)
                                .eq(MemberWithdrawApply::getApplyStatus, fromStatus)
                                .set(MemberWithdrawApply::getApplyStatus, toStatus))
                > 0;
    }

    /**
     * 按商户转账单号 + 状态查提现申请（回调幂等：只处理待确认的）。
     *
     * @param outBillNo 商户转账单号
     * @param status    申请状态
     * @return 申请（不存在时为空）
     */
    /**
     * 按主键查提现申请。
     *
     * @param id 主键
     * @return 申请（不存在时为空）
     */
    public Optional<MemberWithdrawApply> findWithdrawById(String id) {
        return Optional.ofNullable(memberWithdrawApplyMapper.selectById(id));
    }

    /**
     * 新增充值单。
     *
     * @param recharge 充值单
     * @return 是否成功
     */
    public boolean insertRecharge(Recharge recharge) {
        return rechargeMapper.insert(recharge) > 0;
    }

    /**
     * 按主键更新充值单。
     *
     * @param recharge 充值单
     * @return 是否成功
     */
    public boolean updateRecharge(Recharge recharge) {
        return rechargeMapper.updateById(recharge) > 0;
    }

    /**
     * 查创建时间早于某时刻、仍未支付的充值单（定时任务自动取消用）。
     *
     * @param cancelTime 时间上限
     * @return 充值单列表
     */
    public java.util.List<Recharge> listUnpaidCreatedBefore(Date cancelTime) {
        return rechargeMapper.selectList(new LambdaQueryWrapper<Recharge>()
                .eq(Recharge::getPayStatus, cn.breeze.modules.order.order.entity.enums.PayStatusEnum.UNPAID.name())
                .le(Recharge::getCreateTime, cancelTime));
    }

    /**
     * 统计时间区间内某支付方式的已支付充值金额。
     *
     * @param start         起始时间
     * @param end           结束时间
     * @param rechargeWay   支付方式名称，为空表示不限
     * @return 充值金额合计
     */
    public Double sumPaidRecharge(Date start, Date end, String rechargeWay) {
        LambdaQueryWrapper<Recharge> wrapper = new LambdaQueryWrapper<Recharge>()
                .eq(Recharge::getPayStatus, cn.breeze.modules.order.order.entity.enums.PayStatusEnum.PAID.name())
                .between(Recharge::getPayTime, start, end);
        if (rechargeWay != null) {
            wrapper.eq(Recharge::getRechargeWay, rechargeWay);
        }
        return rechargeMapper.getRecharge(wrapper);
    }

    public Optional<MemberWithdrawApply> findWithdrawByOutBillNoAndStatus(String outBillNo, String status) {
        return Optional.ofNullable(memberWithdrawApplyMapper.selectOne(new LambdaQueryWrapper<MemberWithdrawApply>()
                .eq(MemberWithdrawApply::getOutBillNo, outBillNo)
                .eq(MemberWithdrawApply::getApplyStatus, status)));
    }

    /**
     * 提现申请分页（四个条件均可空），创建时间倒序。
     *
     * @param page        分页参数
     * @param memberName  客户名模糊条件，可为空
     * @param sn          申请单号，可为空
     * @param memberId    会员主键，可为空
     * @param applyStatus 申请状态，可为空
     * @param startTime   起始时间，可为空
     * @param endTime     结束时间，可为空
     * @return 分页结果
     */
    public IPage<MemberWithdrawApply> pageWithdrawApplies(
            IPage<MemberWithdrawApply> page,
            String memberName,
            String sn,
            String memberId,
            String applyStatus,
            Date startTime,
            Date endTime) {
        return memberWithdrawApplyMapper.selectPage(
                page,
                new LambdaQueryWrapper<MemberWithdrawApply>()
                        .like(
                                memberName != null && !memberName.isEmpty(),
                                MemberWithdrawApply::getMemberName,
                                memberName)
                        .eq(sn != null && !sn.isEmpty(), MemberWithdrawApply::getSn, sn)
                        .eq(memberId != null && !memberId.isEmpty(), MemberWithdrawApply::getMemberId, memberId)
                        .eq(
                                applyStatus != null && !applyStatus.isEmpty(),
                                MemberWithdrawApply::getApplyStatus,
                                applyStatus)
                        .between(
                                startTime != null && endTime != null,
                                MemberWithdrawApply::getCreateTime,
                                startTime,
                                endTime)
                        .orderByDesc(MemberWithdrawApply::getCreateTime));
    }

    /**
     * 按充值单号查充值单。
     *
     * @param rechargeSn 充值单号
     * @return 充值单（不存在时为空）
     */
    public Optional<Recharge> findRechargeBySn(String rechargeSn) {
        return Optional.ofNullable(
                rechargeMapper.selectOne(new QueryWrapper<Recharge>().eq("recharge_sn", rechargeSn)));
    }

    /**
     * 充值单分页（三个条件均可空 + 支付时间区间），创建时间倒序。
     *
     * @param page        分页参数
     * @param memberName  客户名模糊条件，可为空
     * @param rechargeSn  充值单号，可为空
     * @param memberId    会员主键，可为空
     * @param startTime   支付起始时间，可为空
     * @param endTime     支付结束时间，可为空
     * @return 分页结果
     */
    public IPage<Recharge> pageRecharges(
            IPage<Recharge> page, String memberName, String rechargeSn, String memberId, Date startTime, Date endTime) {
        return rechargeMapper.selectPage(
                page,
                new LambdaQueryWrapper<Recharge>()
                        .like(memberName != null && !memberName.isEmpty(), Recharge::getMemberName, memberName)
                        .eq(rechargeSn != null && !rechargeSn.isEmpty(), Recharge::getRechargeSn, rechargeSn)
                        .eq(memberId != null && !memberId.isEmpty(), Recharge::getMemberId, memberId)
                        .between(startTime != null && endTime != null, Recharge::getPayTime, startTime, endTime)
                        .orderByDesc(Recharge::getCreateTime));
    }

    /**
     * 余额流水分页（两个条件均可空），按创建时间倒序。
     *
     * @param page       分页参数
     * @param memberName 客户名模糊条件，可为空
     * @param memberId   会员主键，可为空
     * @param startTime  起始时间，可为空
     * @param endTime    结束时间，可为空
     * @return 分页结果
     */
    public IPage<WalletLog> pageWalletLogs(
            IPage<WalletLog> page, String memberName, String memberId, Date startTime, Date endTime) {
        return walletLogMapper.selectPage(
                page,
                new LambdaQueryWrapper<WalletLog>()
                        .like(memberName != null && !memberName.isEmpty(), WalletLog::getMemberName, memberName)
                        .eq(memberId != null && !memberId.isEmpty(), WalletLog::getMemberId, memberId)
                        .between(startTime != null && endTime != null, WalletLog::getCreateTime, startTime, endTime));
    }

    /**
     * 会员自己的余额流水分页，按创建时间倒序。
     *
     * @param page     分页参数
     * @param memberId 会员主键
     * @return 分页结果
     */
    public IPage<WalletLog> pageWalletLogsByMember(IPage<WalletLog> page, String memberId) {
        return walletLogMapper.selectPage(
                page,
                new LambdaQueryWrapper<WalletLog>()
                        .eq(WalletLog::getMemberId, memberId)
                        .orderByDesc(WalletLog::getCreateTime));
    }
    /**
     * 钱包流水导出前的总行数。
     *
     * <p>时间条件保留原实现的**三段式**：起止都有用 between，只有单边则用 ge/le——
     * 与店铺流水导出的「单边不生效」不同，这里是历史行为，改动会让已有导出的行数变少。
     *
     * @param memberId   会员主键，可为空
     * @param memberName 会员名模糊条件，可为空
     * @param startDate  起始日期，可为空
     * @param endDate    结束日期，可为空
     * @return 总行数
     */
    public long countLogsForExport(String memberId, String memberName, String startDate, String endDate) {
        return walletLogMapper.selectCount(logExportCondition(memberId, memberName, startDate, endDate));
    }

    /**
     * 钱包流水导出的分页查询。
     *
     * @param page       分页参数
     * @param memberId   会员主键，可为空
     * @param memberName 会员名模糊条件，可为空
     * @param startDate  起始日期，可为空
     * @param endDate    结束日期，可为空
     * @return 分页结果
     */
    public IPage<WalletLog> pageLogsForExport(
            IPage<WalletLog> page, String memberId, String memberName, String startDate, String endDate) {
        return walletLogMapper.selectPage(page, logExportCondition(memberId, memberName, startDate, endDate));
    }

    private LambdaQueryWrapper<WalletLog> logExportCondition(
            String memberId, String memberName, String startDate, String endDate) {
        LambdaQueryWrapper<WalletLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(memberId != null && !memberId.isEmpty(), WalletLog::getMemberId, memberId);
        wrapper.like(memberName != null && !memberName.isEmpty(), WalletLog::getMemberName, memberName);
        if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
            wrapper.between(WalletLog::getCreateTime, startDate, endDate);
        } else if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(WalletLog::getCreateTime, startDate);
        } else if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(WalletLog::getCreateTime, endDate);
        }
        wrapper.orderByDesc(WalletLog::getCreateTime);
        return wrapper;
    }
}
