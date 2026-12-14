package cn.breeze.modules.promotion.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.promotion.entity.dos.BargainActivityLog;
import cn.breeze.modules.promotion.entity.dto.BargainActivityDTO;
import cn.breeze.modules.promotion.entity.dto.search.BargainActivityLogQuery;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 砍价活动日志业务层
 *
 * @author qiuqiu
 * @date 2021/7/1 9:45 上午
 */
public interface BargainActivityLogService {

    /**
     * 查某会员在某砍价活动下的参与记录。
     *
     * @param activityId 活动 ID
     * @param memberId   会员 ID
     * @return 参与记录，不存在时返回 null
     */
    BargainActivityLog getByActivityAndMember(String activityId, String memberId);

    /**
     * 新增参与记录。
     *
     * @param log 记录
     * @return 是否成功
     */
    boolean save(BargainActivityLog log);

    /**
     * 根据砍价参与记录id查询砍价记录
     *
     * @param bargainActivityLogQuery 砍价活动帮砍信息
     * @param pageVO                 分页信息
     * @return 砍价日志
     */
    IPage<BargainActivityLog> getForPage(BargainActivityLogQuery bargainActivityLogQuery, PageVO pageVO);

    /**
     * 砍一刀
     *
     * @param bargainActivityDTO 砍价记录
     * @return
     */
    BargainActivityLog addBargainActivityLog(BargainActivityDTO bargainActivityDTO);
}
