package cn.breeze.modules.stock.entity.vos;

import cn.breeze.modules.stock.entity.dos.StockOutboundItem;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商家出库单视图对象，包含主单基础信息及明细商品列表
 *
 * @author Bulbasaur
 * @since 2026-11-12
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "出库单详情视图")
public class StockOutboundVO implements Serializable {

    private String outboundSn;
    private String storeId;
    private String storeName;
    private String status;
    private String reasonId;
    private String reasonName;
    private Integer totalQuantity;
    private String remark;
    private String auditBy;
    private Date auditTime;
    private String auditRemark;
    private Date completeTime;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private static final long serialVersionUID = 1L;

    @Schema(description = "明细列表")
    private List<StockOutboundItem> items;
}
