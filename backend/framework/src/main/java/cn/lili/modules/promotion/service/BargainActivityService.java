package cn.lili.modules.promotion.service;


import cn.lili.common.vo.PageVO;
import cn.lili.modules.promotion.entity.dos.BargainActivity;
import cn.lili.modules.promotion.entity.dos.BargainActivityLog;
import cn.lili.modules.promotion.entity.dto.search.BargainActivityQuery;
import cn.lili.modules.promotion.entity.dto.search.BargainActivitySearchParams;
import cn.lili.modules.promotion.entity.vos.bargain.BargainActivityVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;


/**
 * 砍价活动参与记录业务层
 *
 * @author qiuqiu
 * @date 2021/7/1 9:45 上午
 */
public interface BargainActivityService extends IService<BargainActivity> {

    /**
     * 获取砍价活动
     *
     * @param kanJiaActivitySearchParams 砍价活动搜索参数
     * @return 砍价活动
     */
    BargainActivity getKanjiaActivity(BargainActivitySearchParams kanJiaActivitySearchParams);

    /**
     * 获取砍价活动
     * <p>
     * 有值说明是已参加的砍价活动
     * 没有值说明是未参加的砍价活动
     *
     * @param kanJiaActivitySearchParams 砍价活动搜索参数
     * @return 砍价活动
     */
    BargainActivityVO getKanjiaActivityVO(BargainActivitySearchParams kanJiaActivitySearchParams);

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
     * @param kanJiaActivityId 活动id
     * @return 砍价详细
     */
    BargainActivityLog helpKanJia(String kanJiaActivityId);

    /**
     * 根据条件查询我参与的砍价活动
     *
     * @param kanJiaActivityQuery 砍价活动查询条件
     * @param page                分页对象
     * @return 我参与的砍价活动信息
     */
    IPage<BargainActivity> getForPage(BargainActivityQuery kanJiaActivityQuery, PageVO page);


    /**
     * 结束砍价活动
     *
     * @param kanjiaId 砍价活动id
     * @return 是否更新成功
     */
    boolean endKanjiaActivity(String kanjiaId);
}