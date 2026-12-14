package cn.breeze.modules.store.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import lombok.Data;

/**
 * 店铺自提点保存参数。
 *
 * <p>替代直接接收 {@code StoreAddress} 实体：`storeId`、`id` 由服务端决定，不由请求体决定。
 *
 * @author Bulishi
 */
@Data
public class StoreAddressSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "自提点名称不能为空")
    @Schema(description = "自提点名称")
    private String addressName;

    @Schema(description = "自提点定位")
    private String center;

    @NotBlank(message = "自提点地址不能为空")
    @Schema(description = "自提点地址")
    private String address;

    @NotBlank(message = "自提点电话不能为空")
    @Schema(description = "自提点电话")
    private String mobile;
}
