package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.MemberEvaluation;
import cn.breeze.modules.member.entity.vo.MemberEvaluationListVO;
import cn.breeze.modules.member.entity.vo.StoreRatingVO;
import cn.breeze.modules.member.mapper.MemberEvaluationMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Date;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 会员商品评价数据访问。
 *
 * <p>评价的写操作几乎都是「按主键改一个标记」：审核状态、置顶、软删除、商家回复。
 * 唯一有耦合的是置顶——同一商品只能有一条置顶，所以先清同商品其他置顶再设当前。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class MemberEvaluationRepository {

    private final MemberEvaluationMapper memberEvaluationMapper;

    /**
     * 改审核状态。
     *
     * @param id     评价主键
     * @param status 目标状态
     * @return 影响行数
     */
    public int updateStatus(String id, String status) {
        return memberEvaluationMapper.update(
                null,
                new LambdaUpdateWrapper<MemberEvaluation>()
                        .eq(MemberEvaluation::getId, id)
                        .set(MemberEvaluation::getStatus, status));
    }

    /**
     * 设置/取消单条置顶。
     *
     * @param id  评价主键
     * @param top 是否置顶
     * @return 影响行数
     */
    public int updateTop(String id, boolean top) {
        return memberEvaluationMapper.update(
                null,
                new LambdaUpdateWrapper<MemberEvaluation>()
                        .eq(MemberEvaluation::getId, id)
                        .set(MemberEvaluation::getTop, top));
    }

    /**
     * 清掉同商品下其他评价的置顶标记（保证「一个商品一条置顶」）。
     *
     * @param goodsId   商品 ID
     * @param excludeId 需要保留的评价主键
     * @return 影响行数
     */
    public int clearTopForGoods(String goodsId, String excludeId) {
        return memberEvaluationMapper.update(
                null,
                new LambdaUpdateWrapper<MemberEvaluation>()
                        .eq(MemberEvaluation::getGoodsId, goodsId)
                        .eq(MemberEvaluation::getDeleteFlag, false)
                        .ne(MemberEvaluation::getId, excludeId)
                        .set(MemberEvaluation::getTop, false));
    }

    /**
     * 软删除评价。
     *
     * @param id 评价主键
     * @return 影响行数
     */
    public int softDelete(String id) {
        return memberEvaluationMapper.update(
                null,
                new LambdaUpdateWrapper<MemberEvaluation>()
                        .set(MemberEvaluation::getDeleteFlag, true)
                        .eq(MemberEvaluation::getId, id));
    }

    /**
     * 商家回复：标记已回复并写入回复内容；有回复图时同时写回复图字段。
     *
     * @param id         评价主键
     * @param reply      回复内容
     * @param replyImage 回复图地址，空表示不带图
     * @return 影响行数
     */
    public int reply(String id, String reply, String replyImage) {
        boolean hasImage = replyImage != null && !replyImage.isBlank();
        return memberEvaluationMapper.update(
                null,
                new LambdaUpdateWrapper<MemberEvaluation>()
                        .eq(MemberEvaluation::getId, id)
                        .set(MemberEvaluation::isReplyStatus, true)
                        .set(MemberEvaluation::getReply, reply)
                        .set(hasImage, MemberEvaluation::getHaveReplyImage, true)
                        .set(hasImage, MemberEvaluation::getReplyImage, replyImage));
    }

    /**
     * 统计某商品下「带图且已通过审核」的评价数。
     *
     * @param goodsId 商品 ID
     * @return 评价数
     */
    public long countWithImageByGoods(String goodsId) {
        return memberEvaluationMapper.selectCount(new LambdaQueryWrapper<MemberEvaluation>()
                .eq(MemberEvaluation::getHaveImage, true)
                .eq(MemberEvaluation::getStatus, "OPEN")
                .eq(MemberEvaluation::getGoodsId, goodsId));
    }

    /**
     * 统计指定时间之后新增的评价数（今日评价）。
     *
     * @param since 起始时间
     * @return 评价数
     */
    public long countSince(Date since) {
        return memberEvaluationMapper.selectCount(
                new LambdaQueryWrapper<MemberEvaluation>().ge(MemberEvaluation::getCreateTime, since));
    }

    /**
     * 统计待回复评价数；{@code storeId} 非空时限定店铺（店铺端只看自己的）。
     *
     * @param storeId 店铺 ID，null 表示平台端看全部
     * @return 待回复数
     */
    public long countWaitReply(String storeId) {
        return memberEvaluationMapper.selectCount(new LambdaQueryWrapper<MemberEvaluation>()
                .eq(storeId != null, MemberEvaluation::getStoreId, storeId)
                .eq(MemberEvaluation::isReplyStatus, false));
    }

    /**
     * 按时间区间统计各等级评价数量（自定义 SQL 聚合）。
     *
     * @param startDate 起始时间
     * @param endDate   结束时间
     * @return 聚合行，含 grade 与 num
     */
    public List<Map<String, Object>> countByGradeBetween(Date startDate, Date endDate) {
        return memberEvaluationMapper.memberEvaluationNum(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<MemberEvaluation>()
                        .between("create_time", startDate, endDate));
    }

    /**
     * 取店铺评分视图（自定义 SQL 聚合）。
     *
     * @param storeId 店铺 ID
     * @param status  评价状态
     * @return 店铺评分
     */
    public StoreRatingVO getStoreRating(String storeId, String status) {
        return memberEvaluationMapper.getStoreRatingVO(new LambdaQueryWrapper<MemberEvaluation>()
                .eq(MemberEvaluation::getStoreId, storeId)
                .eq(MemberEvaluation::getStatus, status));
    }

    /**
     * 店铺改名后同步更新评价里的店铺名称。
     *
     * @param storeId   店铺 ID
     * @param storeName 新店铺名
     * @return 受影响行数
     */
    public int renameStore(String storeId, String storeName) {
        return memberEvaluationMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<MemberEvaluation>lambdaUpdate()
                        .eq(MemberEvaluation::getStoreId, storeId)
                        .set(MemberEvaluation::getStoreName, storeName));
    }

    /**
     * 评价分页（条件由查询参数提供）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<MemberEvaluation> pageMatching(
            com.baomidou.mybatisplus.core.metadata.IPage<MemberEvaluation> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<MemberEvaluation> wrapper) {
        return memberEvaluationMapper.selectPage(page, wrapper);
    }

    /**
     * 商品评价分页（联表会员信息）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<MemberEvaluationListVO> pageEvaluationVO(
            com.baomidou.mybatisplus.core.metadata.IPage<MemberEvaluationListVO> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<MemberEvaluation> wrapper) {
        // Mapper 的 Wrapper 泛型参数是 IPage 的实体类型，这里显式转一下
        @SuppressWarnings("unchecked")
        com.baomidou.mybatisplus.core.conditions.Wrapper<cn.breeze.modules.member.entity.vo.MemberEvaluationListVO>
                typedWrapper = (com.baomidou.mybatisplus.core.conditions.Wrapper<
                                cn.breeze.modules.member.entity.vo.MemberEvaluationListVO>)
                        (com.baomidou.mybatisplus.core.conditions.Wrapper<?>) wrapper;
        return memberEvaluationMapper.getMemberEvaluationList(page, typedWrapper);
    }

    /**
     * 按商品统计各星级评价数。
     *
     * @param goodsId 商品 ID
     * @return 统计结果
     */
    public java.util.List<java.util.Map<String, Object>> countByGrade(String goodsId) {
        return memberEvaluationMapper.getEvaluationNumber(goodsId);
    }

    /**
     * 按条件统计评价数。
     *
     * @param wrapper 查询条件
     * @return 数量
     */
    public long countMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<MemberEvaluation> wrapper) {
        return memberEvaluationMapper.selectCount(wrapper);
    }

    /**
     * 新增评价。
     *
     * @param evaluation 评价
     * @return 是否成功
     */
    public boolean insert(MemberEvaluation evaluation) {
        return memberEvaluationMapper.insert(evaluation) > 0;
    }

    /**
     * 按主键查询评价。
     *
     * @param id 主键
     * @return 评价（不存在时为空）
     */
    public java.util.Optional<MemberEvaluation> findById(String id) {
        return java.util.Optional.ofNullable(memberEvaluationMapper.selectById(id));
    }
}
