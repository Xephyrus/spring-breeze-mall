package cn.breeze.modules.im.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 坐席设置
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class SeatSettingVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "欢迎语")
    private String welcome;

    @Schema(description = "离线自动回复")
    private String outLineAutoReply;

    @Schema(description = "长时间未回复自动回复")
    private String longTermAutoReply;
}
