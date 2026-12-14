package cn.breeze.modules.promotion.serviceimpl;

import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.entity.enums.GoodsStatusEnum;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dos.BargainActivityGoods;
import cn.breeze.modules.promotion.entity.dos.PromotionGoods;
import cn.breeze.modules.promotion.entity.dto.BargainActivityGoodsDTO;
import cn.breeze.modules.promotion.entity.dto.BargainActivityGoodsOperationDTO;
import cn.breeze.modules.promotion.entity.dto.search.BargainActivityGoodsParams;
import cn.breeze.modules.promotion.entity.enums.PromotionsScopeTypeEnum;
import cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum;
import cn.breeze.modules.promotion.entity.vos.bargain.BargainActivityGoodsListVO;
import cn.breeze.modules.promotion.entity.vos.bargain.BargainActivityGoodsVO;
import cn.breeze.modules.promotion.repository.BargainActivityGoodsRepository;
import cn.breeze.modules.promotion.service.BargainActivityGoodsService;
import cn.breeze.modules.promotion.service.PromotionGoodsService;
import cn.breeze.modules.promotion.support.PromotionGoodsAssembler;
import cn.breeze.modules.promotion.tools.PromotionTools;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 砍价业务层实现
 *
 * @author qiuqiu
 * @since 2021/7/1
 */
@Slf4j
@Service
public class BargainActivityGoodsServiceImpl extends AbstractPromotionsServiceImpl<BargainActivityGoods>
        implements BargainActivityGoodsService {
    /**
     * 依赖全部构造器注入；促销公共依赖交给抽象基类。
     */
    public BargainActivityGoodsServiceImpl(
            GoodsSkuService goodsSkuService,
            PromotionGoodsService promotionGoodsService,
            RocketmqCustomProperties rocketmqCustomProperties,
            ApplicationEventPublisher applicationEventPublisher,
            BargainActivityGoodsRepository bargainActivityGoodsRepository) {
        super(
                bargainActivityGoodsRepository,
                promotionGoodsService,
                rocketmqCustomProperties,
                applicationEventPublisher);
        this.bargainActivityGoodsRepository = bargainActivityGoodsRepository;
        this.goodsSkuService = goodsSkuService;
    }

    /**
     * 规格商品
     */
    private final GoodsSkuService goodsSkuService;

    private final BargainActivityGoodsRepository bargainActivityGoodsRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean add(BargainActivityGoodsOperationDTO bargainActivityGoodsOperationDTO) {
        List<BargainActivityGoods> bargainActivityGoodsList = new ArrayList<>();
        List<PromotionGoods> promotionGoodsList = new ArrayList<>();
        for (BargainActivityGoodsDTO bargainActivityGoodsDTO :
                bargainActivityGoodsOperationDTO.getPromotionGoodsList()) {
            // 根据skuId查询商品信息
            GoodsSku goodsSku = this.checkSkuExist(bargainActivityGoodsDTO.getSkuId());
            // 参数检测
            this.checkParam(bargainActivityGoodsDTO, goodsSku);
            // 检测同一时间段是否存在相同的商品
            PromotionTools.checkPromotionTime(
                    bargainActivityGoodsOperationDTO.getStartTime(), bargainActivityGoodsOperationDTO.getEndTime());
            bargainActivityGoodsDTO.setStartTime(bargainActivityGoodsOperationDTO.getStartTime());
            bargainActivityGoodsDTO.setEndTime(bargainActivityGoodsOperationDTO.getEndTime());
            // 检测同一时间段不能允许添加相同的商品
            if (this.checkSkuDuplicate(bargainActivityGoodsDTO) != null) {
                throw new ServiceException("商品id为" + goodsSku.getId() + "的商品已参加砍价商品活动！");
            }
            bargainActivityGoodsDTO.setGoodsSku(goodsSku);
            bargainActivityGoodsDTO.setGoodsId(goodsSku.getGoodsId());
            bargainActivityGoodsDTO.setSkuId(bargainActivityGoodsDTO.getSkuId());
            bargainActivityGoodsDTO.setThumbnail(goodsSku.getThumbnail());
            bargainActivityGoodsDTO.setGoodsName(goodsSku.getGoodsName());
            bargainActivityGoodsDTO.setOriginalPrice(goodsSku.getPrice());
            bargainActivityGoodsDTO.setScopeId(goodsSku.getId());
            bargainActivityGoodsList.add(
                    PromotionConvertMapper.INSTANCE.toBargainActivityGoods(bargainActivityGoodsDTO));
        }
        boolean result = this.saveBatch(bargainActivityGoodsList);
        if (result) {
            for (BargainActivityGoods bargainActivityGoods : bargainActivityGoodsList) {
                PromotionGoods promotionGoods = new PromotionGoods();
                PromotionConvertMapper.INSTANCE.copyBargainActivityGoods(bargainActivityGoods, promotionGoods);
                promotionGoods.setQuantity(bargainActivityGoods.getStock());
                promotionGoods.setPromotionId(bargainActivityGoods.getId());
                promotionGoods.setPromotionType(PromotionTypeEnum.BARGAIN.name());
                promotionGoods.setTitle(PromotionTypeEnum.BARGAIN.name() + "-" + bargainActivityGoods.getGoodsName());
                promotionGoods.setScopeType(PromotionsScopeTypeEnum.PORTION_GOODS.name());
                promotionGoods.setScopeId(bargainActivityGoods.getSkuId());
                promotionGoods.setPromotionType(PromotionTypeEnum.BARGAIN.name());
                promotionGoodsList.add(promotionGoods);
            }
            boolean saveBatch = this.promotionGoodsService.saveBatch(promotionGoodsList);
            if (saveBatch) {
                for (BargainActivityGoods bargainActivityGoods : bargainActivityGoodsList) {
                    this.updateGoodsIndex(bargainActivityGoods);
                }
            }
        }

        return result;
    }

    @Override
    public IPage<BargainActivityGoodsListVO> bargainGoodsVOPage(
            BargainActivityGoodsParams bargainActivityGoodsParams, PageVO pageVO) {
        return bargainActivityGoodsRepository.bargainActivityGoodsVOPage(
                PageUtil.initPage(pageVO), bargainActivityGoodsParams.queryWrapper());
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

    /**
     * 检查参与砍价商品参数
     *
     * @param bargainActivityGoodsDTO 砍价商品信息
     * @param goodsSku               商品sku信息
     */
    private void checkParam(BargainActivityGoodsDTO bargainActivityGoodsDTO, GoodsSku goodsSku) {
        // 校验商品是否存在
        if (goodsSku == null) {
            throw new ServiceException(ResultCode.PROMOTION_GOODS_NOT_EXIT);
        }
        // 校验商品状态
        if (goodsSku.getMarketEnable().equals(GoodsStatusEnum.DOWN.name())) {
            throw new ServiceException(ResultCode.GOODS_NOT_EXIST);
        }
        // 校验活动库存是否超出此sku的库存
        if (goodsSku.getQuantity() < bargainActivityGoodsDTO.getStock()) {
            throw new ServiceException(ResultCode.BARGAIN_GOODS_ACTIVE_STOCK_ERROR);
        }
        // 校验最低购买金额不能高于商品金额
        if (goodsSku.getPrice() < bargainActivityGoodsDTO.getPurchasePrice()) {
            throw new ServiceException(ResultCode.BARGAIN_GOODS_ACTIVE_PRICE_ERROR);
        }
        // 校验结算价格不能超过商品金额
        if (goodsSku.getPrice() < bargainActivityGoodsDTO.getSettlementPrice()) {
            throw new ServiceException(ResultCode.BARGAIN_GOODS_ACTIVE_SETTLEMENT_PRICE_ERROR);
        }
        // 校验最高砍价金额
        if (bargainActivityGoodsDTO.getHighestPrice() > goodsSku.getPrice()
                || bargainActivityGoodsDTO.getHighestPrice() <= 0) {
            throw new ServiceException(ResultCode.BARGAIN_GOODS_ACTIVE_HIGHEST_PRICE_ERROR);
        }
        // 校验最低砍价金额
        if (bargainActivityGoodsDTO.getLowestPrice() > goodsSku.getPrice()
                || bargainActivityGoodsDTO.getLowestPrice() <= 0) {
            throw new ServiceException(ResultCode.BARGAIN_GOODS_ACTIVE_LOWEST_PRICE_ERROR);
        }
        // 校验最低砍价金额不能高与最低砍价金额
        if (bargainActivityGoodsDTO.getLowestPrice() > bargainActivityGoodsDTO.getHighestPrice()) {
            throw new ServiceException(ResultCode.BARGAIN_GOODS_ACTIVE_LOWEST_PRICE_ERROR);
        }
    }

    /**
     * 检查砍价商品是否重复存在
     *
     * @param bargainActivityGoodsDTO 砍价商品
     * @return 积分商品信息
     */
    private BargainActivityGoods checkSkuDuplicate(BargainActivityGoodsDTO bargainActivityGoodsDTO) {
        QueryWrapper<BargainActivityGoods> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("sku_id", bargainActivityGoodsDTO.getSkuId());
        if (bargainActivityGoodsDTO != null && Strings.isNotEmpty(bargainActivityGoodsDTO.getId())) {
            queryWrapper.ne("id", bargainActivityGoodsDTO.getId());
        }
        queryWrapper.and(i -> i.or(PromotionTools.queryPromotionStatus(PromotionsStatusEnum.START))
                .or(PromotionTools.queryPromotionStatus(PromotionsStatusEnum.NEW)));

        //        if (bargainActivityGoodsDTO != null && bargainActivityGoodsDTO.getStartTime() != null) {
        //            queryWrapper.ge("start_time", bargainActivityGoodsDTO.getStartTime());
        //        }
        //
        //        if (bargainActivityGoodsDTO != null && bargainActivityGoodsDTO.getEndTime() != null) {
        //            queryWrapper.le("end_time", bargainActivityGoodsDTO.getEndTime());
        //        }

        return this.getOne(queryWrapper);
    }

    @Override
    public BargainActivityGoodsDTO getBargainGoodsDetail(String goodsId) {
        BargainActivityGoods bargainActivityGoods = this.getById(goodsId);
        if (bargainActivityGoods == null) {
            log.error("id为" + goodsId + "的砍价商品不存在！");
            throw new ServiceException();
        }
        BargainActivityGoodsDTO bargainActivityGoodsDTO = new BargainActivityGoodsDTO();
        PromotionConvertMapper.INSTANCE.copyBargainActivityGoodsDto(bargainActivityGoods, bargainActivityGoodsDTO);
        GoodsSku goodsSku = this.goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(bargainActivityGoods.getSkuId());
        if (goodsSku != null) {
            bargainActivityGoodsDTO.setGoodsSku(goodsSku);
        }
        return bargainActivityGoodsDTO;
    }

    @Override
    public BargainActivityGoods getBargainGoodsBySkuId(String skuId) {
        BargainActivityGoods bargainActivityGoods = this.getOne(new LambdaQueryWrapper<BargainActivityGoods>()
                .eq(BargainActivityGoods::getSkuId, skuId)
                .ge(BargainActivityGoods::getEndTime, new Date())
                .le(BargainActivityGoods::getStartTime, new Date()));
        if (bargainActivityGoods != null
                && PromotionsStatusEnum.START.name().equals(bargainActivityGoods.getPromotionStatus())) {
            return bargainActivityGoods;
        }
        return null;
    }

    @Override
    public BargainActivityGoodsVO getBargainGoodsVO(String id) {

        BargainActivityGoodsVO bargainActivityGoodsVO = new BargainActivityGoodsVO();
        // 获取砍价商品
        BargainActivityGoods bargainActivityGoods = this.getById(id);
        if (bargainActivityGoods == null) {
            throw new ServiceException(ResultCode.BARGAIN_ACTIVITY_NOT_FOUND_ERROR);
        }
        // 获取商品SKU
        GoodsSku goodsSku = this.goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(bargainActivityGoods.getSkuId());

        if (goodsSku == null) {
            throw new ServiceException(ResultCode.BARGAIN_ACTIVITY_NOT_FOUND_ERROR);
        }
        // 填写活动商品价格、剩余数量
        bargainActivityGoodsVO.setGoodsSku(PromotionConvertMapper.INSTANCE.toGoodsSkuBriefVO(goodsSku));
        bargainActivityGoodsVO.setStock(bargainActivityGoods.getStock());
        bargainActivityGoodsVO.setPurchasePrice(bargainActivityGoods.getPurchasePrice());
        // 返回商品数据
        return bargainActivityGoodsVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateBargainActivityGoods(BargainActivityGoodsDTO bargainActivityGoodsDTO) {
        // 校验砍价商品是否存在
        BargainActivityGoods dbBargainActivityGoods = this.getById(bargainActivityGoodsDTO.getId());
        // 校验当前活动是否已经开始,只有新建的未开始的活动可以编辑
        if (!dbBargainActivityGoods.getPromotionStatus().equals(PromotionsStatusEnum.NEW.name())) {
            throw new ServiceException(ResultCode.PROMOTION_UPDATE_ERROR);
        }
        // 获取当前sku信息
        GoodsSku goodsSku = this.checkSkuExist(bargainActivityGoodsDTO.getSkuId());
        // 校验商品状态
        if (goodsSku.getMarketEnable().equals(GoodsStatusEnum.DOWN.name())) {
            throw new ServiceException(ResultCode.GOODS_NOT_EXIST);
        }
        // 常规校验砍价商品参数
        this.checkParam(bargainActivityGoodsDTO, goodsSku);
        // 检测开始结束时间是否正确
        PromotionTools.checkPromotionTime(bargainActivityGoodsDTO.getStartTime(), bargainActivityGoodsDTO.getEndTime());
        // 检测同一时间段不能允许添加相同的商品
        if (this.checkSkuDuplicate(bargainActivityGoodsDTO) != null) {
            throw new ServiceException("商品id为" + goodsSku.getId() + "的商品已参加砍价商品活动！");
        }
        this.promotionGoodsService.deletePromotionGoods(Collections.singletonList(bargainActivityGoodsDTO.getId()));
        PromotionGoods promotionGoods = PromotionGoodsAssembler.create(bargainActivityGoodsDTO);
        this.promotionGoodsService.save(promotionGoods);
        this.updateGoodsIndex(PromotionConvertMapper.INSTANCE.toBargainActivityGoods(bargainActivityGoodsDTO));
        // 修改数据库
        return this.updateById(PromotionConvertMapper.INSTANCE.toBargainActivityGoods(bargainActivityGoodsDTO));
    }

    @Override
    public void deleteByGoodsIds(List<String> goodsIds) {
        this.remove(new LambdaQueryWrapper<BargainActivityGoods>().in(BargainActivityGoods::getGoodsId, goodsIds));
    }

    /**
     * 当前促销类型
     *
     * @return 当前促销类型
     */
    @Override
    public PromotionTypeEnum getPromotionType() {
        return PromotionTypeEnum.BARGAIN;
    }
}
