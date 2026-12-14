package cn.breeze.controller.payment;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.payment.entity.enums.PaymentClientEnum;
import cn.breeze.modules.payment.entity.enums.PaymentMethodEnum;
import cn.breeze.modules.payment.kit.CashierSupport;
import cn.breeze.modules.payment.kit.dto.PayParam;
import cn.breeze.modules.payment.kit.params.dto.CashierParam;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 买家端,收银台接口
 *
 * @author Chopper
 * @since 2020-12-18 16:59
 */
@Slf4j
@RestController
@Tag(name = "买家端,收银台接口")
@RequestMapping("/buyer/payment/cashier")
@RequiredArgsConstructor
public class CashierController {

    private final CashierSupport cashierSupport;

    @Parameter(name = "client", description = "客户端类型")
    @GetMapping("/tradeDetail")
    @Operation(summary = "获取支付详情")
    public ResultMessage<CashierParam> paymentParams(@Validated PayParam payParam) {
        CashierParam cashierParam = cashierSupport.cashierParam(payParam);
        return ResultUtil.data(cashierParam);
    }

    @Parameters({
        @Parameter(name = "paymentMethod", description = "支付方式"),
        @Parameter(name = "paymentClient", description = "调起方式"),
        @Parameter(name = "payParam", description = "支付参数")
    })
    @GetMapping("/pay/{paymentMethod}/{paymentClient}")
    @Operation(summary = "支付")
    public ResultMessage<Object> payment(
            HttpServletRequest request,
            HttpServletResponse response,
            @PathVariable String paymentMethod,
            @PathVariable String paymentClient,
            @Validated PayParam payParam) {
        return doPayment(request, response, paymentMethod, paymentClient, payParam);
    }

    /**
     * 支付（密码走请求体）。
     *
     * <p>余额支付必须携带支付密码；GET 只能把密码放进 URL（进浏览器历史、网关日志、Referer），
     * 因此为需要密码的支付方式提供 POST + JSON body 的入口，GET 版本保留兼容。
     *
     * @param request        HTTP 请求
     * @param response       HTTP 响应
     * @param paymentMethod  支付方式
     * @param paymentClient  调起方式
     * @param payParam       支付参数（含 walletPassword）
     * @return 支付结果
     */
    @PostMapping("/pay/{paymentMethod}/{paymentClient}")
    @Operation(summary = "支付（请求体传参，余额支付用）")
    public ResultMessage<Object> payWithBody(
            HttpServletRequest request,
            HttpServletResponse response,
            @PathVariable String paymentMethod,
            @PathVariable String paymentClient,
            @Validated @RequestBody PayParam payParam) {
        return doPayment(request, response, paymentMethod, paymentClient, payParam);
    }

    private ResultMessage<Object> doPayment(
            HttpServletRequest request,
            HttpServletResponse response,
            String paymentMethod,
            String paymentClient,
            PayParam payParam) {
        PaymentMethodEnum paymentMethodEnum = PaymentMethodEnum.valueOf(paymentMethod);
        PaymentClientEnum paymentClientEnum = PaymentClientEnum.valueOf(paymentClient);

        try {
            return cashierSupport.payment(paymentMethodEnum, paymentClientEnum, request, response, payParam);
        } catch (ServiceException se) {
            log.info("支付未完成：订单号={}，支付方式={}，原因={}", payParam.getSn(), paymentMethodEnum, se.getMsg());
            throw se;
        } catch (Exception e) {
            log.error("收银台支付错误", e);
        }
        return null;
    }

    @Operation(summary = "支付回调")
    @RequestMapping(
            value = "/callback/{paymentMethod}",
            method = {RequestMethod.GET, RequestMethod.POST})
    public ResultMessage<Object> callback(HttpServletRequest request, @PathVariable String paymentMethod) {

        PaymentMethodEnum paymentMethodEnum = PaymentMethodEnum.valueOf(paymentMethod);

        cashierSupport.callback(paymentMethodEnum, request);

        return ResultUtil.success(ResultCode.PAY_SUCCESS);
    }

    @Operation(summary = "支付异步通知")
    @RequestMapping(
            value = "/notify/{paymentMethod}",
            method = {RequestMethod.GET, RequestMethod.POST})
    public void notify(HttpServletRequest request, @PathVariable String paymentMethod) {

        PaymentMethodEnum paymentMethodEnum = PaymentMethodEnum.valueOf(paymentMethod);

        cashierSupport.notify(paymentMethodEnum, request);
    }

    @Operation(summary = "查询支付结果")
    @GetMapping("/result")
    public ResultMessage<Boolean> paymentResult(PayParam payParam) {
        return ResultUtil.data(cashierSupport.paymentResult(payParam));
    }

    @Operation(summary = "转账异步通知")
    @RequestMapping(
            value = "/transfer/notify/{paymentMethod}",
            method = {RequestMethod.GET, RequestMethod.POST})
    public void transferNotifyUrl(HttpServletRequest request, @PathVariable String paymentMethod) {

        PaymentMethodEnum paymentMethodEnum = PaymentMethodEnum.valueOf(paymentMethod);

        cashierSupport.transferNotify(paymentMethodEnum, request);
    }
}
