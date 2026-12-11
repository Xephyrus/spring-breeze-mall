package cn.lili.modules.wallet.serviceimpl;

import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;
import cn.lili.common.properties.RocketmqCustomProperties;
import cn.lili.common.security.AuthUser;
import cn.lili.common.security.context.UserContext;
import cn.lili.common.utils.DateUtil;
import cn.lili.common.utils.SettingValues;
import cn.lili.common.utils.SnowFlake;
import cn.lili.common.utils.StringUtils;
import cn.lili.message.LiliMessageTemplate;
import cn.lili.message.MessageSendCallbackBuilder;
import cn.lili.modules.member.entity.dos.Member;
import cn.lili.modules.member.service.MemberService;
import cn.lili.modules.message.entity.dto.NoticeMessageDTO;
import cn.lili.modules.message.entity.enums.NoticeMessageNodeEnum;
import cn.lili.modules.payment.entity.enums.PaymentMethodEnum;
import cn.lili.modules.payment.kit.PaymentTransferSupport;
import cn.lili.modules.system.entity.dto.WithdrawalSetting;
import cn.lili.modules.system.entity.enums.SettingEnum;
import cn.lili.modules.system.service.SettingService;
import cn.lili.modules.wallet.entity.dos.MemberWallet;
import cn.lili.modules.wallet.entity.dos.MemberWithdrawApply;
import cn.lili.modules.wallet.entity.dos.WalletLog;
import cn.lili.modules.wallet.entity.dto.MemberWalletUpdateDTO;
import cn.lili.modules.wallet.entity.dto.MemberWithdrawalMessage;
import cn.lili.modules.wallet.entity.dto.TransferResultDTO;
import cn.lili.modules.wallet.entity.enums.DepositServiceTypeEnum;
import cn.lili.modules.wallet.entity.enums.WithdrawStatusEnum;
import cn.lili.modules.wallet.entity.vo.MemberWalletVO;
import cn.lili.modules.wallet.mapper.MemberWalletMapper;
import cn.lili.modules.wallet.mapper.MemberWithdrawApplyMapper;
import cn.lili.modules.wallet.repository.WalletRepository;
import cn.lili.modules.wallet.service.MemberWalletService;
import cn.lili.modules.wallet.service.WalletLogService;
import cn.lili.rocketmq.tags.MemberTagsEnum;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 客户余额业务层实现
 * 提现申请基础读写使用存储层，打款分发复用独立组件，不反向依赖提现审核服务或完整收银台。
 *
 * @author pikachu
 * @since 2020-02-25 14:10:16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MemberWalletServiceImpl extends ServiceImpl<MemberWalletMapper, MemberWallet>
        implements MemberWalletService {

    private final LiliMessageTemplate liliMessageTemplate;

    private final RocketmqCustomProperties rocketmqCustomProperties;

    /**
     * 预存款日志
     */
    private final WalletLogService walletLogService;
    /**
     * 设置
     */
    private final SettingService settingService;
    /**
     * 客户
     */
    private final MemberService memberService;

    private final MemberWithdrawApplyMapper withdrawApplyMapper;
    private final PaymentTransferSupport paymentTransfers;

    private final WalletRepository walletRepository;

    @Override
    public MemberWalletVO getMemberWallet(String memberId) {
        // 构建查询条件
        MemberWallet memberWallet =
                walletRepository.findWalletByMemberId(memberId).orElse(null);
        // 如果没有钱包，则创建钱包
        if (memberWallet == null) {
            memberWallet = this.save(memberId, memberService.getById(memberId).getUsername());
        }
        // 返回查询数据
        return new MemberWalletVO(memberWallet.getMemberWallet(), memberWallet.getMemberFrozenWallet());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean increaseWithdrawal(MemberWalletUpdateDTO memberWalletUpdateDTO) {
        // 检测客户预存款信息是否存在，如果不存在则新建
        MemberWallet memberWallet = this.checkMemberWallet(memberWalletUpdateDTO.getMemberId());
        // 冻结金额原子退回余额，冻结不足时影响行数为 0
        int rows = this.baseMapper.releaseFrozenToWallet(
                memberWalletUpdateDTO.getMemberId(), memberWalletUpdateDTO.getMoney());
        if (rows == 0) {
            throw new ServiceException(ResultCode.WALLET_WITHDRAWAL_FROZEN_AMOUNT_INSUFFICIENT);
        }
        // 新增预存款日志
        WalletLog walletLog = new WalletLog(memberWallet.getMemberName(), memberWalletUpdateDTO);
        walletLogService.save(walletLog);
        this.notifyWalletChange(memberWalletUpdateDTO.getMemberId(), memberWalletUpdateDTO.getMoney(), false);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean increase(MemberWalletUpdateDTO memberWalletUpdateDTO) {
        // 检测客户预存款信息是否存在，如果不存在则新建
        MemberWallet memberWallet = this.checkMemberWallet(memberWalletUpdateDTO.getMemberId());
        // 余额原子增加
        this.baseMapper.increaseWallet(memberWalletUpdateDTO.getMemberId(), memberWalletUpdateDTO.getMoney());
        // 新增预存款日志
        WalletLog walletLog = new WalletLog(memberWallet.getMemberName(), memberWalletUpdateDTO);
        walletLogService.save(walletLog);
        this.notifyWalletChange(memberWalletUpdateDTO.getMemberId(), memberWalletUpdateDTO.getMoney(), false);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean reduce(MemberWalletUpdateDTO memberWalletUpdateDTO) {
        // 检测客户预存款信息是否存在，如果不存在则新建
        MemberWallet memberWallet = this.checkMemberWallet(memberWalletUpdateDTO.getMemberId());
        // 余额原子扣减，影响行数为 0 说明余额不足
        int rows = this.baseMapper.reduceWallet(memberWalletUpdateDTO.getMemberId(), memberWalletUpdateDTO.getMoney());
        if (rows == 0) {
            return false;
        }
        // 新增预存款日志
        WalletLog walletLog = new WalletLog(memberWallet.getMemberName(), memberWalletUpdateDTO, true);
        walletLogService.save(walletLog);
        this.notifyWalletChange(memberWalletUpdateDTO.getMemberId(), memberWalletUpdateDTO.getMoney(), true);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean reduceWithdrawal(MemberWalletUpdateDTO memberWalletUpdateDTO) {
        // 检测客户预存款信息是否存在，如果不存在则新建
        MemberWallet memberWallet = this.checkMemberWallet(memberWalletUpdateDTO.getMemberId());
        // 余额原子转入冻结，影响行数为 0 说明余额不足
        int rows = this.baseMapper.moveWalletToFrozen(
                memberWalletUpdateDTO.getMemberId(), memberWalletUpdateDTO.getMoney());
        if (rows == 0) {
            throw new ServiceException(ResultCode.WALLET_WITHDRAWAL_INSUFFICIENT);
        }
        // 新增预存款日志
        WalletLog walletLog = new WalletLog(memberWallet.getMemberName(), memberWalletUpdateDTO, true);
        walletLogService.save(walletLog);
        this.notifyWalletChange(memberWalletUpdateDTO.getMemberId(), memberWalletUpdateDTO.getMoney(), true);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean reduceFrozen(MemberWalletUpdateDTO memberWalletUpdateDTO) {
        // 检测客户预存款信息是否存在，如果不存在则新建
        MemberWallet memberWallet = this.checkMemberWallet(memberWalletUpdateDTO.getMemberId());
        // 冻结金额原子扣减，影响行数为 0 说明冻结金额不足
        int rows = this.baseMapper.reduceFrozenWallet(
                memberWalletUpdateDTO.getMemberId(), memberWalletUpdateDTO.getMoney());
        if (rows == 0) {
            throw new ServiceException(ResultCode.WALLET_WITHDRAWAL_FROZEN_AMOUNT_INSUFFICIENT);
        }
        // 新增预存款日志
        WalletLog walletLog = new WalletLog(memberWallet.getMemberName(), memberWalletUpdateDTO, true);
        walletLogService.save(walletLog);
        return true;
    }

    /**
     * 发送余额变动消息（投递队列，由编排器异步分发站内信/短信/微信渠道）
     */
    private void notifyWalletChange(String memberId, Double money, boolean isReduce) {
        if (StringUtils.isEmpty(memberId) || money == null) {
            return;
        }
        try {
            NoticeMessageDTO noticeMessageDTO = new NoticeMessageDTO();
            noticeMessageDTO.setMemberId(memberId);
            noticeMessageDTO.setNoticeMessageNodeEnum(NoticeMessageNodeEnum.WALLET_CHANGE);
            Map<String, String> params = new HashMap<>(8);
            String amountStr = String.format("%.2f", Math.abs(money));
            params.put("income", isReduce ? "0.00" : amountStr);
            params.put("expenditure", isReduce ? amountStr : "0.00");
            params.put("change_amount", (isReduce ? "-" : "+") + amountStr);
            params.put("wallet_balance", currentBalanceStr(memberId));
            params.put("wallet_time", DateUtil.toString(new Date(), DateUtil.STANDARD_FORMAT));
            params.put("change_reason", "账户余额已变动，请进入我的钱包查看");
            noticeMessageDTO.setParameter(params);
            noticeMessageDTO.setPage("pages/mine/deposit/index");
            liliMessageTemplate.asyncSend(rocketmqCustomProperties.getNoticeTopic(), noticeMessageDTO, null);
        } catch (Exception e) {
            log.error("余额变动消息投递异常", e);
        }
    }

    /**
     * 查询会员当前余额文案（供通知参数使用）
     */
    public String currentBalanceStr(String memberId) {
        MemberWallet latest = walletRepository.findWalletByMemberId(memberId).orElse(null);
        return latest != null && latest.getMemberWallet() != null
                ? String.format("%.2f", latest.getMemberWallet())
                : "0.00";
    }

    /**
     * 检测客户预存款是否存在，如果不存在则新建
     *
     * @param memberId 客户id
     */
    private MemberWallet checkMemberWallet(String memberId) {
        // 获取客户预存款信息
        MemberWallet memberWallet =
                walletRepository.findWalletByMemberId(memberId).orElse(null);
        // 如果客户预存款信息不存在则同步重新建立预存款信息
        if (memberWallet == null) {
            Member member = memberService.getById(memberId);
            if (member != null) {
                memberWallet = this.save(memberId, member.getUsername());
            } else {
                throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
            }
        }
        return memberWallet;
    }

    @Override
    public void setMemberWalletPassword(Member member, String password) {
        // 对密码进行加密
        String pwd = new BCryptPasswordEncoder().encode(password);
        // 校验客户预存款是否存在
        MemberWallet memberWallet =
                walletRepository.findWalletByMemberId(member.getId()).orElse(null);
        // 如果 预存款信息不为空 执行设置密码
        if (memberWallet != null) {
            memberWallet.setWalletPassword(pwd);
            this.updateById(memberWallet);
        }
    }

    @Override
    public void verifyWalletPassword(String password) {
        AuthUser authUser = UserContext.getCurrentUser();
        if (authUser == null) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        MemberWallet wallet =
                walletRepository.findWalletByMemberId(authUser.getId()).orElse(null);
        if (wallet == null) {
            throw new ServiceException(ResultCode.WALLET_NOT_EXIT_ERROR);
        }
        if (StringUtils.isEmpty(wallet.getWalletPassword())) {
            // 未设置密码时要与「密码错误」区分开：前端据此引导去设置，而不是让用户反复试错
            throw new ServiceException(ResultCode.WALLET_PASSWORD_NOT_SET);
        }
        if (StringUtils.isEmpty(password)
                || !new BCryptPasswordEncoder().matches(password, wallet.getWalletPassword())) {
            throw new ServiceException(ResultCode.WALLET_PASSWORD_ERROR);
        }
    }

    @Override
    public Boolean checkPassword() {
        // 获取当前登录客户
        AuthUser authUser = UserContext.getCurrentUser();
        // 构建查询条件
        MemberWallet wallet =
                walletRepository.findWalletByMemberId(authUser.getId()).orElse(null);
        return wallet != null && !StringUtils.isEmpty(wallet.getWalletPassword());
    }

    @Override
    public MemberWallet getMemberWalletDO(String memberId) {
        if (StringUtils.isEmpty(memberId)) {
            return null;
        }
        return walletRepository.findWalletByMemberId(memberId).orElse(null);
    }

    @Override
    public MemberWallet save(String memberId, String memberName) {
        // 获取客户预存款信息
        MemberWallet memberWallet =
                walletRepository.findWalletByMemberId(memberId).orElse(null);
        if (memberWallet != null) {
            return memberWallet;
        }
        memberWallet = new MemberWallet();
        memberWallet.setMemberId(memberId);
        memberWallet.setMemberName(memberName);
        memberWallet.setMemberWallet(0D);
        memberWallet.setMemberFrozenWallet(0D);
        this.save(memberWallet);
        return memberWallet;
    }

    /**
     * 提现方法
     * 1、提现申请冻结用户的余额。
     * 2、判断是否需要平台审核。不需要审核则直接调用第三方提现，需要审核则审核通过后调用第三方提现
     *
     * @param price 提现金额
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean applyWithdrawal(Double price, String realName, String connectNumber) {

        if (price == null || price <= 0 || price > 1000000) {
            throw new ServiceException(ResultCode.WALLET_WITHDRAWAL_AMOUNT_ERROR);
        }
        AuthUser authUser = UserContext.getCurrentUser();

        // 校验金额是否满足提现，因为是从余额扣减，所以校验的是余额
        MemberWalletVO memberWalletVO = this.getMemberWallet(authUser.getId());
        if (memberWalletVO.getMemberWallet() < price) {
            throw new ServiceException(ResultCode.WALLET_WITHDRAWAL_INSUFFICIENT);
        }
        // 获取提现设置
        WithdrawalSetting withdrawalSetting =
                SettingValues.require(settingService, SettingEnum.WITHDRAWAL_SETTING, WithdrawalSetting.class);

        // 判断金额是否小于最低提现金额
        if (price < withdrawalSetting.getMinPrice()) {
            throw new ServiceException(ResultCode.WALLET_APPLY_MIN_PRICE_ERROR.message());
        }

        // 构建审核参数
        MemberWithdrawApply memberWithdrawApply = new MemberWithdrawApply();
        memberWithdrawApply.setMemberId(authUser.getId());
        memberWithdrawApply.setMemberName(authUser.getNickName());
        memberWithdrawApply.setApplyMoney(price);
        memberWithdrawApply.setRealName(realName);
        memberWithdrawApply.setConnectNumber(connectNumber);

        // 判断提现是否需要审核
        if (withdrawalSetting.getApply()) {
            memberWithdrawApply.setApplyStatus(WithdrawStatusEnum.APPLY.name());
        } else {
            memberWithdrawApply.setApplyStatus(WithdrawStatusEnum.VIA_AUDITING.name());
        }

        memberWithdrawApply.setSn("W" + SnowFlake.getId());

        // 添加提现申请记录
        withdrawApplyMapper.insert(memberWithdrawApply);

        // 扣减余额到冻结金额
        this.reduceWithdrawal(new MemberWalletUpdateDTO(
                price, authUser.getId(), "提现金额已冻结", DepositServiceTypeEnum.WALLET_WITHDRAWAL.name()));

        // 发送余额提现申请消息
        MemberWithdrawalMessage memberWithdrawalMessage = new MemberWithdrawalMessage();
        memberWithdrawalMessage.setMemberWithdrawApplyId(memberWithdrawApply.getId());
        memberWithdrawalMessage.setStatus(memberWithdrawApply.getApplyStatus());
        memberWithdrawalMessage.setMemberId(authUser.getId());
        memberWithdrawalMessage.setPrice(price);
        String destination = rocketmqCustomProperties.getMemberTopic() + ":" + MemberTagsEnum.MEMBER_WITHDRAWAL.name();
        liliMessageTemplate.asyncSend(
                destination, memberWithdrawalMessage, MessageSendCallbackBuilder.commonCallback());

        return true;
    }

    @Override
    public void withdrawal(String withdrawApplyId) {
        MemberWithdrawApply memberWithdrawApply = withdrawApplyMapper.selectById(withdrawApplyId);
        // 状态闸门：只有审核通过待打款的申请才能执行，防止 MQ 重投/并发导致重复打款
        if (memberWithdrawApply == null
                || !WithdrawStatusEnum.VIA_AUDITING.name().equals(memberWithdrawApply.getApplyStatus())) {
            log.warn("提现申请状态非法，跳过打款，withdrawApplyId={}", withdrawApplyId);
            return;
        }
        memberWithdrawApply.setInspectTime(new Date());
        // 获取提现设置
        WithdrawalSetting withdrawalSetting =
                SettingValues.require(settingService, SettingEnum.WITHDRAWAL_SETTING, WithdrawalSetting.class);

        // 调用提现方法
        TransferResultDTO transferResultDTO = "WECHAT".equals(withdrawalSetting.getType())
                ? paymentTransfers.transfer(PaymentMethodEnum.WECHAT, memberWithdrawApply)
                : paymentTransfers.transfer(PaymentMethodEnum.ALIPAY, memberWithdrawApply);

        // 成功则扣减冻结金额
        // 失败则恢复冻结金额

        if (transferResultDTO.getResult()) {

            if ("WECHAT".equals(withdrawalSetting.getType())) {
                memberWithdrawApply.setApplyStatus(WithdrawStatusEnum.WAIT_USER_CONFIRM.name());
                memberWithdrawApply.setOutBillNo(transferResultDTO.getOutBillNo());
                memberWithdrawApply.setWechatPackage(transferResultDTO.getWechatPackage());
            } else {
                memberWithdrawApply.setApplyStatus(WithdrawStatusEnum.SUCCESS.name());
            }
        } else {
            memberWithdrawApply.setApplyStatus(WithdrawStatusEnum.ERROR.name());
            memberWithdrawApply.setErrorMessage(transferResultDTO.getResponse());
        }
        // 修改提现申请
        withdrawApplyMapper.updateById(memberWithdrawApply);

        // 发送余额提现申请消息
        MemberWithdrawalMessage memberWithdrawalMessage = new MemberWithdrawalMessage();
        memberWithdrawalMessage.setMemberWithdrawApplyId(memberWithdrawApply.getId());
        memberWithdrawalMessage.setStatus(memberWithdrawApply.getApplyStatus());
        memberWithdrawalMessage.setMemberId(memberWithdrawApply.getMemberId());
        memberWithdrawalMessage.setPrice(memberWithdrawApply.getApplyMoney());
        memberWithdrawalMessage.setStatus(memberWithdrawApply.getApplyStatus());

        String destination = rocketmqCustomProperties.getMemberTopic() + ":" + MemberTagsEnum.MEMBER_WITHDRAWAL.name();
        liliMessageTemplate.asyncSend(
                destination, memberWithdrawalMessage, MessageSendCallbackBuilder.commonCallback());
    }
}
