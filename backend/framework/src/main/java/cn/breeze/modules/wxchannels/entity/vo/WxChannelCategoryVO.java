package cn.breeze.modules.wxchannels.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 视频号类目
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class WxChannelCategoryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "视频号类目ID")
    private String wxCategoryId;

    @Schema(description = "视频号类目名称")
    private String wxCategoryName;

    @Schema(description = "平台类目ID")
    private String platformCategoryId;

    @Schema(description = "平台类目名称")
    private String platformCategoryName;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "资质材料")
    private String materials;
}
