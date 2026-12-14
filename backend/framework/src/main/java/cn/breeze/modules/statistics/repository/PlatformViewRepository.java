package cn.breeze.modules.statistics.repository;

import cn.breeze.modules.statistics.entity.dos.PlatformViewData;
import cn.breeze.modules.statistics.mapper.PlatformViewMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 平台流量统计（PV/UV）数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-15
 */
@Repository
@RequiredArgsConstructor
public class PlatformViewRepository {

    private final PlatformViewMapper platformViewMapper;

    /**
     * 查某时间区间内某店铺的流量记录（店铺为空按平台 -1 处理）。
     *
     * @param startTime 起始时间
     * @param endTime   结束时间
     * @param storeId   店铺 ID，可为空（空表示平台）
     * @return 流量记录列表
     */
    public List<PlatformViewData> listByDateRange(Date startTime, Date endTime, String storeId) {
        return platformViewMapper.selectList(new LambdaQueryWrapper<PlatformViewData>()
                .between(PlatformViewData::getDate, startTime, endTime)
                .eq(PlatformViewData::getStoreId, storeId == null || storeId.isEmpty() ? "-1" : storeId));
    }

    /**
     * 查某时间区间内某店铺的累计访客数。
     *
     * @param startTime 起始时间
     * @param endTime   结束时间
     * @param storeId   店铺 ID，可为空（空表示平台 -1）
     * @return 累计访客数
     */
    public Integer countUv(Date startTime, Date endTime, String storeId) {
        QueryWrapper<PlatformViewData> queryWrapper = new QueryWrapper<>();
        queryWrapper.between("date", startTime, endTime);
        queryWrapper.eq("store_id", storeId == null || storeId.isEmpty() ? -1 : storeId);
        return platformViewMapper.count(queryWrapper);
    }

    /**
     * 批量新增流量记录（定时任务把缓存 PV/UV 落库）。
     *
     * @param dataList 流量记录列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<PlatformViewData> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (PlatformViewData data : dataList) {
            inserted += platformViewMapper.insert(data);
        }
        return inserted == dataList.size();
    }
}
