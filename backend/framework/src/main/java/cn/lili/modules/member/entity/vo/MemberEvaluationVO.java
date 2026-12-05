package cn.lili.modules.member.entity.vo;

import cn.lili.modules.member.convert.MemberConvertMapper;
import cn.lili.modules.member.entity.dos.MemberEvaluation;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 客户评价VO
 *
 * @author Bulbasaur
 * @since 2020/11/30 15:00
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class MemberEvaluationVO extends MemberEvaluation {

    private static final long serialVersionUID = 6696978796248845481L;

    @Schema(description = "评论图片")
    private List<String> evaluationImages;

    @Schema(description = "回复评论图片")
    private List<String> replyEvaluationImages;

    public MemberEvaluationVO(MemberEvaluation memberEvaluation) {
        MemberConvertMapper.INSTANCE.copyEvaluation(memberEvaluation, this);
    }
}
