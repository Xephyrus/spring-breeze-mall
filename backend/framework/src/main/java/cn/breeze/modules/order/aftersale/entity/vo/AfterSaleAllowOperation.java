package cn.breeze.modules.order.aftersale.entity.vo;

import cn.breeze.modules.order.aftersale.entity.dos.AfterSale;
import cn.breeze.modules.order.trade.entity.enums.AfterSaleStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 售后可操作类型
 *
 * @author Chopper
 * @since 2021/3/12 10:33 上午
 */
@Data
public class AfterSaleAllowOperation {

    @Schema(description = "可以确认售后")
    private Boolean confirm = false;

    @Schema(description = "可以回寄物流")
    private Boolean returnGoods = false;

    @Schema(description = "可以收货")
    private Boolean rog = false;

    @Schema(description = "可以退款")
    private Boolean refund = false;

    @Schema(description = "买家确认收货")
    private Boolean buyerConfirm;

    @Schema(description = "可以取消")
    private Boolean cancel;

    /**
     * 根据售后单实体构建（历史调用入口）。
     *
     * @param afterSale 售后单
     */
    public AfterSaleAllowOperation(AfterSale afterSale) {
        this(afterSale.getServiceStatus());
    }

    /**
     * 按售后单状态构建（`AfterSaleVO` 不继承实体，用它作为入口）。
     *
     * @param serviceStatus 售后单状态
     */
    public AfterSaleAllowOperation(String serviceStatus) {
        // 新提交售后
        if (AfterSaleStatusEnum.APPLY.name().equals(serviceStatus)) {
            confirm = true;
        }

        // 待确认收货
        if (AfterSaleStatusEnum.BUYER_RETURN.name().equals(serviceStatus)) {
            rog = true;
        }

        // 待平台线下退款
        if (AfterSaleStatusEnum.WAIT_REFUND.name().equals(serviceStatus)) {
            refund = true;
        }

        // 新提交/已通过可取消
        if (AfterSaleStatusEnum.APPLY.name().equals(serviceStatus)
                || AfterSaleStatusEnum.PASS.name().equals(serviceStatus)) {
            cancel = true;
        }
    }
}
