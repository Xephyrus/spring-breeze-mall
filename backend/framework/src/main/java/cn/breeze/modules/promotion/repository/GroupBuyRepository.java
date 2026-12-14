package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.GroupBuy;
import cn.breeze.modules.promotion.mapper.GroupBuyMapper;
import org.springframework.stereotype.Repository;

/**
 * GroupBuy 促销数据访问（通用促销 CRUD，复用 {@link PromotionRepository}）。
 *
 * @author Bulbasaur
 * @since 2026-12-15
 */
@Repository
public class GroupBuyRepository extends PromotionRepository<GroupBuy> {

    /**
     * 构造器。
     *
     * @param mapper GroupBuy Mapper
     */
    public GroupBuyRepository(GroupBuyMapper mapper) {
        super(mapper);
    }
}
