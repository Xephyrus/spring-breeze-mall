package cn.breeze.modules.goods.service;

import cn.breeze.modules.goods.entity.dos.StudioCommodity;

/**
 * 直播间-商品关联业务层
 *
 * @author Bulbasaur
 * @since 2021/5/17 3:19 下午
 */
public interface StudioCommodityService {

    /**
     * 新增直播间-商品关联。
     *
     * @param studioCommodity 关联
     * @return 是否成功
     */
    boolean save(StudioCommodity studioCommodity);
}
