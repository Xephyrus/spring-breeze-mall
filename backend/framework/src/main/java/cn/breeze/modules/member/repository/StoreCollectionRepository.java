package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.StoreCollection;
import cn.breeze.modules.member.mapper.StoreCollectionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * StoreCollection 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class StoreCollectionRepository {

    private final StoreCollectionMapper storeCollectionMapper;

    /**
     * 查会员对某店铺的关注记录。
     *
     * @param memberId 会员主键
     * @param storeId  店铺 ID
     * @return 关注记录（不存在时为空）
     */
    public Optional<StoreCollection> findByMemberAndStore(String memberId, String storeId) {
        return Optional.ofNullable(storeCollectionMapper.selectOne(
                new LambdaQueryWrapper<StoreCollection>()
                        .eq(StoreCollection::getMemberId, memberId)
                        .eq(StoreCollection::getStoreId, storeId),
                false));
    }

    /**
     * 取消关注。
     *
     * @param memberId 会员主键
     * @param storeId  店铺 ID
     * @return 影响行数
     */
    public int deleteByMemberAndStore(String memberId, String storeId) {
        return storeCollectionMapper.delete(new LambdaQueryWrapper<StoreCollection>()
                .eq(StoreCollection::getMemberId, memberId)
                .eq(StoreCollection::getStoreId, storeId));
    }

    /**
     * 我收藏的店铺分页（联表：收藏 + 店铺）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<cn.breeze.modules.member.entity.vo.StoreCollectionVO>
            pageCollectionVO(
                    com.baomidou.mybatisplus.core.metadata.IPage<cn.breeze.modules.member.entity.vo.StoreCollectionVO>
                            page,
                    com.baomidou.mybatisplus.core.conditions.Wrapper<
                                    cn.breeze.modules.member.entity.vo.StoreCollectionVO>
                            wrapper) {
        return storeCollectionMapper.storeCollectionVOList(page, wrapper);
    }

    /**
     * 新增收藏。
     *
     * @param storeCollection 收藏记录
     * @return 是否成功
     */
    public boolean insert(StoreCollection storeCollection) {
        return storeCollectionMapper.insert(storeCollection) > 0;
    }
}
