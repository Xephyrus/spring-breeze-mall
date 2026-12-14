package cn.breeze.modules.order.order.entity.vo;

import cn.breeze.common.utils.Strings;
import cn.breeze.modules.order.order.entity.dos.OrderComplaintCommunication;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 订单投诉搜索参数
 *
 * @author paulG
 * @since 2020/12/5
 **/
@Data
public class OrderComplaintCommunicationSearchParams {

    /**
     * 投诉id
     */
    @Schema(description = "投诉id")
    private String complainId;

    /**
     * 所属，买家/卖家
     */
    @Schema(description = "所属，买家/卖家")
    private String owner;
    /**
     * 对话所属名称
     */
    @Schema(description = "对话所属名称")
    private String ownerName;
    /**
     * 对话所属id,卖家id/买家id
     */
    @Schema(description = "对话所属id,卖家id/买家id")
    private String ownerId;

    public LambdaQueryWrapper<OrderComplaintCommunication> lambdaQueryWrapper() {
        LambdaQueryWrapper<OrderComplaintCommunication> queryWrapper = new LambdaQueryWrapper<>();
        if (Strings.isNotEmpty(complainId)) {
            queryWrapper.eq(OrderComplaintCommunication::getComplainId, complainId);
        }
        if (Strings.isNotEmpty(owner)) {
            queryWrapper.eq(OrderComplaintCommunication::getOwner, owner);
        }
        if (Strings.isNotEmpty(ownerName)) {
            queryWrapper.eq(OrderComplaintCommunication::getOwnerName, ownerName);
        }
        if (Strings.isNotEmpty(ownerId)) {
            queryWrapper.eq(OrderComplaintCommunication::getOwnerId, ownerId);
        }
        return queryWrapper;
    }
}
