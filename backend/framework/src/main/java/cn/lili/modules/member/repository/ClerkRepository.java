package cn.lili.modules.member.repository;

import cn.lili.modules.member.entity.dos.Clerk;
import cn.lili.modules.member.mapper.ClerkMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Clerk 数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class ClerkRepository {

    private final ClerkMapper clerkMapper;

    /**
     * 按会员主键查店员（一个会员在一个店铺内对应一个店员记录）。
     *
     * @param memberId 会员主键
     * @return 店员（不存在时为空）
     */
    public Optional<Clerk> findByMemberId(String memberId) {
        return Optional.ofNullable(
                clerkMapper.selectOne(new LambdaQueryWrapper<Clerk>().eq(Clerk::getMemberId, memberId)));
    }

    /**
     * 按主键集合 + 店铺查店员，用于「批量操作前确认都属于本店」。
     *
     * @param ids     店员主键集合
     * @param storeId 店铺 ID
     * @return 店员列表（数量少于入参说明有越权项）
     */
    public List<Clerk> listByIdsAndStore(Collection<String> ids, String storeId) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return clerkMapper.selectList(
                new LambdaQueryWrapper<Clerk>().eq(Clerk::getStoreId, storeId).in(Clerk::getId, ids));
    }
    /**
     * 查店铺的全部店员（关店时清理登录态用）。
     *
     * @param storeId 店铺主键
     * @return 店员列表
     */
    public List<Clerk> listByStoreId(String storeId) {
        return clerkMapper.selectList(new LambdaQueryWrapper<Clerk>().eq(Clerk::getStoreId, storeId));
    }

    /**
     * 清空所有店主身份的店员记录（重建店员前先清，避免重复导入）。
     *
     * @return 影响行数
     */
    public int deleteShopkeepers() {
        return clerkMapper.delete(new LambdaQueryWrapper<Clerk>().eq(Clerk::getShopkeeper, true));
    }
}
