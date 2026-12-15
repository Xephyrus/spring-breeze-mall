package cn.breeze.modules.promotion.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.live.entity.dos.LiveCoupon;
import cn.breeze.modules.live.entity.dos.LiveRoom;
import cn.breeze.modules.live.entity.enums.LiveStautsEnum;
import cn.breeze.modules.live.support.LiveCouponReadSupport;
import cn.breeze.modules.promotion.entity.dos.Coupon;
import cn.breeze.modules.promotion.entity.dos.MemberCoupon;
import cn.breeze.modules.promotion.entity.dto.search.MemberCouponSearchParams;
import cn.breeze.modules.promotion.entity.enums.CouponGetEnum;
import cn.breeze.modules.promotion.entity.enums.MemberCouponStatusEnum;
import cn.breeze.modules.promotion.entity.enums.PromotionsScopeTypeEnum;
import cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum;
import cn.breeze.modules.promotion.entity.vos.MemberCouponVO;
import cn.breeze.modules.promotion.repository.MemberCouponRepository;
import cn.breeze.modules.promotion.service.MemberCouponService;
import cn.breeze.modules.promotion.support.CouponReceiveSupport;
import cn.breeze.modules.promotion.tools.PromotionTools;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 客户优惠券业务层实现
 * 优惠券发行量更新与直播资格数据读取复用独立组件，不反向依赖优惠券或直播业务服务。
 *
 * @author Chopper
 * @since 2020/8/21
 */
@Service
@CacheConfig(cacheNames = "{MemberCoupon}")
@RequiredArgsConstructor
public class MemberCouponServiceImpl implements MemberCouponService {

    private final CouponReceiveSupport couponReceive;

    /**
     * 缓存
     */
    private final Cache<Object> cache;

    private final LiveCouponReadSupport liveCouponReads;

    private final MemberCouponRepository memberCouponRepository;

    @Override
    public boolean save(MemberCoupon memberCoupon) {
        return memberCouponRepository.insert(memberCoupon);
    }

    @Override
    public boolean saveBatch(java.util.List<MemberCoupon> list) {
        return memberCouponRepository.saveBatch(list);
    }

    @Override
    public int renameStore(String storeId, String storeName) {
        return memberCouponRepository.renameStore(storeId, storeName);
    }

    @Override
    public int expireOverdue(java.util.Date now) {
        return memberCouponRepository.expireOverdue(now);
    }

    @Override
    public int purgeEndedBefore(java.util.Date before) {
        return memberCouponRepository.purgeEndedBefore(before);
    }

    @Override
    public MemberCoupon getById(String id) {
        return memberCouponRepository.findById(id).orElse(null);
    }

    @Override
    public void checkCouponLimit(String couponId, String memberId) {
        Coupon coupon = couponReceive.getById(couponId);
        long haveCoupons = memberCouponRepository.countByCouponIdAndMemberId(couponId, memberId);
        if (!PromotionsStatusEnum.START.name().equals(coupon.getPromotionStatus())) {
            throw new ServiceException(ResultCode.COUPON_RECEIVE_ERROR);
        }
        if (coupon.getPublishNum() != 0 && coupon.getReceivedNum() >= coupon.getPublishNum()) {
            throw new ServiceException(ResultCode.COUPON_NUM_INSUFFICIENT_ERROR);
        }
        if (!coupon.getCouponLimitNum().equals(0) && haveCoupons >= coupon.getCouponLimitNum()) {
            throw new ServiceException(ResultCode.COUPON_LIMIT_ERROR, "此优惠券最多领取" + coupon.getCouponLimitNum() + "张");
        }
    }

    /**
     * 领取优惠券
     *
     * @param couponId   优惠券编号
     * @param memberId   客户
     * @param memberName 客户名称
     */
    @Override
    @CacheEvict(key = "#memberId")
    @Transactional(rollbackFor = Exception.class)
    public void receiveBuyerCoupon(String couponId, String memberId, String memberName) {
        Coupon coupon = couponReceive.getById(couponId);
        if (coupon == null) {
            throw new ServiceException(ResultCode.COUPON_NOT_EXIST);
        }
        if (!CouponGetEnum.FREE.name().equals(coupon.getGetType())) {
            throw new ServiceException(ResultCode.COUPON_DO_NOT_RECEIVER);
        }
        this.receiverCoupon(couponId, memberId, memberName, coupon, null, null);
    }

    @Override
    @CacheEvict(key = "#memberId")
    @Transactional(rollbackFor = Exception.class)
    public MemberCoupon receiveLiveBuyerCoupon(String couponId, String liveRoomId, String memberId, String memberName) {
        LiveRoom liveRoom = liveCouponReads.getLiveRoomById(liveRoomId);
        if (liveRoom == null) {
            throw new ServiceException(ResultCode.LIVE_ROOM_NOT_EXIST);
        }
        if (!LiveStautsEnum.LIVING.name().equals(liveRoom.getLiveStatus())) {
            throw new ServiceException(ResultCode.LIVE_COUPON_RECEIVE_ERROR);
        }
        LiveCoupon liveCoupon = liveCouponReads.getByLiveRoomIdAndCouponId(liveRoomId, couponId);
        if (liveCoupon == null) {
            throw new ServiceException(ResultCode.LIVE_COUPON_NOT_EXIST);
        }
        Coupon coupon = couponReceive.getById(couponId);
        if (coupon == null) {
            throw new ServiceException(ResultCode.COUPON_NOT_EXIST);
        }
        if (!CouponGetEnum.FREE.name().equals(coupon.getGetType())) {
            throw new ServiceException(ResultCode.COUPON_DO_NOT_RECEIVER);
        }
        String liveRoomName =
                Strings.isNotEmpty(liveCoupon.getLiveRoomName()) ? liveCoupon.getLiveRoomName() : liveRoom.getTitle();
        return this.receiverCoupon(couponId, memberId, memberName, coupon, liveRoomId, liveRoomName);
    }

    @Override
    @CacheEvict(key = "#memberId")
    @Transactional(rollbackFor = Exception.class)
    public void receiveCoupon(String couponId, String memberId, String memberName) {
        Coupon coupon = couponReceive.getById(couponId);
        if (coupon != null) {
            this.receiverCoupon(couponId, memberId, memberName, coupon, null, null);
        } else {
            throw new ServiceException(ResultCode.COUPON_NOT_EXIST);
        }
    }

    @Override
    public IPage<MemberCoupon> getMemberCoupons(MemberCouponSearchParams param, PageVO pageVo) {
        QueryWrapper<MemberCoupon> queryWrapper = param.queryWrapper();
        Page<MemberCoupon> page = memberCouponRepository.pageMatching(PageUtil.initPage(pageVo), queryWrapper);
        if (containsExpiredCoupon(page.getRecords())) {
            this.expireInvalidMemberCoupon(param.getMemberId());
            return memberCouponRepository.pageMatching(PageUtil.initPage(pageVo), queryWrapper);
        }
        return page;
    }

    /**
     * 获取客户优惠券列表
     *
     * @param param 查询参数
     * @return 客户优惠券列表
     */
    @Override
    public List<MemberCoupon> getMemberCoupons(MemberCouponSearchParams param) {
        List<MemberCoupon> list = memberCouponRepository.listMatching(param.queryWrapper());
        if (containsExpiredCoupon(list)) {
            this.expireInvalidMemberCoupon(param.getMemberId());
            return memberCouponRepository.listMatching(param.queryWrapper());
        }
        return list;
    }

    /**
     * 获取当前用户的优惠券列表（优先读取缓存）
     *
     * @param memberId 客户id
     * @return 客户优惠券列表
     */
    @Override
    @Cacheable(key = "#memberId")
    public List<MemberCoupon> getMemberCoupons(String memberId) {
        MemberCouponSearchParams searchParams = new MemberCouponSearchParams();
        searchParams.setMemberId(
                Objects.requireNonNull(UserContext.getCurrentUser()).getId());
        searchParams.setMemberCouponStatus(MemberCouponStatusEnum.NEW.name());
        searchParams.setPromotionStatus(PromotionsStatusEnum.START.name());
        return this.getMemberCoupons(searchParams);
    }

    /**
     * 获取客户优惠券列表
     *
     * @param param  查询参数
     * @param pageVo 分页参数
     * @return 客户优惠券列表
     */
    @Override
    public IPage<MemberCoupon> getMemberCouponsByCanUse(
            MemberCouponSearchParams param, Double totalPrice, PageVO pageVo) {
        List<String> storeIds = new ArrayList<>(Arrays.asList(param.getStoreId().split(",")));
        storeIds.add(PromotionTools.PLATFORM_ID);
        return memberCouponRepository.pageUsable(
                PageUtil.initPage(pageVo), storeIds, param.getMemberId(), param.getScopeId(), totalPrice, new Date());
    }

    /**
     * 获取当前客户当前商品可用的客户优惠券
     *
     * @param memberId  客户Id
     * @param couponIds 优惠券id列表
     * @return 客户优惠券列表
     */
    @Override
    public List<MemberCoupon> getCurrentGoodsCanUse(String memberId, List<String> couponIds, Double totalPrice) {
        return memberCouponRepository.listCurrentGoodsCanUse(
                memberId,
                couponIds,
                totalPrice,
                new Date(),
                PromotionsScopeTypeEnum.ALL.name(),
                MemberCouponStatusEnum.NEW.name());
    }

    /**
     * 获取当前客户全品类优惠券
     *
     * @param memberId 客户Id
     * @param storeId  店铺id
     * @return 客户优惠券列表
     */
    @Override
    public List<MemberCoupon> getAllScopeMemberCoupon(String memberId, List<String> storeId) {
        return memberCouponRepository.listAllScopeByMember(
                memberId, storeId, new Date(), PromotionsScopeTypeEnum.ALL.name(), MemberCouponStatusEnum.NEW.name());
    }

    /**
     * 获取当前客户全品类优惠券
     *
     * @param param 查询参数
     * @return 客户优惠券列表
     */
    @Override
    public MemberCoupon getMemberCoupon(MemberCouponSearchParams param) {
        return memberCouponRepository.findOneMatching(param.queryWrapper()).orElse(null);
    }

    @Override
    public long getMemberCouponsNum() {
        AuthUser authUser = Objects.requireNonNull(UserContext.getCurrentUser());
        return memberCouponRepository.countUnusedByMember(authUser.getId(), MemberCouponStatusEnum.NEW.name());
    }

    @Override
    @CacheEvict(key = "#memberId")
    @Transactional(rollbackFor = Exception.class)
    public void used(String memberId, List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        List<MemberCoupon> memberCoupons = memberCouponRepository.listByIds(ids);

        // 如果查出来的优惠券数量不一致
        if (memberCoupons.size() != ids.size()) {
            throw new ServiceException(ResultCode.COUPON_EXPIRED);
        }
        for (MemberCoupon memberCoupon : memberCoupons) {
            // 券必须属于当前会员：否则可以拿别人的券 id 来核销（对方的券被作废，自己却拿到折扣）
            if (!memberId.equals(memberCoupon.getMemberId())) {
                throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
            }
            if (!MemberCouponStatusEnum.NEW.name().equals(memberCoupon.getMemberCouponStatus())) {
                throw new ServiceException(ResultCode.COUPON_EXPIRED);
            }
        }

        // 逐张 CAS：只有仍是 NEW 才能改成 USED。
        // 原来「先查状态、再 updateBatchById」的写法在并发下会让同一张券被两个订单同时核销。
        Date now = new Date();
        for (String id : ids) {
            boolean updated = memberCouponRepository.markUsedCas(
                    id, memberId, MemberCouponStatusEnum.NEW.name(), MemberCouponStatusEnum.USED.name(), now);
            if (!updated) {
                // 已经被并发核销/关闭：整笔交易回滚
                throw new ServiceException(ResultCode.COUPON_EXPIRED);
            }
        }
    }

    /**
     * 作废当前客户优惠券
     *
     * @param id id
     */
    @Override
    @CacheEvict(key = "#memberId")
    @Transactional(rollbackFor = Exception.class)
    public void cancellation(String memberId, String id) {
        memberCouponRepository.markClosed(id, MemberCouponStatusEnum.CLOSED.name());
    }

    /**
     * 关闭客户优惠券
     *
     * @param couponIds 优惠券id集合
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeMemberCoupon(List<String> couponIds) {
        this.cache.vagueDel("{MemberCoupon}");
        memberCouponRepository.closeByCouponIds(couponIds, MemberCouponStatusEnum.CLOSED.name());
    }

    @Override
    public boolean recoveryMemberCoupon(List<String> memberCouponIds) {
        return memberCouponRepository.recoverToNew(memberCouponIds, MemberCouponStatusEnum.NEW.name()) > 0;
    }

    @Override
    public void voidCoupon(String couponId) {
        memberCouponRepository.voidByCouponId(couponId, MemberCouponStatusEnum.CLOSED.name());
    }

    @Override
    public Page<MemberCouponVO> getMemberCouponsPage(Page<MemberCoupon> page, MemberCouponSearchParams param) {
        QueryWrapper<MemberCouponVO> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(Strings.isNotEmpty(param.getMemberId()), "mc.member_id", param.getMemberId());
        queryWrapper.eq(Strings.isNotEmpty(param.getStoreId()), "c.store_id", param.getStoreId());
        queryWrapper.like(Strings.isNotEmpty(param.getMemberName()), "mc.member_name", param.getMemberName());
        queryWrapper.eq(Strings.isNotEmpty(param.getCouponId()), "mc.coupon_id", param.getCouponId());
        queryWrapper.like(Strings.isNotEmpty(param.getCouponName()), "c.coupon_name", param.getCouponName());
        queryWrapper.eq(Strings.isNotEmpty(param.getGetType()), "mc.get_type", param.getGetType());
        // 按关联范围筛选：取值必须是 scopeType 本身。
        // 修前这里写的是 param.getPromotionStatus()，条件判 scopeType、取值取 promotionStatus，
        // 只传 scopeType 时拼出 `mc.scope_type = null`，列表永远为空。
        if (Strings.isNotEmpty(param.getScopeType())) {
            queryWrapper.eq(
                    "mc.scope_type",
                    PromotionsScopeTypeEnum.valueOf(param.getScopeType()).name());
        }
        queryWrapper.eq(Strings.isNotEmpty(param.getCouponType()), "mc.coupon_type", param.getCouponType());
        queryWrapper.eq(
                Strings.isNotEmpty(param.getMemberCouponStatus()),
                "mc.member_coupon_status",
                param.getMemberCouponStatus());
        if (param.getStartTime() != null) {
            queryWrapper.ge("mc.start_time", new Date(param.getStartTime()));
        }
        if (param.getEndTime() != null) {
            queryWrapper.le("mc.end_time", new Date(param.getEndTime()));
        }
        return memberCouponRepository.pageWithCoupon(page, queryWrapper);
    }

    @Override
    public long getMemberCouponNum(String memberId, String couponId) {
        return memberCouponRepository.countByMemberAndCoupon(memberId, couponId);
    }

    @Override
    public IPage<MemberCoupon> pageByCouponId(String couponId, PageVO pageVO) {
        return memberCouponRepository.pageByCouponId(PageUtil.initPage(pageVO), couponId);
    }

    /**
     * 清除无效的客户优惠券
     *
     * @return 是否操作成功
     */
    @Override
    @CacheEvict(key = "#memberId")
    public boolean expireInvalidMemberCoupon(String memberId) {
        // 将过期优惠券变更为过期状体
        return memberCouponRepository.markExpired(
                        memberId, MemberCouponStatusEnum.NEW.name(), MemberCouponStatusEnum.EXPIRE.name(), new Date())
                > 0;
    }

    /**
     * 判断查询结果中是否存在结束时间早于当前时间的券，保留原有到期边界。
     *
     * @param coupons 查询到的会员券列表，可为null
     * @return 存在到期券时为true
     */
    private boolean containsExpiredCoupon(List<MemberCoupon> coupons) {
        if (coupons == null || coupons.isEmpty()) {
            return false;
        }
        Date now = new Date();
        return coupons.stream()
                .anyMatch(coupon ->
                        coupon.getEndTime() != null && coupon.getEndTime().before(now));
    }

    /**
     * 检查用户领券限制、原子增加已领数量后保存会员券，沿用公开领券入口的事务和缓存失效规则。
     * 发行量更新或会员券写入失败时由入口事务回滚；直播来源信息随会员券保存。
     *
     * @param couponId 优惠券主键
     * @param memberId 领券会员主键
     * @param memberName 领券会员名称
     * @param coupon 用于会员券快照的优惠券
     * @param liveRoomId 来源直播间主键，非直播领券时为null
     * @param liveRoomName 来源直播间名称，非直播领券时为null
     * @return 已保存的会员券
     */
    private MemberCoupon receiverCoupon(
            String couponId,
            String memberId,
            String memberName,
            Coupon coupon,
            String liveRoomId,
            String liveRoomName) {
        // 先锁券模板行：同一券的「限领检查 + 原子发行量递增 + 会员券写入」串行执行，
        // 避免并发请求都通过 checkCouponLimit 的 count-then-insert 检查。
        couponReceive.lockCoupon(couponId);
        this.checkCouponLimit(couponId, memberId);
        // 先原子增加已领数量，由发行量上限约束防止超发；不足时抛错，由入口事务回滚。
        couponReceive.receiveCoupon(couponId, 1);
        MemberCoupon memberCoupon = new MemberCoupon(coupon);
        memberCoupon.setMemberId(memberId);
        memberCoupon.setMemberName(memberName);
        memberCoupon.setMemberCouponStatus(MemberCouponStatusEnum.NEW.name());
        memberCoupon.setPlatformFlag((PromotionTools.PLATFORM_ID).equals(coupon.getStoreId()));
        memberCoupon.setLiveRoomId(liveRoomId);
        memberCoupon.setLiveRoomName(liveRoomName);
        memberCouponRepository.insert(memberCoupon);
        return memberCoupon;
    }
}
