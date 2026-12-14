package cn.breeze.modules.member.entity.vo;

import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dos.MemberEvaluation;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会员评价视图（含图片列表）。
 *
 * <p>**不继承实体**：字段显式列出，实体新增字段不会自动进入接口响应。
 *
 * @author Bulishi
 */
@Data
@NoArgsConstructor
public class MemberEvaluationVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "会员头像")
    private String memberProfile;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "商品图片")
    private String goodsImage;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "子订单号")
    private String orderItemSn;

    @Schema(description = "评分等级")
    private String grade;

    @Schema(description = "评价内容")
    private String content;

    @Schema(description = "评价图片")
    private String images;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "回复内容")
    private String reply;

    @Schema(description = "回复图片")
    private String replyImage;

    @Schema(description = "是否包含图片")
    private Boolean haveImage;

    @Schema(description = "是否包含回复图片")
    private Boolean haveReplyImage;

    @Schema(description = "是否已回复")
    private boolean replyStatus;

    @Schema(description = "是否置顶")
    private Boolean top;

    @Schema(description = "物流评分")
    private Integer deliveryScore;

    @Schema(description = "服务评分")
    private Integer serviceScore;

    @Schema(description = "描述评分")
    private Integer descriptionScore;

    @Schema(description = "评价图片列表")
    private List<String> evaluationImages;

    @Schema(description = "回复图片列表")
    private List<String> replyEvaluationImages;

    public MemberEvaluationVO(MemberEvaluation memberEvaluation) {
        MemberConvertMapper.INSTANCE.copyEvaluation(memberEvaluation, this);
    }
}
