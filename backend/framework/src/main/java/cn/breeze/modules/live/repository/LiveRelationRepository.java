package cn.breeze.modules.live.repository;

import cn.breeze.modules.live.entity.dos.LiveBlock;
import cn.breeze.modules.live.entity.dos.LiveCoupon;
import cn.breeze.modules.live.entity.dos.LiveMessage;
import cn.breeze.modules.live.entity.dos.LiveUser;
import cn.breeze.modules.live.entity.dto.LiveMessageSearchDTO;
import cn.breeze.modules.live.entity.dto.LiveUserSearchDTO;
import cn.breeze.modules.live.mapper.LiveBlockMapper;
import cn.breeze.modules.live.mapper.LiveCouponMapper;
import cn.breeze.modules.live.mapper.LiveMessageMapper;
import cn.breeze.modules.live.mapper.LiveUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 直播间的从属数据（封禁 / 优惠券 / 观看用户 / 聊天消息）数据访问。
 *
 * <p>这四类数据都「挂在直播间下」，删除与查询几乎都带直播间维度；
 * 放在同一个文件里是因为它们共享同一条生命周期，拆开反而要多维护四个注入点。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class LiveRelationRepository {

    private final LiveBlockMapper liveBlockMapper;
    private final LiveCouponMapper liveCouponMapper;
    private final LiveUserMapper liveUserMapper;
    private final LiveMessageMapper liveMessageMapper;

    /**
     * 查店铺的封禁列表。
     *
     * @param storeId 店铺主键
     * @return 封禁记录
     */
    /**
     * 分页查询直播间消息（条件由 DTO 的 queryWrapper 提供，收在本类内）。
     *
     * @param page 分页参数
     * @param dto  查询条件
     * @return 分页结果
     */
    public IPage<LiveMessage> pageMessages(IPage<LiveMessage> page, LiveMessageSearchDTO dto) {
        return liveMessageMapper.selectPage(page, dto.getQueryWrapper());
    }

    /**
     * 新增直播消息。
     *
     * @param message 消息
     * @return 是否成功
     */
    public boolean insertMessage(LiveMessage message) {
        return liveMessageMapper.insert(message) > 0;
    }

    /**
     * 按主键更新直播消息。
     *
     * @param message 消息
     * @return 是否成功
     */
    public boolean updateMessage(LiveMessage message) {
        return liveMessageMapper.updateById(message) > 0;
    }

    /**
     * 按主键查询直播消息。
     *
     * @param id 主键
     * @return 消息（不存在时为空）
     */
    public Optional<LiveMessage> findMessageById(String id) {
        return Optional.ofNullable(liveMessageMapper.selectById(id));
    }

    /**
     * 新增或更新拉黑记录（同一用户+直播间重复拉黑时更新原因）。
     *
     * @param liveBlock 拉黑记录
     * @return 是否成功
     */
    public boolean saveOrUpdateBlock(LiveBlock liveBlock) {
        if (liveBlock.getId() == null) {
            return liveBlockMapper.insert(liveBlock) > 0;
        }
        return liveBlockMapper.updateById(liveBlock) > 0;
    }

    public List<LiveBlock> listBlocksByStoreId(String storeId) {
        return liveBlockMapper.selectList(new LambdaQueryWrapper<LiveBlock>().eq(LiveBlock::getStoreId, storeId));
    }

    /**
     * 店铺封禁列表分页。
     *
     * @param page    分页参数
     * @param storeId 店铺主键
     * @return 分页结果
     */
    public IPage<LiveBlock> pageBlocksByStoreId(IPage<LiveBlock> page, String storeId) {
        return liveBlockMapper.selectPage(page, new LambdaQueryWrapper<LiveBlock>().eq(LiveBlock::getStoreId, storeId));
    }

    /**
     * 解除封禁（按用户 + 店铺）。
     *
     * <p>限定店铺：同一个人可能在 A 店被封却仍是 B 店的正常观众，只按 userId 删会跨店误解封。
     *
     * @param userId  用户主键
     * @param storeId 店铺主键
     * @return 影响行数
     */
    public int deleteBlockByUserAndStore(String userId, String storeId) {
        return liveBlockMapper.delete(new LambdaQueryWrapper<LiveBlock>()
                .eq(LiveBlock::getUserId, userId)
                .eq(LiveBlock::getStoreId, storeId));
    }

    /**
     * 查直播间配置的优惠券。
     *
     * @param liveRoomId 直播间主键
     * @return 优惠券列表
     */
    public List<LiveCoupon> listCouponsByRoomId(String liveRoomId) {
        return liveCouponMapper.selectList(
                new LambdaQueryWrapper<LiveCoupon>().eq(LiveCoupon::getLiveRoomId, liveRoomId));
    }

    /**
     * 删除直播间的全部优惠券（直播间删除时清理）。
     *
     * @param liveRoomId 直播间主键
     * @return 影响行数
     */
    public int deleteCouponsByRoomId(String liveRoomId) {
        return liveCouponMapper.delete(new LambdaQueryWrapper<LiveCoupon>().eq(LiveCoupon::getLiveRoomId, liveRoomId));
    }

    /**
     * 取消直播间内所有优惠券的推荐状态。
     *
     * @param liveRoomId 直播间主键
     * @return 影响行数
     */
    public int clearCouponRecommendByRoomId(String liveRoomId) {
        return liveCouponMapper.update(
                null,
                new LambdaUpdateWrapper<LiveCoupon>()
                        .eq(LiveCoupon::getLiveRoomId, liveRoomId)
                        .set(LiveCoupon::getRecommend, false));
    }

    /**
     * 查某用户在某直播间的观看记录（取最早一条，避免并发创建导致的重复读）。
     *
     * @param liveRoomId 直播间主键
     * @param userId     用户主键
     * @return 观看记录（不存在时为空）
     */
    public Optional<LiveUser> findFirstLiveUser(String liveRoomId, String userId) {
        return Optional.ofNullable(liveUserMapper.selectOne(
                new LambdaQueryWrapper<LiveUser>()
                        .eq(LiveUser::getLiveRoomId, liveRoomId)
                        .eq(LiveUser::getUserId, userId)
                        .orderByAsc(LiveUser::getCreateTime)
                        .last("LIMIT 1"),
                false));
    }

    /**
     * 统计直播间观看人数（关播时写回统计值）。
     *
     * @param liveRoomId 直播间主键
     * @return 观看人数
     */
    public long countLiveUsersByRoomId(String liveRoomId) {
        return liveUserMapper.selectCount(new LambdaQueryWrapper<LiveUser>().eq(LiveUser::getLiveRoomId, liveRoomId));
    }

    /**
     * 删除某用户在某直播间的聊天消息。
     *
     * @param liveRoomId 直播间主键
     * @param userId     用户主键
     * @return 影响行数
     */
    public int deleteMessagesByRoomAndUser(String liveRoomId, String userId) {
        return liveMessageMapper.delete(new LambdaQueryWrapper<LiveMessage>()
                .eq(LiveMessage::getLiveRoomId, liveRoomId)
                .eq(LiveMessage::getUserId, userId));
    }

    /**
     * 按「直播间 + 优惠券」查关联。
     *
     * <p>沿用 {@code selectOne}（不吞异常）：同一直播间重复挂同一张券属于数据错误，
     * 这里暴露出来比随机取一条更安全。
     *
     * @param liveRoomId 直播间主键
     * @param couponId   优惠券主键
     * @return 关联（不存在时为空）
     */
    public Optional<LiveCoupon> findCouponByRoomAndCoupon(String liveRoomId, String couponId) {
        return Optional.ofNullable(liveCouponMapper.selectOne(new LambdaQueryWrapper<LiveCoupon>()
                .eq(LiveCoupon::getLiveRoomId, liveRoomId)
                .eq(LiveCoupon::getCouponId, couponId)));
    }

    /**
     * 分页查询直播间用户（条件由 DTO 的 queryWrapper 提供）。
     *
     * @param page 分页参数
     * @param dto  查询条件
     * @return 分页结果
     */
    public IPage<LiveUser> pageLiveUsers(IPage<LiveUser> page, LiveUserSearchDTO dto) {
        return liveUserMapper.selectPage(page, dto.getQueryWrapper());
    }

    /**
     * 按条件查询直播间用户列表。
     *
     * @param dto 查询条件
     * @return 用户列表
     */
    public List<LiveUser> listLiveUsers(LiveUserSearchDTO dto) {
        return liveUserMapper.selectList(dto.getQueryWrapper());
    }

    /**
     * 按主键查询直播间用户。
     *
     * @param id 主键
     * @return 用户（不存在时为空）
     */
    public Optional<LiveUser> findLiveUserById(String id) {
        return Optional.ofNullable(liveUserMapper.selectById(id));
    }

    /**
     * 新增直播间用户。
     *
     * @param liveUser 用户
     * @return 是否成功
     */
    public boolean insertLiveUser(LiveUser liveUser) {
        return liveUserMapper.insert(liveUser) > 0;
    }

    /**
     * 按主键更新直播间用户。
     *
     * @param liveUser 用户
     * @return 是否成功
     */
    public boolean updateLiveUser(LiveUser liveUser) {
        return liveUserMapper.updateById(liveUser) > 0;
    }

    /**
     * 按主键查询优惠券。
     *
     * @param id 主键
     * @return 优惠券（不存在时为空）
     */
    public Optional<LiveCoupon> findCouponById(String id) {
        return Optional.ofNullable(liveCouponMapper.selectById(id));
    }

    /**
     * 批量保存优惠券。
     *
     * @param coupons 优惠券列表
     * @return 是否全部成功
     */
    public boolean saveCoupons(List<LiveCoupon> coupons) {
        if (coupons == null || coupons.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (LiveCoupon coupon : coupons) {
            inserted += liveCouponMapper.insert(coupon);
        }
        return inserted == coupons.size();
    }

    /**
     * 按主键批量删除优惠券。
     *
     * @param ids 主键集合
     * @return 删除行数
     */
    public int deleteCouponsByIds(java.util.Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return liveCouponMapper.deleteByIds(ids);
    }

    /**
     * 按主键更新优惠券。
     *
     * @param coupon 优惠券
     * @return 是否成功
     */
    public boolean updateCoupon(LiveCoupon coupon) {
        return liveCouponMapper.updateById(coupon) > 0;
    }
}
