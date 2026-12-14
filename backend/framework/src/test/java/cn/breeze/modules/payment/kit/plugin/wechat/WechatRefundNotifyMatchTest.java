package cn.breeze.modules.payment.kit.plugin.wechat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.breeze.modules.payment.entity.RefundLog;
import com.wechat.pay.java.service.refund.model.Amount;
import com.wechat.pay.java.service.refund.model.Refund;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 微信退款回调的匹配校验。
 *
 * <p>验签只能证明通知来自微信；通知里的退款单号与金额还必须和本系统这笔退款对得上，
 * 否则一次部分退款（或串单）会被记成「已全额退款」。
 *
 * @author Bulishi
 */
class WechatRefundNotifyMatchTest {

    private RefundLog log(String outOrderNo, double totalAmount) {
        RefundLog refundLog = new RefundLog();
        refundLog.setOutOrderNo(outOrderNo);
        refundLog.setTotalAmount(totalAmount);
        return refundLog;
    }

    private Refund refund(String outRefundNo, Long refundFen) {
        Refund refund = new Refund();
        refund.setOutRefundNo(outRefundNo);
        Amount amount = new Amount();
        amount.setRefund(refundFen);
        amount.setTotal(10000L);
        refund.setAmount(amount);
        return refund;
    }

    @Test
    @DisplayName("退款单号与金额都一致时匹配")
    void matchesWhenOutRefundNoAndAmountEqual() {
        assertTrue(WechatRefundSupport.matchesRefundLog(log("R-1", 12.30), refund("R-1", 1230L)));
    }

    @Test
    @DisplayName("退款单号不一致时拒绝")
    void rejectsDifferentOutRefundNo() {
        assertFalse(WechatRefundSupport.matchesRefundLog(log("R-1", 12.30), refund("R-2", 1230L)));
    }

    @Test
    @DisplayName("金额不一致（部分退款）时拒绝，避免把部分退款记成全额")
    void rejectsDifferentAmount() {
        assertFalse(WechatRefundSupport.matchesRefundLog(log("R-1", 100.00), refund("R-1", 1L)));
    }

    @Test
    @DisplayName("通知里缺少金额时拒绝")
    void rejectsMissingAmount() {
        Refund noAmount = new Refund();
        noAmount.setOutRefundNo("R-1");

        assertFalse(WechatRefundSupport.matchesRefundLog(log("R-1", 12.30), noAmount));
    }

    @Test
    @DisplayName("退款单或通知为空时拒绝")
    void rejectsNull() {
        assertFalse(WechatRefundSupport.matchesRefundLog(null, refund("R-1", 1230L)));
        assertFalse(WechatRefundSupport.matchesRefundLog(log("R-1", 12.30), null));
    }
}
