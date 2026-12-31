package cn.breeze.modules.system.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.common.utils.HttpClientUtils;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.SnowFlake;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.system.entity.dos.Region;
import cn.breeze.modules.system.entity.vo.RegionVO;
import cn.breeze.modules.system.repository.SystemSettingRepository;
import cn.breeze.modules.system.service.RegionService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

/**
 * 行政地区业务层实现
 *
 * @author Chopper
 * @since 2020/12/2 11:11
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RegionServiceImpl implements RegionService {

    /**
     * 同步请求地址
     */
    private final String syncUrl =
            "https://restapi.amap.com/v3/config/district?subdistrict=4&key=e456d77800e2084a326f7b777278f89d";

    private final Cache<Object> cache;

    private final SystemSettingRepository systemSettingRepository;

    @Override
    public Region getById(String id) {
        return systemSettingRepository.findRegionById(id).orElse(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateById(Region region) {
        return systemSettingRepository.updateRegion(region);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean save(Region region) {
        return systemSettingRepository.insertRegion(region);
    }

    @Override
    public boolean removeByIds(List<String> idList) {
        return systemSettingRepository.deleteRegionsByIds(idList);
    }

    @Override
    public void synchronizationData(String url) {
        try {

            // 清空数据
            systemSettingRepository.deleteAllRegionsExceptRoot();

            // 读取数据
            String jsonString = HttpClientUtils.doGet(Strings.isEmpty(url) ? syncUrl : url, null);

            // 构造存储数据库的对象集合
            List<Region> regions = this.initData(jsonString);
            for (int i = 0; i < (regions.size() / 100 + (regions.size() % 100 == 0 ? 0 : 1)); i++) {
                int endPoint = Math.min((100 + (i * 100)), regions.size());
                systemSettingRepository.saveRegionsBatch(regions.subList(i * 100, endPoint));
            }
            // 删除缓存
            cache.vagueDel("{regions}");
        } catch (Exception e) {
            log.error("同步行政数据错误", e);
        }
    }

    /**
     * 根据最后一级名称获取改所有上级地区id
     *
     * @param lastName 最后一级名称
     * @return 全部地区id
     */
    @Override
    public String getItemByLastName(String lastName) {
        StringBuilder sql = new StringBuilder();
        Region region = systemSettingRepository.findRegionByName(lastName).orElse(null);
        if (region != null) {
            sql.append(region.getPath()).append(",").append(region.getId());
            return sql.toString().replace(",0,", "");
        }
        return null;
    }

    @Override
    public List<Region> getItem(String id) {
        List<Region> regions = systemSettingRepository.listRegionsByParentId(id);
        regions.sort(Comparator.comparing(Region::getOrderNum));
        return regions;
    }

    @Override
    public Map<String, Object> getRegion(String cityCode, String townName) {
        // 获取地址信息
        Region region = systemSettingRepository
                .findRegionByCityCodeAndName(cityCode, townName)
                .orElse(null);
        if (region != null) {
            // 获取它的层级关系
            String path = region.getPath();
            String[] result = path.split(",");
            // 因为有无用数据 所以先删除前两个
            // 保留原两次 ArrayUtils.remove 的边界语义：不足两段时抛错，而不是静默返回空路径。
            if (result.length < 2) {
                throw new IndexOutOfBoundsException("地区路径不足两段: " + path);
            }
            result = Arrays.copyOfRange(result, 2, result.length);
            // 地址id
            StringBuilder regionIds = new StringBuilder();
            // 地址名称
            StringBuilder regionNames = new StringBuilder();
            // 循环构建新的数据
            for (String regionId : result) {
                Region reg = systemSettingRepository.findRegionById(regionId).orElse(null);
                if (reg != null) {
                    regionIds.append(regionId).append(",");
                    regionNames.append(reg.getName()).append(",");
                }
            }
            regionIds.append(region.getId());
            regionNames.append(region.getName());
            // 构建返回数据
            Map<String, Object> obj = new HashMap<>(2);
            obj.put("id", regionIds.toString());
            obj.put("name", regionNames.toString());
            return obj;
        }
        return Collections.emptyMap();
    }

    @Override
    public List<RegionVO> getAllCity() {
        // 查询所有省市
        return regionTree(systemSettingRepository.listRegionsByLevels(List.of("city", "province")));
    }

    private List<RegionVO> regionTree(List<Region> regions) {
        List<RegionVO> regionVOS = new ArrayList<>();
        regions.stream()
                .filter(region -> ("province").equals(region.getLevel()))
                .forEach(item -> regionVOS.add(new RegionVO(item)));
        regions.stream().filter(region -> ("city").equals(region.getLevel())).forEach(item -> {
            for (RegionVO region : regionVOS) {
                if (region.getId().equals(item.getParentId())) {
                    region.getChildren().add(new RegionVO(item));
                }
            }
        });
        return regionVOS;
    }

    /**
     * 构造数据模型
     *
     * @param jsonString
     * @throws Exception
     */
    private List<Region> initData(String jsonString) {
        List<Region> regions = new ArrayList<>();
        JsonNode jsonObject = JsonUtil.parseTree(jsonString);
        // 获取国家
        JsonNode countryAll = jsonObject.path("districts");
        for (JsonNode contry : countryAll) {
            String countryId = insert(
                    regions,
                    "0",
                    text(contry, "citycode"),
                    text(contry, "adcode"),
                    text(contry, "name"),
                    text(contry, "center"),
                    text(contry, "level"),
                    1);
            JsonNode provinceAll = contry.path("districts");
            // 获取省
            for (JsonNode province : provinceAll) {
                String provinceId = insert(
                        regions,
                        countryId,
                        text(province, "citycode"),
                        text(province, "adcode"),
                        text(province, "name"),
                        text(province, "center"),
                        text(province, "level"),
                        2);
                // 如果省下面没有市，则跳过
                if (!province.path("districts").isArray()) {
                    continue;
                }
                JsonNode cityAll = province.path("districts");
                // 获取市
                for (JsonNode city : cityAll) {
                    String cityId = insert(
                            regions,
                            provinceId,
                            text(city, "citycode"),
                            text(city, "adcode"),
                            text(city, "name"),
                            text(city, "center"),
                            text(city, "level"),
                            3);
                    // 如果市下面没有区，则跳过
                    if (!city.path("districts").isArray()) {
                        continue;
                    }
                    JsonNode districtAll = city.path("districts");
                    // 获取区
                    for (JsonNode district : districtAll) {
                        String districtId = insert(
                                regions,
                                cityId,
                                text(district, "citycode"),
                                text(district, "adcode"),
                                text(district, "name"),
                                text(district, "center"),
                                text(district, "level"),
                                4);
                        // 如果区下面没有街道，则跳过
                        if (!district.path("districts").isArray()) {
                            continue;
                        }
                        JsonNode streetAll = district.path("districts");
                        for (JsonNode street : streetAll) {
                            insert(
                                    regions,
                                    districtId,
                                    text(street, "citycode"),
                                    text(street, "adcode"),
                                    text(street, "name"),
                                    text(street, "center"),
                                    text(street, "level"),
                                    5);
                        }
                    }
                }
            }
        }
        return regions;
    }

    /**
     * 取字段文本，语义对齐原 fastjson 的 {@code getString}：字段缺失或为 JSON null 时返回 null；
     * 高德对部分节点会给出空数组（如 {@code "citycode": []}），按原行为取数组文本 {@code "[]"}，
     * 下游 {@code insert} 正是用 {@code "[]"} 判定该字段不落库。
     */
    private static String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (value.isMissingNode() || value.isNull()) {
            return null;
        }
        return value.isContainer() ? value.toString() : value.asString();
    }

    /**
     * 公共的插入方法
     *
     * @param parentId 父id
     * @param cityCode 城市编码
     * @param adCode   区域编码  街道没有独有的adcode，均继承父类（区县）的adcode
     * @param name     城市名称 （行政区名称）
     * @param center   地理坐标
     * @param level    country:国家
     *                 province:省份（直辖市会在province和city显示）
     *                 city:市（直辖市会在province和city显示）
     *                 district:区县
     *                 street:街道
     * @param ids      地区id集合
     * @return
     */
    public String insert(
            List<Region> regions,
            String parentId,
            String cityCode,
            String adCode,
            String name,
            String center,
            String level,
            Integer order,
            String... ids) {
        //        \"citycode\": [],\n" +
        //               "        \"adcode\": \"100000\",\n" +
        //               "        \"name\": \"中华人民共和国\",\n" +
        //               "        \"center\": \"116.3683244,39.915085\",\n" +
        //               "        \"level\": \"country\",\n" +
        Region record = new Region();
        if (!("[]").equals(adCode)) {
            record.setAdCode(adCode);
        }
        if (!("[]").equals(cityCode)) {
            record.setCityCode(cityCode);
        }
        record.setCenter(center);
        record.setLevel(level);
        record.setName(name);
        record.setParentId(parentId);
        record.setOrderNum(order);
        record.setId(String.valueOf(SnowFlake.getId()));
        StringBuilder megName = new StringBuilder(",");
        for (int i = 0; i < ids.length; i++) {
            megName.append(ids[i]);
            if (i < ids.length - 1) {
                megName.append(",");
            }
        }
        record.setPath(megName.toString());
        regions.add(record);
        return record.getId();
    }
}
