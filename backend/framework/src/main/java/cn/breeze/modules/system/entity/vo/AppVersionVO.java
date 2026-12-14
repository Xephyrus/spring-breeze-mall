package cn.breeze.modules.system.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * APP版本
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class AppVersionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "版本号")
    private String version;

    @Schema(description = "版本名称")
    private String versionName;

    @Schema(description = "更新内容")
    private String content;

    @Schema(description = "是否强制更新")
    private Boolean forceUpdate;

    @Schema(description = "下载地址")
    private String downloadUrl;

    @Schema(description = "类型")
    private String type;

    @Schema(description = "版本更新时间")
    private Date versionUpdateDate;
}
