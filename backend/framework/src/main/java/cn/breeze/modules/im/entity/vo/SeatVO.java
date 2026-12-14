package cn.breeze.modules.im.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 客服坐席视图。
 *
 * <p>**不再继承 {@code Seat} 实体**：实体带 `password`（坐席密码），
 * 继承会让坐席列表接口把它序列化出去；同时继承也导致了
 * `SeatServiceImpl.seatVoList` 里 `(SeatVO) item` 这种必然失败的强转。
 *
 * @author Chopper
 * @version v1.0
 * 2022-02-10 15:02
 */
@Data
@Schema(description = "客服坐席VO")
@NoArgsConstructor
@AllArgsConstructor
public class SeatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "坐席ID")
    private String id;

    @Schema(description = "租户ID（店铺ID）")
    private String tenantId;

    @Schema(description = "坐席用户名")
    private String username;

    @Schema(description = "头像")
    private String face;

    @Schema(description = "昵称")
    private String nickName;

    @Schema(description = "是否禁用")
    private Boolean disabled;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "在线状态")
    private String onlineStatus;
}
