package cn.breeze.modules.page.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 页面详情视图。
 *
 * @author paulGao
 * @since 2020-05-06
 */
@Data
@NoArgsConstructor
@Schema(description = "页面详情")
public class PageDataDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "页面名称")
    private String name;

    @Schema(description = "页面数据")
    private String pageData;

    @Schema(description = "是否展示")
    private String pageShow;

    @Schema(description = "页面类型")
    private String pageType;

    @Schema(description = "客户端类型")
    private String pageClientType;

    @Schema(description = "编号")
    private String num;
}
