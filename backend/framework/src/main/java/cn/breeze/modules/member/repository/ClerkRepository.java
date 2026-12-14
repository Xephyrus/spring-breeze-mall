package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.Clerk;
import cn.breeze.modules.member.entity.vo.ClerkVO;
import cn.breeze.modules.member.mapper.ClerkMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Clerk 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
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

    /**
     * 批量新增店员。
     *
     * @param clerks 店员列表
     * @return 是否全部成功
     */
    public boolean saveBatch(java.util.List<Clerk> clerks) {
        if (clerks == null || clerks.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (Clerk clerk : clerks) {
            inserted += clerkMapper.insert(clerk);
        }
        return inserted == clerks.size();
    }

    /**
     * 店员分页（联表视图：店员 + 会员 + 部门）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<ClerkVO> pageClerkVO(
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<?> page,
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ClerkVO> wrapper) {
        return clerkMapper.selectClerkPage(page, wrapper);
    }

    /**
     * 按主键查询店员。
     *
     * @param id 主键
     * @return 店员（不存在时为空）
     */
    public java.util.Optional<Clerk> findById(String id) {
        return java.util.Optional.ofNullable(clerkMapper.selectById(id));
    }

    /**
     * 按主键更新店员。
     *
     * @param clerk 店员
     * @return 是否成功
     */
    public boolean updateById(Clerk clerk) {
        return clerkMapper.updateById(clerk) > 0;
    }

    /**
     * 新增店员。
     *
     * @param clerk 店员
     * @return 是否成功
     */
    public boolean insert(Clerk clerk) {
        return clerkMapper.insert(clerk) > 0;
    }

    /**
     * 按主键集合批量删除店员。
     *
     * @param ids 主键集合
     * @return 删除行数
     */
    public int deleteByIds(java.util.Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return clerkMapper.deleteByIds(ids);
    }
}
