package cn.breeze.modules.promotion.serviceimpl;

import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.common.utils.Strings;
import cn.breeze.message.BreezeMessageTemplate;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dos.PointsGoods;
import cn.breeze.modules.promotion.entity.dos.PromotionGoods;
import cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum;
import cn.breeze.modules.promotion.entity.vos.PointsGoodsVO;
import cn.breeze.modules.promotion.repository.PointsGoodsRepository;
import cn.breeze.modules.promotion.service.PointsGoodsService;
import cn.breeze.modules.promotion.service.PromotionGoodsService;
import cn.breeze.modules.promotion.support.PromotionGoodsAssembler;
import cn.breeze.modules.promotion.tools.PromotionTools;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 积分商品业务层实现
 *
 * @author paulG
 * @since 2020/8/21
 **/
@Service
@Slf4j
public class PointsGoodsServiceImpl extends AbstractPromotionsServiceImpl<PointsGoods> implements PointsGoodsService {
    /**
     * 依赖全部构造器注入；促销公共依赖交给抽象基类。
     */
    public PointsGoodsServiceImpl(
            GoodsSkuService goodsSkuService,
            BreezeMessageTemplate breezeMessageTemplate,
            PromotionGoodsService promotionGoodsService,
            RocketmqCustomProperties rocketmqCustomProperties,
            ApplicationEventPublisher applicationEventPublisher,
            PointsGoodsRepository pointsGoodsRepository) {
        super(pointsGoodsRepository, promotionGoodsService, rocketmqCustomProperties, applicationEventPublisher);
        this.goodsSkuService = goodsSkuService;
        this.breezeMessageTemplate = breezeMessageTemplate;
    }

    /**
     * 促销商品
     */
    /**
     * 规格商品
     */
    private final GoodsSkuService goodsSkuService;

    /**
     * rocketMq配置
     */

    /**
     * rocketMq
     */
    private final BreezeMessageTemplate breezeMessageTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean savePointsGoodsBatch(List<PointsGoods> promotionsList) {
        List<PromotionGoods> promotionGoodsList = new ArrayList<>();
        for (PointsGoods pointsGoods : promotionsList) {
            this.initPromotion(pointsGoods);
            this.checkPromotions(pointsGoods);
            if (this.checkSkuDuplicate(pointsGoods.getSkuId(), null) == null) {
                pointsGoods.setPromotionName("积分商品活动");
            } else {
                throw new ServiceException(
                        ResultCode.PROMOTION_LOG_EXIST, "商品id为" + pointsGoods.getSkuId() + "的商品已参加积分商品活动！");
            }
            GoodsSku goodsSku = this.checkSkuExist(pointsGoods.getSkuId());
            pointsGoods.setStoreId(goodsSku.getStoreId());
            pointsGoods.setStoreName(goodsSku.getStoreName());
        }
        boolean saveBatch = this.saveBatch(promotionsList);
        if (saveBatch) {
            for (PointsGoods pointsGoods : promotionsList) {
                GoodsSku goodsSku = this.checkSkuExist(pointsGoods.getSkuId());
                PromotionGoods promotionGoods = PromotionGoodsAssembler.create(pointsGoods, goodsSku);
                promotionGoods.setPromotionType(PromotionTypeEnum.POINTS_GOODS.name());
                promotionGoods.setScopeId(pointsGoods.getSkuId());
                promotionGoodsList.add(promotionGoods);
            }
            boolean saveOrUpdateBatch = this.promotionGoodsService.saveOrUpdateBatch(promotionGoodsList);
            if (saveOrUpdateBatch) {
                for (PointsGoods pointsGoods : promotionsList) {
                    this.updateGoodsIndex(pointsGoods);
                }
            }
        }
        return saveBatch;
    }

    /**
     * 积分商品更新
     *
     * @param promotions 促销信息
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePromotions(PointsGoods promotions) {
        boolean result = false;
        this.checkStatus(promotions);
        this.checkPromotions(promotions);
        if (this.checkSkuDuplicate(promotions.getSkuId(), promotions.getId()) == null) {
            result = this.updateById(promotions);
            if (this.updatePromotionsGoods(promotions)) {
                this.updateGoodsIndex(promotions);
            }
        }
        return result;
    }

    /**
     * 移除促销活动
     *
     * @param ids 促销活动id集合
     * @return 是否移除成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removePromotions(List<String> ids) {
        // 逐个校验存在性，把存在的收进新集合。
        // 不能边遍历边改入参：控制器传的是 Arrays.asList(...)（定长列表），
        // remove 会抛 UnsupportedOperationException —— 只要有一个 id 已被别处删掉，接口就 500。
        List<String> existIds = new ArrayList<>();
        for (String id : ids) {
            if (this.getById(id) == null) {
                log.error(ResultCode.POINT_GOODS_NOT_EXIST.message());
                continue;
            }
            existIds.add(id);
        }
        // 空集合不能直接下发给 delete/removeByIds，否则会生成 IN ()
        if (existIds.isEmpty()) {
            return false;
        }
        this.promotionGoodsService.deletePromotionGoods(existIds);
        return this.removeByIds(existIds);
    }

    /**
     * 根据ID获取积分详情
     *
     * @param id 积分商品id
     * @return 积分详情
     */
    @Override
    public PointsGoodsVO getPointsGoodsDetail(String id) {
        PointsGoods pointsGoods = this.checkExist(id);
        PointsGoodsVO pointsGoodsVO = new PointsGoodsVO();
        PromotionConvertMapper.INSTANCE.copyPointsGoods(pointsGoods, pointsGoodsVO);
        pointsGoodsVO.setGoodsSku(
                PromotionConvertMapper.INSTANCE.toGoodsSkuBriefVO(this.checkSkuExist(pointsGoods.getSkuId())));
        return pointsGoodsVO;
    }

    /**
     * 根据ID获取积分详情
     *
     * @param skuId 商品SkuId
     * @return 积分详情
     */
    @Override
    public PointsGoodsVO getPointsGoodsDetailBySkuId(String skuId) {
        QueryWrapper<PointsGoods> queryWrapper = new QueryWrapper<PointsGoods>().eq("sku_id", skuId);
        queryWrapper.and(PromotionTools.queryPromotionStatus(PromotionsStatusEnum.START));
        PointsGoods pointsGoods = this.getOne(queryWrapper, false);
        if (pointsGoods == null) {
            log.error("skuId为" + skuId + "的积分商品不存在！");
            throw new ServiceException();
        }
        PointsGoodsVO pointsGoodsVO = new PointsGoodsVO();
        PromotionConvertMapper.INSTANCE.copyPointsGoods(pointsGoods, pointsGoodsVO);
        pointsGoodsVO.setGoodsSku(
                PromotionConvertMapper.INSTANCE.toGoodsSkuBriefVO(this.checkSkuExist(pointsGoods.getSkuId())));
        return pointsGoodsVO;
    }

    /**
     * 检查促销参数
     *
     * @param promotions 促销实体
     */
    @Override
    public void checkPromotions(PointsGoods promotions) {
        super.checkPromotions(promotions);
        GoodsSku goodsSku = this.checkSkuExist(promotions.getSkuId());
        if (promotions.getActiveStock() > goodsSku.getQuantity()) {
            throw new ServiceException(ResultCode.POINT_GOODS_ACTIVE_STOCK_ERROR);
        }
    }

    /**
     * 检查促销状态
     *
     * @param promotions 促销实体
     */
    @Override
    public void checkStatus(PointsGoods promotions) {
        super.checkStatus(promotions);
    }

    /**
     * 更新促销商品信息
     *
     * @param promotions 促销实体
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePromotionsGoods(PointsGoods promotions) {
        this.promotionGoodsService.deletePromotionGoods(Collections.singletonList(promotions.getId()));
        return this.promotionGoodsService.save(
                PromotionGoodsAssembler.create(promotions, this.checkSkuExist(promotions.getSkuId())));
    }

    /**
     * 更新促销信息到商品索引
     *
     * @param promotions 促销实体
     */
    @Override
    public void updateGoodsIndex(PointsGoods promotions) {
        super.updateGoodsIndex(promotions);
    }

    @Override
    public PromotionTypeEnum getPromotionType() {
        return PromotionTypeEnum.POINTS_GOODS;
    }

    /**
     * 检查积分商品存在
     *
     * @param id 积分商品id
     * @return 积分商品信息
     */
    private PointsGoods checkExist(String id) {
        PointsGoods pointsGoods = this.getById(id);
        if (pointsGoods == null) {
            log.error("id为{}的积分商品不存在！", id);
            throw new ServiceException();
        }
        return pointsGoods;
    }

    @Override
    public boolean allowExistSame() {
        return true;
    }

    /**
     * 检查积分商品是否重复存在
     *
     * @param skuId 商品SkuId
     * @param id    积分商品I（可选）
     * @return 积分商品信息
     */
    private PointsGoods checkSkuDuplicate(String skuId, String id) {
        QueryWrapper<PointsGoods> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("sku_id", skuId);
        if (Strings.isNotEmpty(id)) {
            queryWrapper.ne("id", id);
        }
        queryWrapper.and(i -> i.or(PromotionTools.queryPromotionStatus(PromotionsStatusEnum.START))
                .or(PromotionTools.queryPromotionStatus(PromotionsStatusEnum.NEW)));
        return this.getOne(queryWrapper, false);
    }

    /**
     * 检查商品Sku是否存
     *
     * @param skuId skuId
     * @return 商品sku
     */
    private GoodsSku checkSkuExist(String skuId) {
        GoodsSku goodsSku = this.goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(skuId);
        if (goodsSku == null) {
            log.error("商品ID为" + skuId + "的商品不存在！");
            throw new ServiceException();
        }
        return goodsSku;
    }
}
