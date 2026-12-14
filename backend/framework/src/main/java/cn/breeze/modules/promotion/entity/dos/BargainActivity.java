package cn.breeze.modules.promotion.entity.dos;

import cn.breeze.modules.promotion.entity.enums.BargainStatusEnum;
import cn.breeze.mybatis.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 砍价活动参与实体类
 *
 * @author qiuqiu
 * @since 2020-7-1 10:44 上午
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("breeze_bargain_activity")
@Schema(description = "砍价活动参与对象")
public class BargainActivity extends BaseEntity {

    private static final long serialVersionUID = -1583030890805926292L;

    @Schema(description = "砍价商品id")
    private String bargainActivityGoodsId;

    @Schema(description = "发起砍价活动客户id")
    private String memberId;

    @Schema(description = "发起砍价活动客户名称")
    private String memberName;

    @Schema(description = "剩余购买金额")
    private Double surplusPrice;

    @Schema(description = "砍价最低购买金额")
    private Double purchasePrice;

    @Schema(description = "砍价商品skuId")
    private String skuId;

    @Schema(description = "货品名称")
    private String goodsName;

    @Schema(description = "缩略图")
    private String thumbnail;

    /**
     * @see BargainStatusEnum
     */
    @Schema(description = "砍价活动状态")
    private String status;
}
