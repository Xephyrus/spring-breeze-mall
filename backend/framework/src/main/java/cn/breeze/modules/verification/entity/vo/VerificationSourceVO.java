package cn.breeze.modules.verification.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 核验源
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class VerificationSourceVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "资源")
    private String resource;

    @Schema(description = "类型")
    private String type;
}
