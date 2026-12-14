package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.FootPrint;
import cn.breeze.modules.member.mapper.FootprintMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * FootPrint 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class FootprintRepository {

    private final FootprintMapper footprintMapper;

    /**
     * 查会员对某商品的足迹记录（保留多条时的原顺序）。
     *
     * @param memberId 会员主键
     * @param goodsId  商品 ID
     * @return 足迹列表
     */
    public List<FootPrint> listByMemberAndGoods(String memberId, String goodsId) {
        return footprintMapper.selectList(new LambdaQueryWrapper<FootPrint>()
                .eq(FootPrint::getMemberId, memberId)
                .eq(FootPrint::getGoodsId, goodsId));
    }

    /**
     * 清空会员的全部足迹。
     *
     * @param memberId 会员主键
     * @return 影响行数
     */
    public int deleteByMemberId(String memberId) {
        return footprintMapper.delete(new LambdaQueryWrapper<FootPrint>().eq(FootPrint::getMemberId, memberId));
    }

    /**
     * 按商品批量删除会员足迹。
     *
     * @param memberId 会员主键
     * @param goodsIds 商品 ID 集合
     * @return 影响行数
     */
    public int deleteByMemberIdAndGoodsIds(String memberId, Collection<String> goodsIds) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return 0;
        }
        return footprintMapper.delete(new LambdaQueryWrapper<FootPrint>()
                .eq(FootPrint::getMemberId, memberId)
                .in(FootPrint::getGoodsId, goodsIds));
    }

    /**
     * 统计会员未删除的足迹数。
     *
     * @param memberId 会员主键
     * @return 足迹数
     */
    public long countByMemberId(String memberId) {
        return footprintMapper.selectCount(new LambdaQueryWrapper<FootPrint>()
                .eq(FootPrint::getMemberId, memberId)
                .eq(FootPrint::getDeleteFlag, false));
    }
    /**
     * 按店铺 + 会员查足迹（店铺端看某会员在本店的浏览记录）。
     *
     * @param storeId  店铺主键
     * @param memberId 会员主键
     * @return 足迹列表
     */
    public List<FootPrint> listByStoreAndMember(String storeId, String memberId) {
        return footprintMapper.selectList(new LambdaQueryWrapper<FootPrint>()
                .eq(FootPrint::getStoreId, storeId)
                .eq(FootPrint::getMemberId, memberId));
    }

    /**
     * 按主键删除足迹。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return footprintMapper.deleteById(id) > 0;
    }

    /**
     * 新增足迹。
     *
     * @param footPrint 足迹
     * @return 是否成功
     */
    public boolean insert(FootPrint footPrint) {
        return footprintMapper.insert(footPrint) > 0;
    }

    /**
     * 删除某会员超出保留条数的旧足迹。
     *
     * @param memberId 会员 ID
     */
    public void deleteOverflow(String memberId) {
        footprintMapper.deleteLastFootPrint(memberId);
    }

    /**
     * 按条件查询足迹。
     *
     * @param wrapper 查询条件
     * @return 足迹列表
     */
    public List<FootPrint> listMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<FootPrint> wrapper) {
        return footprintMapper.selectList(wrapper);
    }
}
