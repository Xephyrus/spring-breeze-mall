package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.mapper.StoreLogisticsMapper;
import cn.breeze.modules.store.entity.dos.StoreLogistics;
import cn.breeze.modules.system.entity.vo.StoreLogisticsVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 店铺物流公司数据访问。
 *
 * <p>「已选」「未选」「启用」「停用」都是围绕同一张关联表的不同子集查询，
 * 所以方法名直接写清楚是哪个子集，业务层不用再拼 Wrapper。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class StoreLogisticsRepository {

    private final StoreLogisticsMapper storeLogisticsMapper;

    /**
     * 查店铺已选的全部物流公司。
     *
     * @param storeId 店铺 ID
     * @return 物流公司视图列表
     */
    public List<StoreLogisticsVO> listSelected(String storeId) {
        return storeLogisticsMapper.getSelectedStoreLogistics(storeId);
    }

    /**
     * 查店铺已选物流公司的名称。
     *
     * @param storeId 店铺 ID
     * @return 名称列表
     */
    public List<String> listSelectedNames(String storeId) {
        return storeLogisticsMapper.getSelectedStoreLogisticsName(storeId);
    }

    /**
     * 查店铺已选且支持电子面单的物流公司。
     *
     * @param storeId 店铺 ID
     * @return 物流公司视图列表
     */
    public List<StoreLogisticsVO> listSelectedSupportingFaceSheet(String storeId) {
        return storeLogisticsMapper.getSelectedStoreLogisticsUseFaceSheet(storeId);
    }

    /**
     * 查店铺的全部物流公司（含未选）。
     *
     * @param storeId 店铺 ID
     * @return 物流公司视图列表
     */
    public List<StoreLogisticsVO> listAll(String storeId) {
        return storeLogisticsMapper.getStoreLogistics(storeId);
    }

    /**
     * 查店铺已启用的物流公司。
     *
     * @param storeId 店铺 ID
     * @return 物流公司视图列表
     */
    public List<StoreLogisticsVO> listOpen(String storeId) {
        return storeLogisticsMapper.getOpenStoreLogistics(storeId);
    }

    /**
     * 查店铺已停用的物流公司。
     *
     * @param storeId 店铺 ID
     * @return 物流公司视图列表
     */
    public List<StoreLogisticsVO> listClosed(String storeId) {
        return storeLogisticsMapper.getCloseStroreLogistics(storeId);
    }

    /**
     * 删除某店铺物流关联。
     *
     * @param storeId        店铺 ID
     * @param logisticsId    物流公司 ID
     * @return 删除行数
     */
    public int deleteByStoreAndLogistics(String storeId, String logisticsId) {
        return storeLogisticsMapper.delete(Wrappers.<StoreLogistics>lambdaQuery()
                .eq(StoreLogistics::getStoreId, storeId)
                .eq(StoreLogistics::getLogisticsId, logisticsId));
    }

    /**
     * 新增店铺物流关联。
     *
     * @param storeLogistics 关联
     * @return 是否成功
     */
    public boolean insert(StoreLogistics storeLogistics) {
        return storeLogisticsMapper.insert(storeLogistics) > 0;
    }

    /**
     * 删除某店铺的全部物流关联。
     *
     * @param storeId 店铺 ID
     * @return 删除行数
     */
    public int deleteByStoreId(String storeId) {
        return storeLogisticsMapper.delete(
                Wrappers.<StoreLogistics>lambdaQuery().eq(StoreLogistics::getStoreId, storeId));
    }

    /**
     * 查店铺与某物流公司的关联（用于「是否已选择」判断）。
     *
     * @param storeId     店铺 ID
     * @param logisticsId 物流公司 ID
     * @return 关联（不存在时为空）
     */
    public java.util.Optional<StoreLogistics> findByStoreAndLogistics(String storeId, String logisticsId) {
        return java.util.Optional.ofNullable(storeLogisticsMapper.selectOne(Wrappers.<StoreLogistics>lambdaQuery()
                .eq(StoreLogistics::getStoreId, storeId)
                .eq(StoreLogistics::getLogisticsId, logisticsId)));
    }
}
