package cn.lili.modules.promotion.serviceimpl;

import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;
import cn.lili.common.security.AuthUser;
import cn.lili.common.security.context.UserContext;
import cn.lili.common.utils.CurrencyUtil;
import cn.lili.common.utils.Numbers;
import cn.lili.common.utils.Randoms;
import cn.lili.common.vo.PageVO;
import cn.lili.modules.goods.entity.dos.GoodsSku;
import cn.lili.modules.goods.service.GoodsSkuService;
import cn.lili.modules.member.entity.dos.Member;
import cn.lili.modules.member.service.MemberService;
import cn.lili.modules.promotion.convert.PromotionConvertMapper;
import cn.lili.modules.promotion.entity.dos.BargainActivity;
import cn.lili.modules.promotion.entity.dos.BargainActivityGoods;
import cn.lili.modules.promotion.entity.dos.BargainActivityLog;
import cn.lili.modules.promotion.entity.dto.BargainActivityDTO;
import cn.lili.modules.promotion.entity.dto.search.BargainActivityQuery;
import cn.lili.modules.promotion.entity.dto.search.BargainActivitySearchParams;
import cn.lili.modules.promotion.entity.enums.BargainStatusEnum;
import cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum;
import cn.lili.modules.promotion.entity.vos.bargain.BargainActivityVO;
import cn.lili.modules.promotion.mapper.BargainActivityMapper;
import cn.lili.modules.promotion.service.BargainActivityGoodsService;
import cn.lili.modules.promotion.service.BargainActivityLogService;
import cn.lili.modules.promotion.service.BargainActivityService;
import cn.lili.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 砍价活动参与记录业务层实现
 * 单向调用日志服务完成砍价记录写入；日志服务不回调本服务，无需延迟注入。
 *
 * @author qiuqiu
 * @since 2021/7/1
 */
@Service
@RequiredArgsConstructor
public class BargainActivityServiceImpl extends ServiceImpl<BargainActivityMapper, BargainActivity>
        implements BargainActivityService {

    private final BargainActivityGoodsService bargainActivityGoodsService;
    private final BargainActivityLogService bargainActivityLogService;
    private final MemberService memberService;
    private final GoodsSkuService goodsSkuService;
    private final RedissonClient redissonClient;
    private final PlatformTransactionManager transactionManager;

    @Override
    public BargainActivity getBargainActivity(BargainActivitySearchParams bargainActivitySearchParams) {
        return this.getOne(bargainActivitySearchParams.wrapper());
    }

    @Override
    public BargainActivityVO getBargainActivityVO(BargainActivitySearchParams bargainActivitySearchParams) {
        AuthUser authUser = Objects.requireNonNull(UserContext.getCurrentUser());
        BargainActivity bargainActivity = this.getBargainActivity(bargainActivitySearchParams);
        BargainActivityVO bargainActivityVO = new BargainActivityVO();
        // 判断是否参与活动
        if (bargainActivity == null) {
            return bargainActivityVO;
        }
        PromotionConvertMapper.INSTANCE.copyBargainActivity(bargainActivity, bargainActivityVO);

        // 判断是否发起了砍价活动,如果发起可参与活动
        bargainActivityVO.setLaunch(true);
        // 如果已发起砍价判断用户是否可以砍价
        BargainActivityLog bargainActivityLog =
                bargainActivityLogService.getOne(new LambdaQueryWrapper<BargainActivityLog>()
                        .eq(BargainActivityLog::getBargainActivityId, bargainActivity.getId())
                        .eq(BargainActivityLog::getBargainMemberId, authUser.getId()));
        if (bargainActivityLog == null) {
            bargainActivityVO.setHelp(true);
        }
        // 判断活动已通过并且是当前用户发起的砍价则可以进行购买
        if (bargainActivity.getStatus().equals(BargainStatusEnum.SUCCESS.name())
                && bargainActivity
                        .getMemberId()
                        .equals(UserContext.getCurrentUser().getId())) {
            bargainActivityVO.setPass(true);
        }
        return bargainActivityVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BargainActivityLog add(String id) {
        AuthUser authUser = Objects.requireNonNull(UserContext.getCurrentUser());
        // 根据skuId查询当前sku是否参与活动并且是在活动进行中
        BargainActivityGoods bargainActivityGoods = bargainActivityGoodsService.getById(id);
        // 只有砍价商品存在且已经开始的活动才可以发起砍价
        if (bargainActivityGoods == null
                || !bargainActivityGoods.getPromotionStatus().equals(PromotionsStatusEnum.START.name())) {
            throw new ServiceException(ResultCode.PROMOTION_STATUS_END);
        }
        BargainActivityLog bargainActivityLog = new BargainActivityLog();
        // 获取客户信息
        Member member = memberService.getById(authUser.getId());
        // 校验此活动是否已经发起过
        QueryWrapper<BargainActivity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("bargain_activity_goods_id", bargainActivityGoods.getId());
        queryWrapper.eq("member_id", member.getId());
        if (this.count(queryWrapper) > 0) {
            throw new ServiceException(ResultCode.BARGAIN_ACTIVITY_MEMBER_ERROR);
        }
        BargainActivity bargainActivity = new BargainActivity();
        // 获取商品信息
        GoodsSku goodsSku = goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(bargainActivityGoods.getSkuId());
        if (goodsSku != null) {
            bargainActivity.setSkuId(bargainActivityGoods.getSkuId());
            bargainActivity.setGoodsName(goodsSku.getGoodsName());
            bargainActivity.setBargainActivityGoodsId(bargainActivityGoods.getId());
            bargainActivity.setThumbnail(goodsSku.getThumbnail());
            bargainActivity.setMemberId(UserContext.getCurrentUser().getId());
            bargainActivity.setMemberName(member.getUsername());
            bargainActivity.setStatus(BargainStatusEnum.START.name());
            // 剩余砍价金额 开始 是商品金额
            bargainActivity.setSurplusPrice(goodsSku.getPrice());
            // 砍价最低购买金额
            bargainActivity.setPurchasePrice(bargainActivityGoods.getPurchasePrice());
            // 保存我的砍价活动
            boolean result = this.save(bargainActivity);

            // 因为发起砍价就是自己给自己砍一刀，所以要添加砍价记录信息
            if (result) {
                bargainActivityLog = this.helpBargain(bargainActivity.getId());
            }
        }
        return bargainActivityLog;
    }

    @Override
    public BargainActivityLog helpBargain(String bargainActivityId) {
        AuthUser authUser = Objects.requireNonNull(UserContext.getCurrentUser());
        RLock lock = redissonClient.getLock("BARGAIN_ACTIVITY_LOCK:" + bargainActivityId);
        boolean locked = false;
        try {
            // 等待3秒，leaseTime=-1启用看门狗自动续期，避免长时间业务执行锁提前失效
            locked = lock.tryLock(3, -1, TimeUnit.SECONDS);
            if (!locked) {
                throw new ServiceException(ResultCode.PROMOTION_LOG_EXIST);
            }

            return executeInTransaction(() -> {
                // 获取客户信息
                Member member = memberService.getById(authUser.getId());
                // 根据砍价发起活动id查询砍价活动信息
                BargainActivity bargainActivity = this.getById(bargainActivityId);
                // 判断活动非空或非正在进行中的活动
                if (bargainActivity == null || !bargainActivity.getStatus().equals(PromotionsStatusEnum.START.name())) {
                    throw new ServiceException(ResultCode.PROMOTION_STATUS_END);
                } else if (member == null) {
                    throw new ServiceException(ResultCode.USER_NOT_EXIST);
                }
                // 根据skuId查询当前sku是否参与活动并且是在活动进行中
                BargainActivityGoods bargainActivityGoods =
                        bargainActivityGoodsService.getById(bargainActivity.getBargainActivityGoodsId());
                if (bargainActivityGoods == null) {
                    throw new ServiceException(ResultCode.PROMOTION_STATUS_END);
                }
                // 判断是否已参与
                LambdaQueryWrapper<BargainActivityLog> lambdaQueryWrapper = new LambdaQueryWrapper<BargainActivityLog>()
                        .eq(BargainActivityLog::getBargainActivityId, bargainActivityId)
                        .eq(BargainActivityLog::getBargainMemberId, member.getId());
                if (bargainActivityLogService.count(lambdaQueryWrapper) > 0) {
                    throw new ServiceException(ResultCode.PROMOTION_LOG_EXIST);
                }

                // 添加砍价记录
                BargainActivityDTO bargainActivityDTO = new BargainActivityDTO();
                bargainActivityDTO.setBargainActivityGoodsId(bargainActivity.getBargainActivityGoodsId());
                bargainActivityDTO.setBargainActivityId(bargainActivityId);
                // 获取砍价金额
                Double price = this.getBargainPrice(bargainActivityGoods, bargainActivity.getSurplusPrice());
                bargainActivityDTO.setBargainPrice(price);
                // 计算剩余金额
                bargainActivityDTO.setSurplusPrice(CurrencyUtil.sub(bargainActivity.getSurplusPrice(), price));
                bargainActivityDTO.setBargainMemberId(member.getId());
                bargainActivityDTO.setBargainMemberName(member.getUsername());
                bargainActivityDTO.setBargainMemberFace(member.getFace());
                BargainActivityLog bargainActivityLog =
                        bargainActivityLogService.addBargainActivityLog(bargainActivityDTO);

                // 如果可砍金额为0的话说明活动成功了
                if (Double.doubleToLongBits(bargainActivityDTO.getSurplusPrice()) == Double.doubleToLongBits(0D)) {
                    bargainActivity.setStatus(BargainStatusEnum.SUCCESS.name());
                }
                bargainActivity.setSurplusPrice(bargainActivityLog.getSurplusPrice());
                this.updateById(bargainActivity);
                return bargainActivityLog;
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServiceException(ResultCode.ERROR);
        } catch (DuplicateKeyException e) {
            // 数据库联合唯一索引兜底，当并发穿透时避免抛出500异常
            throw new ServiceException(ResultCode.PROMOTION_LOG_EXIST);
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public IPage<BargainActivity> getForPage(BargainActivityQuery bargainActivityQuery, PageVO page) {
        QueryWrapper<BargainActivity> queryWrapper = bargainActivityQuery.wrapper();
        return this.page(PageUtil.initPage(page), queryWrapper);
    }

    /**
     * 结束砍价活动
     *
     * @param bargainId 砍价活动id
     * @return 是否更新成功
     */
    @Override
    public boolean endBargainActivity(String bargainId) {
        return this.update(new LambdaUpdateWrapper<BargainActivity>()
                .eq(BargainActivity::getId, bargainId)
                .set(BargainActivity::getStatus, BargainStatusEnum.END.name()));
    }

    /**
     * 随机获取砍一刀价格
     *
     * @param bargainActivityGoods 砍价商品信息
     * @param surplusPrice        剩余可砍金额
     * @return 砍一刀价格
     */
    private Double getBargainPrice(BargainActivityGoods bargainActivityGoods, Double surplusPrice) {

        // 如果剩余砍价金额小于最低砍价金额则返回0
        if (bargainActivityGoods.getLowestPrice() > surplusPrice) {
            return surplusPrice;
        }

        // 如果金额相等则直接返回
        if (bargainActivityGoods.getLowestPrice().equals(bargainActivityGoods.getHighestPrice())) {
            return bargainActivityGoods.getLowestPrice();
        }
        // 获取随机砍价金额
        BigDecimal bigDecimal = Randoms.randomBigDecimal(
                Numbers.toBigDecimal(bargainActivityGoods.getLowestPrice()),
                Numbers.toBigDecimal(bargainActivityGoods.getHighestPrice()));

        if (bigDecimal.setScale(2, RoundingMode.UP).doubleValue() > surplusPrice) {
            return surplusPrice;
        }
        return bigDecimal.setScale(2, RoundingMode.UP).doubleValue();
    }

    /**
     * 在事务中执行操作；若无事务管理器则直接在当前上下文执行。
     *
     * @param action 事务内执行的逻辑
     * @param <T>    返回值类型
     * @return 业务执行结果
     */
    private <T> T executeInTransaction(Supplier<T> action) {
        if (transactionManager != null) {
            return new TransactionTemplate(transactionManager).execute(status -> action.get());
        }
        return action.get();
    }
}
