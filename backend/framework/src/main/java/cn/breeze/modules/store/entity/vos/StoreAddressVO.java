package cn.breeze.modules.store.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 店铺自提点视图（接口出参）。
 *
 * @author Bulishi
 */
@Data
@NoArgsConstructor
public class StoreAddressVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "自提点ID")
    private String id;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "自提点名称")
    private String addressName;

    @Schema(description = "自提点定位")
    private String center;

    @Schema(description = "自提点地址")
    private String address;

    @Schema(description = "自提点电话")
    private String mobile;

    @Schema(description = "创建时间")
    private Date createTime;
}
