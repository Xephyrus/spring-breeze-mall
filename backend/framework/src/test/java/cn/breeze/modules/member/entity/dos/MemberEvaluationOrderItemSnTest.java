package cn.breeze.modules.member.entity.dos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.member.entity.dto.MemberEvaluationDTO;
import cn.breeze.modules.member.support.MemberEvaluationAssembler;
import cn.breeze.modules.order.order.entity.dos.Order;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 评价实体对子订单维度的承载。
 *
 * <p>评价的唯一单位是子订单（`breeze_order_item.sn`），V14 给 `breeze_member_evaluation.order_item_sn`
 * 加了唯一索引。实体构造时如果没把 DTO 里的 `orderItemSn` 带过去，唯一索引就永远是 NULL，
 * 约束形同虚设，所以这里专门盯住这个映射。
 *
 * @author Bulishi
 */
class MemberEvaluationOrderItemSnTest {

    private MemberEvaluationDTO dto(String orderItemSn) {
        MemberEvaluationDTO dto = new MemberEvaluationDTO();
        dto.setOrderItemSn(orderItemSn);
        dto.setGoodsId("G-1");
        dto.setSkuId("SKU-1");
        dto.setGrade("GOOD");
        dto.setContent("好用");
        dto.setDeliveryScore(5);
        dto.setDescriptionScore(5);
        dto.setServiceScore(5);
        return dto;
    }

    private GoodsSku sku() {
        GoodsSku sku = new GoodsSku();
        sku.setId("SKU-1");
        sku.setGoodsName("测试商品");
        sku.setThumbnail("https://example.com/a.png");
        return sku;
    }

    @Test
    @DisplayName("构造评价时把子订单编号带到实体上（唯一索引的取值来源）")
    void copiesOrderItemSnFromDto() {
        MemberEvaluation evaluation = MemberEvaluationAssembler.create(dto("OI-1"), sku(), member("M-1"), order("O-1"));

        assertEquals("OI-1", evaluation.getOrderItemSn());
        assertEquals("O-1", evaluation.getOrderNo());
    }

    @Test
    @DisplayName("DTO 没带子订单编号时保持为空，不伪造")
    void leavesOrderItemSnNullWhenDtoMissing() {
        MemberEvaluation evaluation = MemberEvaluationAssembler.create(dto(null), sku(), member("M-1"), order("O-1"));

        assertNull(evaluation.getOrderItemSn());
    }

    private cn.breeze.modules.member.entity.dos.Member member(String id) {
        cn.breeze.modules.member.entity.dos.Member member = new cn.breeze.modules.member.entity.dos.Member();
        member.setId(id);
        member.setNickName("买家");
        member.setFace("face.png");
        return member;
    }

    private Order order(String sn) {
        Order order = new Order();
        order.setSn(sn);
        order.setStoreId("S-1");
        order.setStoreName("测试店铺");
        return order;
    }
}
