package cn.breeze.modules.promotion.convert;

import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.entity.vo.GoodsSkuBriefVO;
import cn.breeze.modules.order.cart.entity.vo.FullDiscountVO;
import cn.breeze.modules.promotion.entity.dos.BargainActivity;
import cn.breeze.modules.promotion.entity.dos.BargainActivityGoods;
import cn.breeze.modules.promotion.entity.dos.BargainActivityLog;
import cn.breeze.modules.promotion.entity.dos.Coupon;
import cn.breeze.modules.promotion.entity.dos.CouponActivity;
import cn.breeze.modules.promotion.entity.dos.CouponActivityItem;
import cn.breeze.modules.promotion.entity.dos.FullDiscount;
import cn.breeze.modules.promotion.entity.dos.GiftCardCashActivity;
import cn.breeze.modules.promotion.entity.dos.GiftCardCashCredential;
import cn.breeze.modules.promotion.entity.dos.GroupBuy;
import cn.breeze.modules.promotion.entity.dos.MemberCoupon;
import cn.breeze.modules.promotion.entity.dos.PointsGoods;
import cn.breeze.modules.promotion.entity.dos.PointsGoodsCategory;
import cn.breeze.modules.promotion.entity.dos.PromotionGoods;
import cn.breeze.modules.promotion.entity.dos.Seckill;
import cn.breeze.modules.promotion.entity.dos.SeckillApply;
import cn.breeze.modules.promotion.entity.dto.BargainActivityDTO;
import cn.breeze.modules.promotion.entity.dto.BargainActivityGoodsDTO;
import cn.breeze.modules.promotion.entity.dto.CouponActivityDTO;
import cn.breeze.modules.promotion.entity.vos.BargainActivityLogVO;
import cn.breeze.modules.promotion.entity.vos.CouponActivityItemVO;
import cn.breeze.modules.promotion.entity.vos.CouponActivityVO;
import cn.breeze.modules.promotion.entity.vos.CouponVO;
import cn.breeze.modules.promotion.entity.vos.GiftCardCashActivityVO;
import cn.breeze.modules.promotion.entity.vos.GiftCardCashCredentialVO;
import cn.breeze.modules.promotion.entity.vos.GiftCardCashMemberCardVO;
import cn.breeze.modules.promotion.entity.vos.GroupBuyVO;
import cn.breeze.modules.promotion.entity.vos.MemberCouponVO;
import cn.breeze.modules.promotion.entity.vos.PointsGoodsCategoryVO;
import cn.breeze.modules.promotion.entity.vos.PointsGoodsVO;
import cn.breeze.modules.promotion.entity.vos.SeckillApplyVO;
import cn.breeze.modules.promotion.entity.vos.SeckillGoodsVO;
import cn.breeze.modules.promotion.entity.vos.SeckillVO;
import cn.breeze.modules.promotion.entity.vos.bargain.BargainActivityVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 促销视图转换：实体 → VO。
 *
 * <p>与 {@code OrderConvertMapper} 同样的思路：VO 继承实体，构造器只做父类字段复制，
 * 视图自己补充的关联数据（如优惠券关联商品列表）不参与映射。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PromotionConvertMapper {

    /** 静态实例 */
    PromotionConvertMapper INSTANCE = Mappers.getMapper(PromotionConvertMapper.class);

    /**
     * 优惠券 → 优惠券视图。
     *
     * @param coupon 优惠券
     * @param target 目标视图
     */
    void copyCoupon(Coupon coupon, @MappingTarget CouponVO target);

    /**
     * 优惠券视图 → 实体（入参场景，含促销商品 payload）。
     *
     * @param vo 优惠券视图
     * @return 优惠券实体
     */
    Coupon toCoupon(CouponVO vo);

    /**
     * 优惠券活动 → 活动视图。
     *
     * @param activity 活动
     * @param target   目标视图
     */
    void copyCouponActivity(CouponActivity activity, @MappingTarget CouponActivityVO target);

    /**
     * 优惠券活动 DTO → 实体（入参场景，含会员与活动项 payload）。
     *
     * @param dto 活动 DTO
     * @return 活动实体
     */
    CouponActivity toCouponActivity(CouponActivityDTO dto);

    /**
     * 拼团 → 拼团视图。
     *
     * @param groupBuy 拼团
     * @param target   目标视图
     */
    GroupBuyVO toGroupBuyVO(GroupBuy groupBuy);

    /**
     * 拼团视图 → 实体（请求入参场景）。
     *
     * @param vo 拼团视图
     * @return 拼团实体
     */
    GroupBuy toGroupBuy(GroupBuyVO vo);

    /**
     * 会员优惠券 → 会员优惠券视图。
     *
     * @param memberCoupon 会员优惠券
     * @param target       目标视图
     */
    void copyMemberCoupon(MemberCoupon memberCoupon, @MappingTarget MemberCouponVO target);
    /**
     * 商品 SKU → 促销商品（忽略 id、price，由调用方显式赋值）。
     *
     * @param sku    商品 SKU
     * @param target 目标促销商品
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "price", ignore = true)
    void applySku(GoodsSku sku, @MappingTarget PromotionGoods target);

    /**
     * 商品 SKU → 促销商品 DTO。
     *
     * @param sku    SKU
     * @param target 目标 DTO
     */
    void applySkuToDto(GoodsSku sku, @MappingTarget cn.breeze.modules.promotion.entity.dto.PromotionGoodsDTO target);

    /**
     * 促销商品实体 → DTO。
     *
     * @param goods 促销商品
     * @return DTO
     */
    cn.breeze.modules.promotion.entity.dto.PromotionGoodsDTO toPromotionGoodsDTO(PromotionGoods goods);

    /**
     * 商品 SKU → 促销商品（只忽略 id）。
     *
     * @param sku    商品 SKU
     * @param target 目标促销商品
     */
    @Mapping(target = "id", ignore = true)
    void applySkuKeepId(GoodsSku sku, @MappingTarget PromotionGoods target);

    /**
     * 积分商品 → 促销商品（忽略 id）。
     *
     * @param pointsGoods 积分商品
     * @param target      目标促销商品
     */
    @Mapping(target = "id", ignore = true)
    void applyPointsGoods(PointsGoods pointsGoods, @MappingTarget PromotionGoods target);

    /**
     * 砍价商品参数 → 促销商品（忽略 id）。
     *
     * @param dto    砍价参数
     * @param target 目标促销商品
     */
    @Mapping(target = "id", ignore = true)
    void applyBargain(BargainActivityGoodsDTO dto, @MappingTarget PromotionGoods target);

    /**
     * 商品 SKU → 促销商品（砍价链路，忽略 id、price）。
     *
     * @param sku    商品 SKU
     * @param target 目标促销商品
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "price", ignore = true)
    void applyBargainSku(GoodsSku sku, @MappingTarget PromotionGoods target);

    /**
     * 砍价商品 → 促销商品。
     *
     * @param source 砍价商品
     * @param target 目标促销商品
     */
    void copyBargainActivityGoods(BargainActivityGoods source, @MappingTarget PromotionGoods target);

    /**
     * 砍价商品 → 砍价商品 DTO。
     *
     * @param source 砍价商品
     * @param target 目标 DTO
     */
    void copyBargainActivityGoodsDto(BargainActivityGoods source, @MappingTarget BargainActivityGoodsDTO target);

    /**
     * 砍价商品 DTO → 实体（更新场景）。
     *
     * @param dto 砍价商品 DTO
     * @return 实体
     */
    BargainActivityGoods toBargainActivityGoods(BargainActivityGoodsDTO dto);

    /**
     * 砍价参数 → 砍价日志。
     *
     * @param source 砍价参数
     * @param target 目标日志
     */
    void copyBargainActivityLog(BargainActivityDTO source, @MappingTarget BargainActivityLog target);

    /**
     * 砍价活动 → 砍价活动视图。
     *
     * @param source 砍价活动
     * @param target 目标视图
     */
    void copyBargainActivity(BargainActivity source, @MappingTarget BargainActivityVO target);

    /**
     * 礼品卡活动 → 活动视图。
     *
     * @param source 活动
     * @param target 目标视图
     */
    void copyGiftCardCashActivity(GiftCardCashActivity source, @MappingTarget GiftCardCashActivityVO target);

    /**
     * 积分商品 → 积分商品视图。
     *
     * @param source 积分商品
     * @param target 目标视图
     */
    void copyPointsGoods(PointsGoods source, @MappingTarget PointsGoodsVO target);

    /**
     * 商品SKU实体 → 精简展示视图。
     *
     * <p>积分商品、砍价商品的详情只需要展示字段，不再整包暴露 {@code GoodsSku} 实体。
     *
     * @param sku 商品SKU实体
     * @return 精简展示视图
     */
    GoodsSkuBriefVO toGoodsSkuBriefVO(GoodsSku sku);

    /**
     * 积分商品视图 → 实体（库存更新场景）。
     *
     * @param vo 积分商品视图
     * @return 实体
     */
    PointsGoods toPointsGoods(PointsGoodsVO vo);

    /**
     * 秒杀申请 → 秒杀商品视图。
     *
     * @param source 秒杀申请
     * @param target 目标视图
     */
    void copySeckillApply(SeckillApply source, @MappingTarget SeckillGoodsVO target);

    /**
     * 秒杀活动 → 秒杀活动视图。
     *
     * @param source 秒杀活动
     * @param target 目标视图
     */
    void copySeckill(Seckill source, @MappingTarget SeckillVO target);

    /**
     * 卡密 → 卡密视图。
     *
     * @param source 卡密
     * @param target 目标视图
     */
    void copyGiftCardCashCredential(GiftCardCashCredential source, @MappingTarget GiftCardCashCredentialVO target);

    /**
     * 卡密 → 会员礼品卡视图。
     *
     * @param source 卡密
     * @param target 目标视图
     */
    void copyGiftCardCashMemberCard(GiftCardCashCredential source, @MappingTarget GiftCardCashMemberCardVO target);
    /**
     * 优惠券活动项视图 → 实体。
     *
     * @param vo 活动项视图
     * @return 活动项实体
     */
    CouponActivityItem toCouponActivityItem(CouponActivityItemVO vo);
    /**
     * 积分商品分类视图 → 实体。
     *
     * @param vo 分类视图
     * @return 实体
     */
    PointsGoodsCategory toPointsGoodsCategory(PointsGoodsCategoryVO vo);

    /**
     * 积分商品分类实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    PointsGoodsCategoryVO toPointsGoodsCategoryVO(PointsGoodsCategory entity);
    /**
     * 秒杀活动视图 → 实体。
     *
     * @param vo 秒杀视图
     * @return 秒杀实体
     */
    Seckill toSeckill(SeckillVO vo);

    /**
     * 秒杀活动实体 → 视图。
     *
     * @param entity 秒杀实体
     * @return 秒杀视图
     */
    SeckillVO toSeckillVO(Seckill entity);
    /**
     * 会员优惠券实体 → 视图。
     *
     * @param memberCoupon 会员优惠券
     * @return 会员优惠券视图
     */
    MemberCouponVO toMemberCouponVO(MemberCoupon memberCoupon);
    /**
     * 秒杀申请视图 → 实体。
     *
     * @param vo 申请视图
     * @return 申请实体
     */
    SeckillApply toSeckillApply(SeckillApplyVO vo);

    /**
     * 秒杀申请实体 → 视图。
     *
     * @param apply 申请实体
     * @return 申请视图
     */
    SeckillApplyVO toSeckillApplyVO(SeckillApply apply);

    /**
     * 秒杀申请覆盖复制（保留 id）。
     *
     * @param apply  申请实体
     * @param target 目标视图
     */
    void copySeckillApply(SeckillApply apply, @org.mapstruct.MappingTarget SeckillApplyVO target);
    /**
     * 满额活动视图 → 实体（入参场景，含促销商品与阶梯规则 payload）。
     *
     * @param vo 满额活动视图
     * @return 实体
     */
    FullDiscount toFullDiscount(FullDiscountVO vo);
    /**
     * 砍价商品实体 → DTO。
     *
     * @param goods 砍价商品
     * @return DTO
     */
    BargainActivityGoodsDTO toBargainActivityGoodsDTO(BargainActivityGoods goods);

    /**
     * 优惠券活动实体 → 视图。
     *
     * @param activity 活动实体
     * @return 视图
     */
    CouponActivityVO toCouponActivityVO(CouponActivity activity);

    /**
     * 砍价活动实体 → 视图。
     *
     * @param activity 活动实体
     * @return 视图
     */
    cn.breeze.modules.promotion.entity.vos.bargain.BargainActivityVO toBargainActivityVO(BargainActivity activity);
    /**
     * 砍价参与记录 → 视图。
     *
     * @param log 记录
     * @return 视图
     */
    BargainActivityLogVO toBargainActivityLogVO(BargainActivityLog log);
    /**
     * 积分商品实体 → 视图。
     *
     * @param goods 积分商品
     * @return 视图
     */
    PointsGoodsVO toPointsGoodsVO(PointsGoods goods);
}
