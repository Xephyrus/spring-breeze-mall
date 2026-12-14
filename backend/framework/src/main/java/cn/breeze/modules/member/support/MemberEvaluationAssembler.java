package cn.breeze.modules.member.support;

import cn.breeze.common.enums.SwitchEnum;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.dos.MemberEvaluation;
import cn.breeze.modules.member.entity.dto.MemberEvaluationDTO;
import cn.breeze.modules.order.order.entity.dos.Order;

/**
 * 会员评价装配：评价参数 + 商品 + 会员 + 订单 → 待落库评价。
 *
 * <p>原来这些逻辑写在 {@code MemberEvaluation(MemberEvaluationDTO, GoodsSku, Member, Order)}
 * 构造器里（反射拷贝 + 显式赋值）。现在搬到服务层，实体保持纯数据。
 *
 * @author Bulishi
 */
public final class MemberEvaluationAssembler {

    private MemberEvaluationAssembler() {}

    /**
     * 装配会员评价。
     *
     * @param dto      评价参数
     * @param goodsSku 商品 SKU
     * @param member   会员
     * @param order    订单
     * @return 评价实体
     */
    public static MemberEvaluation create(MemberEvaluationDTO dto, GoodsSku goodsSku, Member member, Order order) {
        MemberEvaluation evaluation = new MemberEvaluation();
        // 复制评价信息
        MemberConvertMapper.INSTANCE.applyEvaluation(dto, evaluation);
        // 设置客户
        evaluation.setMemberId(member.getId());
        // 客户名称
        evaluation.setMemberName(member.getNickName());
        // 设置客户头像
        evaluation.setMemberProfile(member.getFace());
        // 商品名称
        evaluation.setGoodsName(goodsSku.getGoodsName());
        // 商品图片
        evaluation.setGoodsImage(goodsSku.getThumbnail());
        // 设置店铺ID
        evaluation.setStoreId(order.getStoreId());
        // 设置店铺名称
        evaluation.setStoreName(order.getStoreName());
        // 设置订单编号
        evaluation.setOrderNo(order.getSn());
        // 子订单编号：评价以子订单为唯一单位（显式赋值）
        evaluation.setOrderItemSn(dto.getOrderItemSn());
        // 是否包含图片
        evaluation.setHaveImage(Strings.isNotEmpty(dto.getImages()));
        // 默认开启评价
        evaluation.setStatus(SwitchEnum.OPEN.name());
        // 默认不置顶
        evaluation.setTop(false);
        return evaluation;
    }
}
