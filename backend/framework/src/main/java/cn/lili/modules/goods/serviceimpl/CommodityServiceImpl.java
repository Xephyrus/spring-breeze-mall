package cn.lili.modules.goods.serviceimpl;

import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;
import cn.lili.common.security.AuthUser;
import cn.lili.common.security.context.UserContext;
import cn.lili.common.security.enums.UserEnums;
import cn.lili.common.utils.JsonUtil;
import cn.lili.common.utils.Numbers;
import cn.lili.common.vo.PageVO;
import cn.lili.modules.goods.entity.dos.Commodity;
import cn.lili.modules.goods.entity.dos.GoodsSku;
import cn.lili.modules.goods.entity.dto.CommodityDTO;
import cn.lili.modules.goods.entity.enums.GoodsAuthEnum;
import cn.lili.modules.goods.entity.vos.CommodityVO;
import cn.lili.modules.goods.mapper.CommodityMapper;
import cn.lili.modules.goods.repository.CommodityRepository;
import cn.lili.modules.goods.service.CommodityService;
import cn.lili.modules.goods.service.GoodsSkuService;
import cn.lili.modules.goods.util.WechatLivePlayerUtil;
import cn.lili.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

/**
 * 直播商品业务层实现
 *
 * @author Bulbasaur
 * @since 2021/5/17 11:16 上午
 */
@Service
@RequiredArgsConstructor
public class CommodityServiceImpl extends ServiceImpl<CommodityMapper, Commodity> implements CommodityService {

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
            this.save(commodity);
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
        List<String> goodsIdList = this.baseMapper.getAuditCommodity();
        if (!goodsIdList.isEmpty()) {
            // 同步状态
            JsonNode json = toJsonNode(wechatLivePlayerUtil.getGoodsWareHouse(goodsIdList));
            // 修改状态
            JsonNode goodsArray = json.path("goods");
            List<CommodityDTO> commodityDTOList = JsonUtil.parseArray(JsonUtil.toJson(goodsArray), CommodityDTO.class);
            for (CommodityDTO commodityDTO : commodityDTOList) {
                // 修改审核状态
                // goods_id 是微信侧返回的 Integer；li_commodity.live_goods_id 是 varchar，
                // 历史实现依赖 MySQL 隐式转换，这里显式 String.valueOf 保留同样语义。
                commodityRepository.updateAuditStatus(
                        stringOrNull(commodityDTO.getGoods_id()), stringOrNull(commodityDTO.getAudit_status()));
            }
        }
    }

    @Override
    public IPage<CommodityVO> commodityList(PageVO pageVO, String name, String auditStatus) {
        return this.baseMapper.commodityVOList(
                PageUtil.initPage(pageVO),
                new QueryWrapper<CommodityVO>()
                        .like(name != null, "c.name", name)
                        .eq(auditStatus != null, "c.audit_status", auditStatus)
                        .eq(
                                Objects.requireNonNull(UserContext.getCurrentUser())
                                        .getRole()
                                        .equals(UserEnums.STORE),
                                "c.store_id",
                                UserContext.getCurrentUser().getStoreId())
                        .orderByDesc("create_time"));
    }

    @Override
    public List<Commodity> getCommodityByRoomId(Integer roomId) {
        return this.baseMapper.getCommodityByRoomId(roomId);
    }

    @Override
    public List<String> getSimpleCommodityByRoomId(Integer roomId) {
        return this.baseMapper.getSimpleCommodityByRoomId(roomId);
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
