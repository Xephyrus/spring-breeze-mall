package cn.breeze.modules.statistics.service;

import cn.breeze.modules.member.entity.vo.MemberDistributionVO;
import cn.breeze.modules.statistics.entity.dos.PlatformViewData;
import cn.breeze.modules.statistics.entity.dto.StatisticsQueryParam;
import cn.breeze.modules.statistics.entity.vo.OnlineMemberVO;
import cn.breeze.modules.statistics.entity.vo.PlatformViewVO;
import java.util.List;

/**
 * 平台PV统计
 *
 * @author Bulbasaur
 * @since 2020/12/9 11:06
 */
public interface PlatformViewService {

    /**
     * 批量新增流量记录（定时任务把缓存 PV/UV 落库）。
     *
     * @param dataList 流量记录列表
     * @return 是否全部成功
     */
    boolean saveBatch(java.util.List<PlatformViewData> dataList);

    /**
     * 当前在线人数
     *
     * @return
     */
    Long online();

    /**
     * 客户分布
     *
     * @return
     */
    List<MemberDistributionVO> memberDistribution();

    /**
     * 在线人数记录
     *
     * @return
     */
    List<OnlineMemberVO> statisticsOnline();

    /**
     * 数据查询
     *
     * @param queryParam
     * @return
     */
    List<PlatformViewVO> list(StatisticsQueryParam queryParam);

    /**
     * 查询累计访客数
     *
     * @param queryParam
     * @return
     */
    Integer countUv(StatisticsQueryParam queryParam);
}
