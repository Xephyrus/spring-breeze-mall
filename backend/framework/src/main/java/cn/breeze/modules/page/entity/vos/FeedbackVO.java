package cn.breeze.modules.page.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 意见反馈
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class FeedbackVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "内容")
    private String context;

    @Schema(description = "手机号（脱敏）")
    @cn.breeze.common.security.sensitive.Sensitive(
            strategy = cn.breeze.common.security.sensitive.enums.SensitiveStrategy.PHONE)
    private String mobile;

    @Schema(description = "图片")
    private String images;

    @Schema(description = "类型")
    private String type;
}
