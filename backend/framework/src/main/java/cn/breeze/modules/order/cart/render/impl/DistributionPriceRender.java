package cn.breeze.modules.order.cart.render.impl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.utils.CurrencyUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.distribution.entity.dos.DistributionCustomerRelation;
import cn.breeze.modules.distribution.entity.dos.DistributionGoods;
import cn.breeze.modules.distribution.service.DistributionCustomerRelationService;
import cn.breeze.modules.distribution.service.DistributionGoodsService;
import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.cart.entity.enums.RenderStepEnums;
import cn.breeze.modules.order.cart.entity.vo.CartSkuVO;
import cn.breeze.modules.order.cart.render.CartRenderStep;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 分销佣金计算
 *
 * @author Chopper
 * @since 2020-07-02 14:47
 */
@Service
@RequiredArgsConstructor
public class DistributionPriceRender implements CartRenderStep {
    /**
     * 缓存
     */
    private final Cache<Object> cache;

    private final DistributionGoodsService distributionGoodsService;

    private final DistributionCustomerRelationService customerRelationService;

    /**
     * 返回分销佣金渲染步骤标识。
     */
    @Override
    public RenderStepEnums step() {
        return RenderStepEnums.DISTRIBUTION;
    }

    /**
     * 结算前解析分销员并挂载分销商品佣金信息。
     *
     * @param tradeDTO 交易上下文
     */
    @Override
    public void render(TradeDTO tradeDTO) {
        this.renderDistribution(tradeDTO);
    }

    /**
     * 渲染分销佣金
     *
     * @param tradeDTO
     */
    private void renderDistribution(TradeDTO tradeDTO) {

        String distributionId = null;
        // 优先取客户有效绑定关系中的分销员
        DistributionCustomerRelation relation = customerRelationService.getActiveRelation(tradeDTO.getMemberId());
        if (relation != null && relation.getDistributionId() != null) {
            distributionId = relation.getDistributionId();
        }
        // 无绑定关系时回退到分享/扫码写入的缓存分销员
        // 对齐原 xkcoding StringUtil.isEmpty（trim 后空也算空）
        if (Strings.isBlank(distributionId)) {
            distributionId = cache.get(CachePrefix.DISTRIBUTION.getPrefix() + "_" + tradeDTO.getMemberId());
        }
        if (Strings.isBlank(distributionId)) {
            return;
        }
        tradeDTO.setDistributionId(distributionId);

        List<String> skuIds = tradeDTO.getCheckedSkuList().stream()
                .map(cartSkuVO -> {
                    return cartSkuVO.getGoodsSku().getId();
                })
                .collect(Collectors.toList());
        // 批量查询勾选 SKU 对应的分销商品配置
        List<DistributionGoods> distributionGoods = distributionGoodsService.distributionGoods(skuIds);
        if (distributionGoods != null && !distributionGoods.isEmpty()) {
            // 将分销商品信息挂到对应购物车行，供后续结算与分佣使用
            distributionGoods.forEach(dg -> tradeDTO.getCheckedSkuList().forEach(cartSkuVO -> {
                if (cartSkuVO.getGoodsSku().getId().equals(dg.getSkuId())) {
                    cartSkuVO.setDistributionGoods(dg);
                }
            }));
        }

        for (CartSkuVO cartSkuVO : tradeDTO.getCheckedSkuList()) {
            if (cartSkuVO.getDistributionGoods() != null) {
                // 行佣金 = 单品固定佣金 × 购买数量
                cartSkuVO
                        .getPriceDetailDTO()
                        .setDistributionCommission(CurrencyUtil.mul(
                                cartSkuVO.getNum(),
                                cartSkuVO.getDistributionGoods().getCommission()));
            }
        }
    }
}
