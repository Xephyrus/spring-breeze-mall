package cn.breeze.timetask.handler.impl.goods;

import cn.breeze.common.utils.DateUtil;
import cn.breeze.common.utils.Numbers;
import cn.breeze.modules.goods.service.GoodsService;
import cn.breeze.modules.member.service.MemberEvaluationService;
import cn.breeze.timetask.handler.EveryDayExecute;
import java.util.Date;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 商品定时器
 *
 * @author Chopper
 * @since 2021/3/18 3:23 下午
 */
@Component
@RequiredArgsConstructor
public class GoodsExecute implements EveryDayExecute {
    /**
     * 客户评价
     */
    private final MemberEvaluationService memberEvaluationService;
    /**
     * 商品
     */
    private final GoodsService goodsService;

    /**
     * 查询已上架的商品的评价数量并赋值
     */
    @Override
    public void execute() {

        // 查询上次统计到本次的评价数量
        List<Map<String, Object>> list = memberEvaluationService.memberEvaluationNum(DateUtil.yesterday(), new Date());

        for (Map<String, Object> map : list) {
            goodsService.addGoodsCommentNum(
                    Numbers.toInt(map.get("num").toString()),
                    map.get("goods_id").toString());
        }
    }
}
