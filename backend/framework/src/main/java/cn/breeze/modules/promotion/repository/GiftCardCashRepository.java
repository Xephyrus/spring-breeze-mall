package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.GiftCardCashActivity;
import cn.breeze.modules.promotion.entity.dos.GiftCardCashCreateBatch;
import cn.breeze.modules.promotion.entity.dos.GiftCardCashCredential;
import cn.breeze.modules.promotion.mapper.GiftCardCashActivityMapper;
import cn.breeze.modules.promotion.mapper.GiftCardCashCreateBatchMapper;
import cn.breeze.modules.promotion.mapper.GiftCardCashCredentialMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Collection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 礼品卡活动 / 制卡批次 / 卡密凭证的数据访问。
 *
 * <p>**只覆盖 Spring Bean（`GiftCardCashServiceImpl`）用到的读改**。
 * 三个 `GiftCardCash*Support` 是**静态工具类**（mapper 由参数传入），
 * 里面的 Wrapper 属于结构性例外：它们没有可注入的依赖，收口的前提是先把它们改成 Bean，
 * 那是另一件事，不混在本批里做。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class GiftCardCashRepository {

    private final GiftCardCashActivityMapper activityMapper;
    private final GiftCardCashCreateBatchMapper createBatchMapper;
    private final GiftCardCashCredentialMapper credentialMapper;

    /**
     * 活动下的制卡批次数（删除活动前的前置校验）。
     *
     * @param activityId 活动主键
     * @return 批次数
     */
    public long countCreateBatchesByActivity(String activityId) {
        return createBatchMapper.selectCount(new LambdaQueryWrapper<GiftCardCashCreateBatch>()
                .eq(GiftCardCashCreateBatch::getActivityId, activityId)
                .eq(GiftCardCashCreateBatch::getDeleteFlag, false));
    }

    /**
     * 逻辑删除活动（**带未删除守卫**，重复删除不会报错也不会改到已删数据）。
     *
     * @param activityId 活动主键
     * @return 影响行数
     */
    public int markActivityDeleted(String activityId) {
        return activityMapper.update(
                null,
                new LambdaUpdateWrapper<GiftCardCashActivity>()
                        .set(GiftCardCashActivity::getDeleteFlag, true)
                        .eq(GiftCardCashActivity::getId, activityId)
                        .eq(GiftCardCashActivity::getDeleteFlag, false));
    }

    /**
     * 活动下卡密总数（含已发、未发，不含逻辑删除）。
     *
     * @param activityId 活动主键
     * @return 卡密数量
     */
    public long countCredentialsByActivity(String activityId) {
        return credentialMapper.selectCount(new LambdaQueryWrapper<GiftCardCashCredential>()
                .eq(GiftCardCashCredential::getActivityId, activityId)
                .eq(GiftCardCashCredential::getDeleteFlag, false));
    }

    /**
     * 活动下未发放卡密数量（剩余库存）。
     *
     * @param activityId 活动主键
     * @param unissued   未发放状态
     * @return 卡密数量
     */
    public long countUnissuedByActivity(String activityId, String unissued) {
        return credentialMapper.selectCount(new LambdaQueryWrapper<GiftCardCashCredential>()
                .eq(GiftCardCashCredential::getActivityId, activityId)
                .eq(GiftCardCashCredential::getStatus, unissued)
                .eq(GiftCardCashCredential::getDeleteFlag, false));
    }

    /**
     * 活动下已导入发卡的卡密数量（按发卡批次号是否为空判断）。
     *
     * @param activityId 活动主键
     * @return 卡密数量
     */
    public long countIssuedByActivity(String activityId) {
        return credentialMapper.selectCount(new LambdaQueryWrapper<GiftCardCashCredential>()
                .eq(GiftCardCashCredential::getActivityId, activityId)
                .isNotNull(GiftCardCashCredential::getIssueBatchId)
                .eq(GiftCardCashCredential::getDeleteFlag, false));
    }

    /**
     * 按主键锁活动行（`FOR UPDATE`），串行化制卡/发卡/修改，防超发。
     *
     * <p>`FOR UPDATE` 是**必须的**：制卡会读当前已发数量再决定发多少，
     * 没有行锁并发下会超发。
     *
     * @param activityId 活动主键
     * @param notDeleted 未删除标记（false）
     * @return 活动（不存在时为 null）
     */
    public GiftCardCashActivity lockActivity(String activityId, boolean notDeleted) {
        return activityMapper.selectOne(new LambdaQueryWrapper<GiftCardCashActivity>()
                .eq(GiftCardCashActivity::getId, activityId)
                .eq(GiftCardCashActivity::getDeleteFlag, notDeleted)
                .last("FOR UPDATE"));
    }

    /**
     * 按卡密主键集合查凭证（批量核销用）。
     *
     * @param ids 卡密主键集合
     * @return 凭证列表
     */
    public java.util.List<GiftCardCashCredential> listCredentialsByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return java.util.List.of();
        }
        return credentialMapper.selectList(
                new LambdaQueryWrapper<GiftCardCashCredential>().in(GiftCardCashCredential::getId, ids));
    }

    /**
     * 按主键查提货卡（归属校验与幂等判断用），可选行锁。
     *
     * <p>**归属校验必须早于幂等返回**：先看卡是否属于当前会员，再看是否已兑换。
     * 顺序反了，别人就能通过猜卡 ID 拿到你的交易。
     *
     * @param credentialId 卡密主键
     * @param lock 是否加 `FOR UPDATE`
     * @return 卡密（不存在时为 null）
     */
    public GiftCardCashCredential findPickupCard(String credentialId, boolean lock) {
        LambdaQueryWrapper<GiftCardCashCredential> query = new LambdaQueryWrapper<GiftCardCashCredential>()
                .eq(GiftCardCashCredential::getId, credentialId)
                .eq(GiftCardCashCredential::getDeleteFlag, false);
        if (lock) {
            query.last("FOR UPDATE");
        }
        return credentialMapper.selectOne(query);
    }

    /**
     * 兑换提货卡（CAS）：只有「仍是 BOUND 且尚未绑定交易号」才能改成 REDEEMED。
     *
     * <p>返回 false 表示这张卡已被别人兑换（并发双击/多标签页），
     * 调用方必须抛错而不是继续创建交易——否则会重复下单。
     *
     * @param credentialId 卡密主键
     * @param fromStatus   允许兑换的当前状态
     * @param toStatus     兑换后的状态
     * @param tradeSn      绑定的交易号
     * @return true 表示本次抢到兑换权
     */
    public boolean markPickupRedeemed(String credentialId, String fromStatus, String toStatus, String tradeSn) {
        return credentialMapper.update(
                        null,
                        new LambdaUpdateWrapper<GiftCardCashCredential>()
                                .eq(GiftCardCashCredential::getId, credentialId)
                                .eq(GiftCardCashCredential::getStatus, fromStatus)
                                .isNull(GiftCardCashCredential::getPickupTradeSn)
                                .set(GiftCardCashCredential::getStatus, toStatus)
                                .set(GiftCardCashCredential::getPickupTradeSn, tradeSn))
                > 0;
    }
}
