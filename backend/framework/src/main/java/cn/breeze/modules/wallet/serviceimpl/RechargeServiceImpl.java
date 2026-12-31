package cn.breeze.modules.wallet.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.SnowFlake;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.trade.entity.vo.RechargeQueryVO;
import cn.breeze.modules.payment.entity.enums.PaymentMethodEnum;
import cn.breeze.modules.wallet.entity.dos.Recharge;
import cn.breeze.modules.wallet.entity.dto.MemberWalletUpdateDTO;
import cn.breeze.modules.wallet.entity.enums.DepositServiceTypeEnum;
import cn.breeze.modules.wallet.repository.WalletRepository;
import cn.breeze.modules.wallet.service.MemberWalletService;
import cn.breeze.modules.wallet.service.RechargeService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 预存款业务层实现
 * 钱包打款不依赖完整收银台，充值到账可正常注入钱包服务，保留原支付校验与入账顺序。
 *
 * @author pikachu
 * @since 2020-02-25 14:10:16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RechargeServiceImpl implements RechargeService {

    /**
     * 客户预存款
     */
    private final MemberWalletService memberWalletService;

    private final WalletRepository walletRepository;

    @Override
    public java.util.List<String> listUnpaidSnBefore(Date cancelTime) {
        return walletRepository.listUnpaidCreatedBefore(cancelTime).stream()
                .map(Recharge::getRechargeSn)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public Recharge recharge(Double price) {

        if (price == null || price <= 0 || price > 1000000) {
            throw new ServiceException(ResultCode.RECHARGE_PRICE_ERROR);
        }

        // 获取当前登录的客户
        AuthUser authUser = UserContext.getCurrentUser();
        // 构建sn
        String sn = "Y" + SnowFlake.getId();
        // 整合充值订单数据
        Recharge recharge = new Recharge(sn, authUser.getId(), authUser.getUsername(), price);
        // 添加预存款充值账单
        walletRepository.insertRecharge(recharge);
        // 返回预存款
        return recharge;
    }

    @Override
    public IPage<Recharge> rechargePage(PageVO page, RechargeQueryVO rechargeQueryVO) {
        Date start = null;
        Date end = null;
        if (!Strings.isEmpty(rechargeQueryVO.getStartDate()) && !Strings.isEmpty(rechargeQueryVO.getEndDate())) {
            start = cn.breeze.common.utils.DateUtil.parse(rechargeQueryVO.getStartDate());
            end = cn.breeze.common.utils.DateUtil.parse(rechargeQueryVO.getEndDate());
        }
        return walletRepository.pageRecharges(
                PageUtil.initPage(page),
                rechargeQueryVO.getMemberName(),
                rechargeQueryVO.getRechargeSn(),
                rechargeQueryVO.getMemberId(),
                start,
                end);
    }

    @Override
    public void paySuccess(String sn, String receivableNo, String paymentMethod) {
        this.paySuccess(sn, receivableNo, paymentMethod, null);
    }

    @Override
    public void paySuccess(String sn, String receivableNo, String paymentMethod, Double price) {
        // 根据sn获取支付账单
        Recharge recharge = walletRepository.findRechargeBySn(sn).orElse(null);
        // 如果支付账单不为空则进行一下逻辑
        if (recharge == null) {
            log.error("充值账单[{}]不存在", sn);
            throw new ServiceException(ResultCode.ORDER_NOT_EXIST);
        }
        if (price != null) {
            java.math.BigDecimal paidAmount =
                    java.math.BigDecimal.valueOf(price).setScale(2, java.math.RoundingMode.HALF_UP);
            java.math.BigDecimal rechargeAmount = java.math.BigDecimal.valueOf(recharge.getRechargeMoney())
                    .setScale(2, java.math.RoundingMode.HALF_UP);
            if (paidAmount.compareTo(rechargeAmount) != 0) {
                log.error("充值单[{}]支付金额不一致，拒绝充值：通知金额={}, 充值应付金额={}", sn, paidAmount, rechargeAmount);
                throw new ServiceException(ResultCode.PAY_INCONSISTENT_ERROR);
            }
        }
        if (!recharge.getPayStatus().equals(PayStatusEnum.PAID.name())) {
            // 将此账单支付状态更改为已支付
            recharge.setPayStatus(PayStatusEnum.PAID.name());
            recharge.setReceivableNo(receivableNo);
            recharge.setPayTime(new Date());
            recharge.setRechargeWay(paymentMethod);
            // 执行保存操作
            walletRepository.updateRecharge(recharge);
            // 增加预存款余额
            memberWalletService.increase(new MemberWalletUpdateDTO(
                    recharge.getRechargeMoney(),
                    recharge.getMemberId(),
                    "客户余额充值，充值单号为：" + recharge.getRechargeSn(),
                    DepositServiceTypeEnum.WALLET_RECHARGE.name()));
        }
    }

    @Override
    public Recharge getRecharge(String sn) {
        Recharge recharge = walletRepository.findRechargeBySn(sn).orElse(null);
        if (recharge != null) {
            return recharge;
        }
        throw new ServiceException(ResultCode.ORDER_NOT_EXIST);
    }

    @Override
    public void rechargeOrderCancel(String sn) {
        Recharge recharge = walletRepository.findRechargeBySn(sn).orElse(null);
        if (recharge != null) {
            recharge.setPayStatus(PayStatusEnum.CANCEL.name());
            walletRepository.updateRecharge(recharge);
        }
    }

    @Override
    public Double getRecharge(Date[] dates, PaymentMethodEnum paymentMethodEnum) {
        return walletRepository.sumPaidRecharge(
                dates[0], dates[1], paymentMethodEnum == null ? null : paymentMethodEnum.name());
    }
}
