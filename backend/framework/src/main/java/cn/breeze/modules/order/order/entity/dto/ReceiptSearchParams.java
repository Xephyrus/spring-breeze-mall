package cn.breeze.modules.order.order.entity.dto;

import cn.breeze.common.utils.Strings;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 发票搜索参数
 *
 * @author paulG
 * @since 2021/1/12
 **/
@Data
public class ReceiptSearchParams {

    @Schema(description = "发票抬头")
    private String receiptTitle;

    @Schema(description = "纳税人识别号")
    private String taxpayerId;

    @Schema(description = "客户ID")
    private String memberId;

    @Schema(description = "客户名称")
    private String memberName;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "商家ID")
    private String storeId;

    @Schema(description = "订单号")
    private String orderSn;

    @Schema(description = "发票状态")
    private String receiptStatus;

    public <T> QueryWrapper<T> wrapper() {
        QueryWrapper<T> queryWrapper = new QueryWrapper<>();
        if (Strings.isNotEmpty(receiptTitle)) {
            queryWrapper.like("r.receipt_title", receiptTitle);
        }
        if (Strings.isNotEmpty(taxpayerId)) {
            queryWrapper.like("r.taxpayer_id", taxpayerId);
        }
        if (Strings.isNotEmpty(memberId)) {
            queryWrapper.eq("r.member_id", memberId);
        }
        if (Strings.isNotEmpty(storeName)) {
            queryWrapper.like("r.store_name", storeName);
        }
        if (Strings.isNotEmpty(storeId)) {
            queryWrapper.eq("r.store_id", storeId);
        }
        if (Strings.isNotEmpty(memberName)) {
            queryWrapper.like("r.member_name", memberName);
        }
        if (Strings.isNotEmpty(receiptStatus)) {
            queryWrapper.like("r.receipt_status", receiptStatus);
        }
        if (Strings.isNotEmpty(orderSn)) {
            queryWrapper.like("r.order_sn", orderSn);
        }
        queryWrapper.eq("r.delete_flag", false);
        return queryWrapper;
    }
}
