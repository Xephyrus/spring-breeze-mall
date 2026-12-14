package cn.breeze.modules.wallet.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.order.trade.entity.vo.RechargeQueryVO;
import cn.breeze.modules.payment.entity.enums.PaymentMethodEnum;
import cn.breeze.modules.wallet.entity.dos.Recharge;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Date;

/**
 * 预存款充值业务层
 *
 * @author pikachu
 * @since 2020-02-25 14:10:16
 */
public interface RechargeService {

    /**
     * 查超时未支付的充值单号（定时任务自动取消用）。
     *
     * @param cancelTime 时间上限
     * @return 充值单号列表
     */
    java.util.List<String> listUnpaidSnBefore(java.util.Date cancelTime);

    /**
     * 创建充值订单
     *
     * @param price 价格
     * @return 预存款充值记录
     */
    Recharge recharge(Double price);

    /**
     * 查询充值订单列表
     *
     * @param page            分页数据
     * @param rechargeQueryVO 查询条件
     * @return
     */
    IPage<Recharge> rechargePage(PageVO page, RechargeQueryVO rechargeQueryVO);

    /**
     * 支付成功
     *
     * @param sn            充值订单编号
     * @param receivableNo  流水no
     * @param paymentMethod 支付方式
     */
    void paySuccess(String sn, String receivableNo, String paymentMethod);

    /**
     * 充值支付成功入账（含金额一致性核验）
     *
     * @param sn            充值订单编号
     * @param receivableNo  流水no
     * @param paymentMethod 支付方式
     * @param price         实际支付金额
     */
    void paySuccess(String sn, String receivableNo, String paymentMethod, Double price);

    /**
     * 根据充值订单号查询充值信息
     *
     * @param sn 充值订单号
     * @return
     */
    Recharge getRecharge(String sn);

    /**
     * 充值订单取消
     *
     * @param sn 充值订单sn
     */
    void rechargeOrderCancel(String sn);

    /**
     * 获取周期内的充值金额
     *
     * @return
     */
    Double getRecharge(Date[] dates, PaymentMethodEnum paymentMethodEnum);
}
