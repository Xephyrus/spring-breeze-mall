package cn.breeze.modules.goods.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Numbers;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.goods.entity.dos.Commodity;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.entity.dto.CommodityDTO;
import cn.breeze.modules.goods.entity.enums.GoodsAuthEnum;
import cn.breeze.modules.goods.entity.vos.CommodityVO;
import cn.breeze.modules.goods.repository.CommodityRepository;
import cn.breeze.modules.goods.service.CommodityService;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.goods.util.WechatLivePlayerUtil;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

/**
 * 直播商品业务层实现
 *
 * @author Bulbasaur
 * @since 2021/5/17 11:16 上午
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommodityServiceImpl implements CommodityService {

    private final WechatLivePlayerUtil wechatLivePlayerUtil;

    private final CommodityRepository commodityRepository;
    private final GoodsSkuService goodsSkuService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addCommodity(List<Commodity> commodityList) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        for (Commodity commodity : commodityList) {
            // 检测直播商品
            checkCommodity(commodity);
            commodity.setStoreId(storeId);
            // 添加直播商品
            JsonNode json = toJsonNode(wechatLivePlayerUtil.addGoods(commodity));
            if (!"0".equals(json.path("errcode").asString())) {
                log.error(json.path("errmsg").asString());
                throw new ServiceException(ResultCode.COMMODITY_ERROR);
            }
            commodity.setLiveGoodsId(Numbers.toInt(json.path("goodsId").asString()));
            commodity.setAuditId(json.path("auditId").asString());
            // 默认为待审核状态
            commodity.setAuditStatus("0");
            commodityRepository.insert(commodity);
        }
        return true;
    }

    private void checkCommodity(Commodity commodity) {
        // 商品是否审核通过
        GoodsSku goodsSku = goodsSkuService.getById(commodity.getSkuId());
        if (!goodsSku.getAuthFlag().equals(GoodsAuthEnum.PASS.name())) {
            throw new ServiceException(goodsSku.getGoodsName() + " 未审核通过，不能添加直播商品");
        }
        // 是否已添加规格商品
        if (commodityRepository.existsBySkuId(commodity.getSkuId())) {
            throw new ServiceException(goodsSku.getGoodsName() + " 已添加规格商品，无法重复增加");
        }
    }

    @Override
    public boolean deleteCommodity(String goodsId) {
        AuthUser currentUser = UserContext.getCurrentUser();
        if (currentUser == null
                || (currentUser.getRole().equals(UserEnums.STORE) && currentUser.getStoreId() == null)) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        JsonNode json = toJsonNode(wechatLivePlayerUtil.deleteGoods(goodsId));
        if ("0".equals(json.path("errcode").asString())) {
            return commodityRepository.deleteByLiveGoodsIdAndStore(goodsId, currentUser.getStoreId()) > 0;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void getGoodsWareHouse() {
        // 查询审核中的商品
        List<String> goodsIdList = commodityRepository.listAuditCommodityIds();
        if (!goodsIdList.isEmpty()) {
            // 同步状态
            JsonNode json = toJsonNode(wechatLivePlayerUtil.getGoodsWareHouse(goodsIdList));
            // 修改状态
            JsonNode goodsArray = json.path("goods");
            List<CommodityDTO> commodityDTOList = JsonUtil.parseArray(JsonUtil.toJson(goodsArray), CommodityDTO.class);
            for (CommodityDTO commodityDTO : commodityDTOList) {
                // 修改审核状态
                // goods_id 是微信侧返回的 Integer；breeze_commodity.live_goods_id 是 varchar，
                // 历史实现依赖 MySQL 隐式转换，这里显式 String.valueOf 保留同样语义。
                commodityRepository.updateAuditStatus(
                        stringOrNull(commodityDTO.getGoods_id()), stringOrNull(commodityDTO.getAudit_status()));
            }
        }
    }

    @Override
    public IPage<CommodityVO> commodityList(PageVO pageVO, String name, String auditStatus) {
        // 店铺范围在业务层判定：商家只看本店，平台端不限
        AuthUser user = UserContext.getCurrentUser();
        String storeId = user != null && UserEnums.STORE.equals(user.getRole()) ? user.getStoreId() : null;
        return commodityRepository.pageCommodityVOByFilter(PageUtil.initPage(pageVO), name, auditStatus, storeId);
    }

    @Override
    public List<Commodity> getCommodityByRoomId(Integer roomId) {
        return commodityRepository.listByRoomId(roomId);
    }

    @Override
    public List<String> getSimpleCommodityByRoomId(Integer roomId) {
        return commodityRepository.listIdsByRoomId(roomId);
    }

    /**
     * 微信接口返回对象由 {@link WechatLivePlayerUtil} 提供：这里统一转成 JSON 树，
     * 不绑定它当前具体返回类型（JsonNode / JSONObject 均可），避免两个文件迁移节奏不同步。
     */
    private static JsonNode toJsonNode(Object response) {
        if (response instanceof String text) {
            return JsonUtil.parseTree(text);
        }
        return JsonUtil.parseTree(JsonUtil.toJson(response));
    }

    /**
     * 微信侧返回的是 Integer，库里是 varchar；保持原来的隐式转换语义，同时不把 null 变成 "null"。
     *
     * @param value 整数值
     * @return 字符串值，入参为空时返回 null
     */
    private static String stringOrNull(Integer value) {
        return value == null ? null : String.valueOf(value);
    }
}
