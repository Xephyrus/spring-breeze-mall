package cn.breeze.modules.procurement.entity.vos;

import cn.breeze.modules.procurement.entity.dos.ProcurementOrderItem;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 采购订单视图对象
 * 携带采购订单基础信息与明细项集合
 * @author Bulbasaur
 * @since 2025-12-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ProcurementOrderVO implements Serializable {

    private String orderSn;
    private String storeId;
    private String storeName;
    private Double totalAmount;
    private Integer totalQuantity;
    private String makerId;
    private String makerName;
    private Date auditTime;
    private String auditorId;
    private String auditorName;
    private String remark;
    private String stockReasonId;
    private String status;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private List<ProcurementOrderItem> items;
}
