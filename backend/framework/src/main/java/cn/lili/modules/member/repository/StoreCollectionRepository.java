package cn.lili.modules.member.repository;

import cn.lili.modules.member.entity.dos.StoreCollection;
import cn.lili.modules.member.mapper.StoreCollectionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * StoreCollection 数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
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
}
