package cn.lili.event.impl;

import cn.lili.event.StoreSettingChangeEvent;
import cn.lili.modules.distribution.service.DistributionGoodsService;
import cn.lili.modules.distribution.service.DistributionOrderService;
import cn.lili.modules.member.service.MemberEvaluationService;
import cn.lili.modules.message.service.StoreMessageService;
import cn.lili.modules.order.aftersale.service.AfterSaleService;
import cn.lili.modules.order.order.service.OrderComplaintService;
import cn.lili.modules.order.order.service.OrderService;
import cn.lili.modules.order.order.service.ReceiptService;
import cn.lili.modules.order.order.service.StoreFlowService;
import cn.lili.modules.promotion.service.*;
import cn.lili.modules.store.entity.dos.Store;
import cn.lili.modules.store.service.BillService;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author ftyy
 * @description: 店铺名称修改同步对应场景
 * @date 2023/4/24
 */
@Service
@RequiredArgsConstructor
public class StoreChangeEvent implements StoreSettingChangeEvent {
    /**
     * 优惠券活动表
     */
    private final CouponActivityService couponActivityService;

    /**
     * 砍价活动商品
     */
    private final BargainActivityGoodsService bargainActivityGoodsService;

    /**
     * 积分商品
     */
    private final PointsGoodsService pointsGoodsService;

    /**
     * 促销商品
     */
    private final PromotionGoodsService promotionGoodsService;

    /**
     * 秒杀活动活动
     */
    private final SeckillService seckillService;

    /**
     * 优惠券
     */
    private final CouponService couponService;

    /**
     * 满优惠活动
     */
    private final FullDiscountService fullDiscountService;

    /**
     * 拼团
     */
    private final GroupBuyService groupBuyService;

    /**
     * 秒杀活动
     */
    private final SeckillApplyService seckillApplyService;
    /**
     * 订单
     */
    private final OrderService orderService;

    /**
     * 店铺流水
     */
    private final StoreFlowService storeFlowService;

    /**
     * 售后
     */
    private final AfterSaleService afterSaleService;

    /**
     * 订单投诉
     */
    private final OrderComplaintService orderComplaintService;
    /**
     * 发票
     */
    private final ReceiptService receiptService;

    /**
     * 客户优惠券
     */
    private final MemberCouponService memberCouponService;

    /**
     * 店铺消息
     */
    private final StoreMessageService storeMessageService;

    /**
     * 客户评价
     */
    private final MemberEvaluationService memberEvaluationService;

    /**
     * 结算单
     */
    private final BillService billService;
    /**
     * 分销商品
     */
    private final DistributionGoodsService distributionGoodsService;
    /**
     * 分销订单
     */
    private final DistributionOrderService distributionOrderService;

    /**
     * 店铺名称修改 同步更新相关店铺名称
     *
     * @param store 店铺信息
     */
    @Override
    public void storeSettingChange(Store store) {

        // 修改客户优惠券中店铺名称
        memberCouponService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改优惠券活动中店铺名称
        couponActivityService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改砍价活动商品中店铺名称
        bargainActivityGoodsService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改积分商品中店铺名称
        pointsGoodsService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改促销商品中店铺名称
        promotionGoodsService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改秒杀活动活动中店铺名称
        seckillService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改优惠券中店铺名称
        couponService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改满优惠活动中店铺名称
        fullDiscountService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改拼团中店铺名称
        groupBuyService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改秒杀活动中店铺名称
        seckillApplyService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改发票中店铺名称
        receiptService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改订单中的店铺名称
        orderService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改店铺流水中店铺名称
        storeFlowService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改售后中店铺名称
        afterSaleService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改订单投诉中店铺名称
        orderComplaintService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改店铺消息中的店铺名称（消息服务已收口到 Repository，改用意图方法）
        storeMessageService.renameStore(store.getId(), store.getStoreName());
        // 修改客户评价中店铺名称
        memberEvaluationService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改结算单中店铺名称（结算单已收口到 Repository，改用意图方法）
        billService.renameStore(store.getId(), store.getStoreName());
        // 修改分销订单中店铺名称
        distributionOrderService.update(storeNameWrapper(store.getId(), store.getStoreName()));
        // 修改分销商品中店铺名称
        distributionGoodsService.update(storeNameWrapper(store.getId(), store.getStoreName()));
    }

    /**
     * 构造「按店铺 id 批量更新店铺名称」的通用条件。
     * 20 个实体表共用同一份 where / set，返回泛型后由调用方按自身实体推断 T。
     *
     * @param storeId   店铺 id
     * @param storeName 新的店铺名称
     * @return 通用更新条件
     */
    private <T> UpdateWrapper<T> storeNameWrapper(String storeId, String storeName) {
        UpdateWrapper<T> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("store_id", storeId);
        updateWrapper.set("store_name", storeName);
        return updateWrapper;
    }
}
