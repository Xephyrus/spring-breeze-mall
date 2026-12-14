package cn.breeze.modules.promotion.entity.dos;

import cn.breeze.mybatis.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 砍价活动商品实体类
 *
 * @author qiuqiu
 * @date 2020-7-1 10:44 上午
 */
@Data
@TableName("breeze_bargain_activity_log")
@Schema(description = "砍价活动日志")
@EqualsAndHashCode(callSuper = false)
public class BargainActivityLog extends BaseEntity {

    private static final long serialVersionUID = 3977352717995562783L;

    @Schema(description = "砍价活动参与记录id")
    private String bargainActivityId;

    @Schema(description = "砍价客户id")
    private String bargainMemberId;

    @Schema(description = "砍价客户名称")
    private String bargainMemberName;

    @Schema(description = "砍价客户头像")
    private String bargainMemberFace;

    @Schema(description = "砍价金额")
    private Double bargainPrice;

    @Schema(description = "剩余购买金额")
    private Double surplusPrice;
}
