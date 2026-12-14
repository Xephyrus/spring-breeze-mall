package cn.breeze.modules.system.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 店铺物流公司设置（不含密码）
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class StoreLogisticsDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "物流公司ID")
    private String logisticsId;

    @Schema(description = "电子面单客户名称")
    private String customerName;

    @Schema(description = "月结编码")
    private String monthCode;

    @Schema(description = "发货站点")
    private String sendSite;

    @Schema(description = "发货人")
    private String sendStaff;

    @Schema(description = "是否使用电子面单")
    private boolean faceSheetFlag;

    @Schema(description = "支付方式")
    private String payType;

    @Schema(description = "快递类型")
    private String expType;

    @Schema(description = "合作方名称")
    private String partnerName;
}
