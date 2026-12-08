package cn.lili.modules.member.repository;

import cn.lili.modules.member.entity.dos.StoreRole;
import cn.lili.modules.member.mapper.StoreRoleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * StoreRole 数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class StoreRoleRepository {

    private final StoreRoleMapper storeRoleMapper;

    /**
     * 查店铺全部角色（店员详情回显权限用）。
     *
     * @param storeId 店铺 ID
     * @return 角色列表
     */
    public List<StoreRole> listByStoreId(String storeId) {
        return storeRoleMapper.selectList(new LambdaQueryWrapper<StoreRole>().eq(StoreRole::getStoreId, storeId));
    }
}
