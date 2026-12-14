package cn.breeze.modules.promotion.serviceimpl;

import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.modules.promotion.service.PromotionConflictService;
import cn.breeze.modules.promotion.service.PromotionGoodsService;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 促销活动互斥校验实现
 */
@Service
@RequiredArgsConstructor
public class PromotionConflictServiceImpl implements PromotionConflictService {

    private final PromotionGoodsService promotionGoodsService;

    @Override
    public void checkSkuExclusiveConflict(
            PromotionTypeEnum currentType,
            String skuId,
            Date startTime,
            Date endTime,
            String excludePromotionId,
            String goodsName) {
        for (PromotionTypeEnum type : PromotionTypeEnum.exclusiveSkuPromotion) {
            if (type == currentType) {
                continue;
            }
            int count = promotionGoodsService.findInnerOverlapPromotionGoods(
                    type.name(), skuId, startTime, endTime, excludePromotionId);
            if (count > 0) {
                throw new ServiceException(
                        ResultCode.PROMOTION_SKU_CONFLICT,
                        "商品[" + goodsName + "]已在重叠时间段参与" + type.description() + "活动，无法重复报名");
            }
        }
    }
}
