package cn.breeze.modules.member.entity.dos;

import cn.breeze.common.security.sensitive.Sensitive;
import cn.breeze.common.security.sensitive.enums.SensitiveStrategy;
import cn.breeze.mybatis.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 客户商品评价
 *
 * @author Bulbasaur
 * @since 2020-02-25 14:10:16
 */
@Data
@TableName("breeze_member_evaluation")
@Schema(description = "客户商品评价")
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class MemberEvaluation extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "客户ID")
    private String memberId;

    @NotNull
    @Schema(description = "店铺ID")
    private String storeId;

    @NotNull
    @Schema(description = "店铺名称")
    private String storeName;

    @NotNull
    @Schema(description = "商品ID")
    private String goodsId;

    @NotNull
    @Schema(description = " SKU ID")
    private String skuId;

    @NotNull
    @Schema(description = "客户名称")
    @Sensitive(strategy = SensitiveStrategy.PHONE)
    private String memberName;

    @NotNull
    @Schema(description = "客户头像")
    private String memberProfile;

    @NotNull
    @Schema(description = "商品名称")
    private String goodsName;

    @NotNull
    @Schema(description = "商品图片")
    private String goodsImage;

    @NotNull
    @Schema(description = "订单号")
    private String orderNo;

    /**
     * 子订单编号。
     *
     * <p>评价的唯一单位是「子订单」而不是「订单」：一个订单有多个商品时，每个子订单各评一次。
     * 这个字段就是 (order_item_sn) 唯一索引的载体，历史数据可能为空（V14 迁移按
     * 订单号 + 商品 + 规格回填，无法唯一匹配的保持为空）。
     */
    @Schema(description = "子订单编号")
    private String orderItemSn;

    @NotNull
    @Schema(description = "好中差评 , GOOD：好评，MODERATE：中评，WORSE：差评", allowableValues = "GOOD,MODERATE,WORSE")
    private String grade;

    @NotNull
    @Schema(description = " 评价内容")
    private String content;

    @Schema(description = "评价图片")
    private String images;

    @NotNull
    @Schema(description = "状态  OPEN 正常 ,CLOSE 关闭 ")
    private String status;

    @Schema(description = "评价回复")
    private String reply;

    @Schema(description = "评价回复图片")
    private String replyImage;

    @Schema(description = "评论是否有图片 true 有 ,false 没有")
    private Boolean haveImage;

    @Schema(description = "回复是否有图片 true 有 ,false 没有")
    private Boolean haveReplyImage;

    @Schema(description = "回复状态")
    private boolean replyStatus;

    @Schema(description = "是否置顶")
    private Boolean top;

    @Schema(description = "物流评分")
    private Integer deliveryScore;

    @Schema(description = "服务评分")
    private Integer serviceScore;

    @Schema(description = "描述评分")
    private Integer descriptionScore;
}
