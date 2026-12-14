package cn.breeze.modules.statistics.repository;

import cn.breeze.modules.order.order.entity.dos.StoreFlow;
import cn.breeze.modules.statistics.entity.vo.CategoryStatisticsDataVO;
import cn.breeze.modules.statistics.entity.vo.GoodsStatisticsDataVO;
import cn.breeze.modules.statistics.entity.vo.StoreStatisticsDataVO;
import cn.breeze.modules.statistics.mapper.StoreFlowStatisticsMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import java.util.Date;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.logging.LogFactory;
import org.springframework.stereotype.Repository;

/**
 * 店铺流水统计（商品/分类/店铺维度聚合）数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-15
 */
@Repository
@RequiredArgsConstructor
public class StoreFlowStatisticsRepository {

    private final StoreFlowStatisticsMapper storeFlowStatisticsMapper;

    /**
     * 商品维度统计（按商品聚合）。
     *
     * @param page         分页参数
     * @param queryWrapper 查询条件
     * @return 商品统计列表
     */
    public List<GoodsStatisticsDataVO> getGoodsStatisticsData(
            IPage<GoodsStatisticsDataVO> page, Wrapper<GoodsStatisticsDataVO> queryWrapper) {
        return storeFlowStatisticsMapper.getGoodsStatisticsData(page, queryWrapper);
    }

    /**
     * 分类维度统计（按分类聚合）。
     *
     * @param queryWrapper 查询条件
     * @return 分类统计列表
     */
    public List<CategoryStatisticsDataVO> getCategoryStatisticsData(Wrapper<CategoryStatisticsDataVO> queryWrapper) {
        return storeFlowStatisticsMapper.getCateGoryStatisticsData(queryWrapper);
    }

    /**
     * 店铺维度统计（按店铺聚合）。
     *
     * @param page         分页参数
     * @param queryWrapper 查询条件
     * @return 店铺统计列表
     */
    public List<StoreStatisticsDataVO> getStoreStatisticsData(
            IPage<GoodsStatisticsDataVO> page, Wrapper<GoodsStatisticsDataVO> queryWrapper) {
        return storeFlowStatisticsMapper.getStoreStatisticsData(page, queryWrapper);
    }

    /**
     * 查付款人数（限定店铺）。
     *
     * @param storeId   店铺 ID
     * @param startTime 起始时间
     * @param endTime   结束时间
     * @return 付款人数
     */
    public Long countPayersByStore(String storeId, Date startTime, Date endTime) {
        return storeFlowStatisticsMapper.countPayersByStore(storeId, startTime, endTime);
    }

    /**
     * 查付款人数（全平台）。
     *
     * @param startTime 起始时间
     * @param endTime   结束时间
     * @return 付款人数
     */
    public Long countPayers(Date startTime, Date endTime) {
        return storeFlowStatisticsMapper.countPayers(startTime, endTime);
    }

    /**
     * 执行聚合查询并取首行结果（沿用 IService.getMap 的取首条/空返 null 规则）。
     *
     * @param queryWrapper 聚合条件
     * @return 首条聚合结果，无记录时为 null
     */
    public Map<String, Object> getMap(QueryWrapper<StoreFlow> queryWrapper) {
        return SqlHelper.getObject(
                LogFactory.getLog(StoreFlowStatisticsRepository.class),
                storeFlowStatisticsMapper.selectMaps(queryWrapper));
    }
}
