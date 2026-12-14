package cn.breeze.modules.message.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 商家消息
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class StoreMessageVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "消息ID")
    private String messageId;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;
}
