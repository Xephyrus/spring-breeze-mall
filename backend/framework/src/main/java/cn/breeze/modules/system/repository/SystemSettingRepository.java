package cn.breeze.modules.system.repository;

import cn.breeze.modules.member.mapper.StoreLogisticsMapper;
import cn.breeze.modules.store.entity.dos.StoreLogistics;
import cn.breeze.modules.system.entity.dos.AppVersion;
import cn.breeze.modules.system.entity.dos.Logistics;
import cn.breeze.modules.system.entity.dos.Region;
import cn.breeze.modules.system.mapper.AppVersionMapper;
import cn.breeze.modules.system.mapper.LogisticsMapper;
import cn.breeze.modules.system.mapper.RegionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 系统基础数据（APP 版本 / 物流公司 / 店铺物流设置 / 行政区划）数据访问。
 *
 * <p>这四张表都是「低频变更、高频读取」的字典类数据，共享一个 Repository。
 * 注意 {@code StoreLogistics} 的实体与 mapper 在 **member** 模块（历史归属），不是 system。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class SystemSettingRepository {

    private final AppVersionMapper appVersionMapper;
    private final LogisticsMapper logisticsMapper;
    private final StoreLogisticsMapper storeLogisticsMapper;
    private final RegionMapper regionMapper;

    /**
     * 判断「同类型 APP 下同一版本号」是否已存在（新增/编辑去重）。
     *
     * <p>编辑时排除自身：不排除的话，保存未改版本号的记录会被判成重复。
     *
     * @param version 版本号
     * @param type    APP 类型
     * @param excludeId 需要排除的主键，可为空
     * @return 是否已存在
     */
    public boolean existsByVersionAndType(String version, String type, String excludeId) {
        return appVersionMapper.selectCount(new LambdaQueryWrapper<AppVersion>()
                        .eq(AppVersion::getVersion, version)
                        .eq(AppVersion::getType, type)
                        .ne(excludeId != null, AppVersion::getId, excludeId))
                > 0;
    }

    /**
     * APP 版本分页，创建时间倒序；类型为空时不过滤。
     *
     * @param page 分页参数
     * @param type APP 类型，可为空
     * @return 分页结果
     */
    public IPage<AppVersion> pageByType(IPage<AppVersion> page, String type) {
        return appVersionMapper.selectPage(
                page,
                new LambdaQueryWrapper<AppVersion>()
                        .eq(type != null && !type.isEmpty(), AppVersion::getType, type)
                        .orderByDesc(AppVersion::getCreateTime));
    }

    /**
     * 按编码查物流公司（顺丰等固定编码）。
     *
     * <p>沿用 `selectOne`：编码重复是数据错误，暴露比随机取一条安全。
     *
     * @param code 物流公司编码
     * @return 物流公司（不存在时为空）
     */
    public Optional<Logistics> findLogisticsByCode(String code) {
        return Optional.ofNullable(
                logisticsMapper.selectOne(new LambdaQueryWrapper<Logistics>().eq(Logistics::getCode, code)));
    }

    /**
     * 查店铺绑定的某物流公司设置（面单参数）。
     *
     * @param logisticsId 物流公司主键
     * @param storeId     店铺主键
     * @return 设置（不存在时为空）
     */
    public Optional<StoreLogistics> findStoreLogistics(String logisticsId, String storeId) {
        return Optional.ofNullable(storeLogisticsMapper.selectOne(new LambdaQueryWrapper<StoreLogistics>()
                .eq(StoreLogistics::getLogisticsId, logisticsId)
                .eq(StoreLogistics::getStoreId, storeId)));
    }

    /**
     * 查当前启用的物流公司（买家端下拉）。
     *
     * @param disabled 停用标记（启用时为指定值）
     * @return 物流公司列表
     */
    public List<Logistics> listEnabledLogistics(String disabled) {
        return logisticsMapper.selectList(new LambdaQueryWrapper<Logistics>().eq(Logistics::getDisabled, disabled));
    }

    /**
     * 清空行政区划（同步新数据前调用，保留 id=-1 的根节点）。
     *
     * @return 影响行数
     */
    public int deleteAllRegionsExceptRoot() {
        return regionMapper.delete(new QueryWrapper<Region>().ne("id", "-1"));
    }

    /**
     * 按名称查行政区划（取最新一条，重名时容错）。
     *
     * @param name 区划名称
     * @return 区划（不存在时为空）
     */
    public Optional<Region> findRegionByName(String name) {
        return Optional.ofNullable(
                regionMapper.selectOne(new LambdaQueryWrapper<Region>().eq(Region::getName, name), false));
    }

    /**
     * 按父级查下级行政区划。
     *
     * @param parentId 父级主键
     * @return 区划列表
     */
    public List<Region> listRegionsByParentId(String parentId) {
        return regionMapper.selectList(new LambdaQueryWrapper<Region>().eq(Region::getParentId, parentId));
    }

    /**
     * 按城市编码 + 区县名查行政区划。
     *
     * @param cityCode 城市编码
     * @param townName 区县名
     * @return 区划（不存在时为空）
     */
    public Optional<Region> findRegionByCityCodeAndName(String cityCode, String townName) {
        return Optional.ofNullable(regionMapper.selectOne(
                new QueryWrapper<Region>().eq("city_code", cityCode).eq("name", townName), false));
    }

    /**
     * 按层级集合查行政区划（省 + 市，用于构建城市树）。
     *
     * @param levels 层级集合
     * @return 区划列表
     */
    public List<Region> listRegionsByLevels(java.util.Collection<String> levels) {
        return regionMapper.selectList(new LambdaQueryWrapper<Region>().in(Region::getLevel, levels));
    }

    /* ------------------------------------------------------------------ */
    /* APP 版本                                                            */
    /* ------------------------------------------------------------------ */

    /**
     * 查某类型 APP 的最新版本。
     *
     * @param appType APP 类型
     * @return 最新版本（不存在时为空）
     */
    public Optional<AppVersion> findLatestAppVersion(String appType) {
        return Optional.ofNullable(appVersionMapper.getLatestVersion(appType));
    }

    /**
     * 新增 APP 版本。
     *
     * @param appVersion 版本
     * @return 是否成功
     */
    public boolean insertAppVersion(AppVersion appVersion) {
        return appVersionMapper.insert(appVersion) > 0;
    }

    /**
     * 按主键查 APP 版本。
     *
     * @param id 主键
     * @return 版本（不存在时为空）
     */
    public Optional<AppVersion> findAppVersionById(String id) {
        return Optional.ofNullable(appVersionMapper.selectById(id));
    }

    /**
     * 按主键更新 APP 版本。
     *
     * @param appVersion 版本
     * @return 是否成功
     */
    public boolean updateAppVersion(AppVersion appVersion) {
        return appVersionMapper.updateById(appVersion) > 0;
    }

    /**
     * 按主键删除 APP 版本。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteAppVersionById(String id) {
        return appVersionMapper.deleteById(id) > 0;
    }

    /* ------------------------------------------------------------------ */
    /* 物流公司                                                            */
    /* ------------------------------------------------------------------ */

    /**
     * 按主键查物流公司。
     *
     * @param id 主键
     * @return 物流公司（不存在时为空）
     */
    public Optional<Logistics> findLogisticsById(String id) {
        return Optional.ofNullable(logisticsMapper.selectById(id));
    }

    /**
     * 物流公司分页。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    public IPage<Logistics> pageLogistics(IPage<Logistics> page) {
        return logisticsMapper.selectPage(page, null);
    }

    /**
     * 新增物流公司。
     *
     * @param logistics 物流公司
     * @return 是否成功
     */
    public boolean insertLogistics(Logistics logistics) {
        return logisticsMapper.insert(logistics) > 0;
    }

    /**
     * 按主键更新物流公司。
     *
     * @param logistics 物流公司
     * @return 是否成功
     */
    public boolean updateLogistics(Logistics logistics) {
        return logisticsMapper.updateById(logistics) > 0;
    }

    /**
     * 按主键删除物流公司。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteLogisticsById(String id) {
        return logisticsMapper.deleteById(id) > 0;
    }

    /**
     * 按主键查询行政区划。
     *
     * @param id 主键
     * @return 行政区划（不存在时为空）
     */
    public Optional<Region> findRegionById(String id) {
        return Optional.ofNullable(regionMapper.selectById(id));
    }

    /**
     * 新增行政区划。
     *
     * @param region 行政区划
     * @return 是否成功
     */
    public boolean insertRegion(Region region) {
        return regionMapper.insert(region) > 0;
    }

    /**
     * 按主键更新行政区划。
     *
     * @param region 行政区划
     * @return 是否成功
     */
    public boolean updateRegion(Region region) {
        return regionMapper.updateById(region) > 0;
    }

    /**
     * 批量新增行政区划（同步高德数据时分批落库）。
     *
     * @param regions 行政区划列表
     * @return 是否全部成功
     */
    public boolean saveRegionsBatch(List<Region> regions) {
        if (regions == null || regions.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (Region region : regions) {
            inserted += regionMapper.insert(region);
        }
        return inserted == regions.size();
    }

    /**
     * 按主键批量删除行政区划。
     *
     * @param ids 主键集合
     * @return 是否删除了至少一行
     */
    public boolean deleteRegionsByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        return regionMapper.deleteByIds(ids) > 0;
    }
}
