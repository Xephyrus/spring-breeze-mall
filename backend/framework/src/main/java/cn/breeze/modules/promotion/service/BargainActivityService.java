package cn.breeze.modules.promotion.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.promotion.entity.dos.BargainActivity;
import cn.breeze.modules.promotion.entity.dos.BargainActivityLog;
import cn.breeze.modules.promotion.entity.dto.search.BargainActivityQuery;
import cn.breeze.modules.promotion.entity.dto.search.BargainActivitySearchParams;
import cn.breeze.modules.promotion.entity.vos.bargain.BargainActivityVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 砍价活动参与记录业务层
 *
 * @author qiuqiu
 * @date 2021/7/1 9:45 上午
 */
public interface BargainActivityService {

    /**
     * 按主键查询砍价活动。
     *
     * @param id 主键
     * @return 活动，不存在时返回 null
     */
    BargainActivity getById(String id);

    /**
     * 获取砍价活动
     *
     * @param bargainActivitySearchParams 砍价活动搜索参数
     * @return 砍价活动
     */
    BargainActivity getBargainActivity(BargainActivitySearchParams bargainActivitySearchParams);

    /**
     * 获取砍价活动
     * <p>
     * 有值说明是已参加的砍价活动
     * 没有值说明是未参加的砍价活动
     *
     * @param bargainActivitySearchParams 砍价活动搜索参数
     * @return 砍价活动
     */
    BargainActivityVO getBargainActivityVO(BargainActivitySearchParams bargainActivitySearchParams);

    /**
     * 发起人发起砍价活动
     *
     * @param id 活动ID
     * @return
     */
    BargainActivityLog add(String id);

    /**
     * 帮砍
     *
     * @param bargainActivityId 活动id
     * @return 砍价详细
     */
    BargainActivityLog helpBargain(String bargainActivityId);

    /**
     * 根据条件查询我参与的砍价活动
     *
     * @param bargainActivityQuery 砍价活动查询条件
     * @param page                分页对象
     * @return 我参与的砍价活动信息
     */
    IPage<BargainActivity> getForPage(BargainActivityQuery bargainActivityQuery, PageVO page);

    /**
     * 结束砍价活动
     *
     * @param bargainId 砍价活动id
     * @return 是否更新成功
     */
    boolean endBargainActivity(String bargainId);
}
