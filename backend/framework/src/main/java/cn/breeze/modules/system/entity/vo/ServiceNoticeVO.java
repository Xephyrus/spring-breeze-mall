package cn.breeze.modules.system.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 服务通知
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
@Schema(description = "服务通知")
public class ServiceNoticeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "banner图")
    private String bannerImage;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "副标题")
    private String subTitle;

    @Schema(description = "跳转链接")
    private String toUrl;

    @Schema(description = "内容")
    private String content;
}
