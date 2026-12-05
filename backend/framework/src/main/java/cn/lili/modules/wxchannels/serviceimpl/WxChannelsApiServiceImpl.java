package cn.lili.modules.wxchannels.serviceimpl;

import cn.hutool.core.map.MapUtil;
import cn.hutool.http.HttpUtil;
import cn.lili.common.utils.JsonUtil;
import cn.lili.modules.system.entity.dos.Setting;
import cn.lili.modules.system.entity.enums.SettingEnum;
import cn.lili.modules.system.service.SettingService;
import cn.lili.modules.wxchannels.entity.dto.WxChannelsCategoryDTO;
import cn.lili.modules.wxchannels.entity.dto.WxChannelsSetting;
import cn.lili.modules.wxchannels.service.WxChannelsApiService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

@Service
@RequiredArgsConstructor
public class WxChannelsApiServiceImpl implements WxChannelsApiService {

    private final SettingService settingService;

    private final Map<String, String> tokenCache = new ConcurrentHashMap<>();

    @Override
    public void updateInventory(String skuId, Integer stock) {
        WxChannelsSetting setting = getSetting();
        String token = getToken(setting);
        String url = setting.getApiBase() + "/goods/inventory/update?access_token=" + token;
        Map<String, Object> body = MapUtil.builder(new HashMap<String, Object>())
                .put("skuId", skuId)
                .put("stock", stock)
                .build();
        HttpUtil.post(url, JsonUtil.toJson(body));
    }

    @Override
    public void changeStatus(String goodsId, String status) {
        WxChannelsSetting setting = getSetting();
        String token = getToken(setting);
        String url = setting.getApiBase() + "/goods/status/update?access_token=" + token;
        Map<String, Object> body = MapUtil.builder(new HashMap<String, Object>())
                .put("goodsId", goodsId)
                .put("status", status)
                .build();
        HttpUtil.post(url, JsonUtil.toJson(body));
    }

    @Override
    public List<WxChannelsCategoryDTO> getThirdCategories() {
        WxChannelsSetting setting = getSetting();
        String token = getToken(setting);
        String url = setting.getApiBase() + "/cat/get_children_cateogry?access_token=" + token;
        String resp = HttpUtil.get(url);
        JsonNode obj = JsonUtil.parseTree(resp);
        Integer errcode = JsonUtil.getInt(obj, "errcode");
        // 未返回 errcode 视为成功，与原 getInt("errcode", 0) 的默认值一致
        if (errcode != null && errcode != 0) {
            return new ArrayList<>();
        }
        JsonNode arr = obj == null ? null : obj.path("third_cat_list");
        List<WxChannelsCategoryDTO> list = new ArrayList<>();
        if (arr == null || !arr.isArray()) {
            return list;
        }
        for (JsonNode it : arr) {
            WxChannelsCategoryDTO dto = new WxChannelsCategoryDTO();
            dto.setThirdCatId(longValue(it, "third_cat_id"));
            dto.setThirdCatName(JsonUtil.getText(it, "third_cat_name"));
            dto.setQualification(JsonUtil.getText(it, "qualification"));
            dto.setQualificationType(JsonUtil.getInt(it, "qualification_type"));
            dto.setProductQualification(JsonUtil.getText(it, "product_qualification"));
            dto.setProductQualificationType(JsonUtil.getInt(it, "product_qualification_type"));
            dto.setSecondCatId(longValue(it, "second_cat_id"));
            dto.setSecondCatName(JsonUtil.getText(it, "second_cat_name"));
            dto.setFirstCatId(longValue(it, "first_cat_id"));
            dto.setFirstCatName(JsonUtil.getText(it, "first_cat_name"));
            list.add(dto);
        }
        return list;
    }

    /**
     * 取数值字段；缺失或非数字返回 null，与原先 Hutool 的 {@code getLong} 一致。
     */
    private static Long longValue(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value != null && value.isNumber() ? value.asLong() : null;
    }

    private WxChannelsSetting getSetting() {
        Setting s = settingService.get(SettingEnum.WX_CHANNELS.name());
        if (s == null || s.getSettingValue() == null) {
            return new WxChannelsSetting();
        }
        return JsonUtil.parseObject(s.getSettingValue(), WxChannelsSetting.class);
    }

    private String getToken(WxChannelsSetting setting) {
        String key = setting.getAppId();
        if (tokenCache.containsKey(key)) {
            return tokenCache.get(key);
        }
        String url = setting.getTokenUrl() + "?grant_type=client_credential&appid=" + setting.getAppId() + "&secret="
                + setting.getAppSecret();
        String resp = HttpUtil.get(url);
        String token = JsonUtil.getText(JsonUtil.parseTree(resp), "access_token");
        tokenCache.put(key, token);
        return token;
    }
}
