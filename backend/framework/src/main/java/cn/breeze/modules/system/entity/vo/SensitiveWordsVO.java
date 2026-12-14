package cn.breeze.modules.system.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 敏感词
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
@Schema(description = "敏感词")
public class SensitiveWordsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "敏感词")
    private String sensitiveWord;
}
