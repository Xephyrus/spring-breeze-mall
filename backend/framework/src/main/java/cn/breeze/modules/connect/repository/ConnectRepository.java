package cn.breeze.modules.connect.repository;

import cn.breeze.modules.connect.entity.Connect;
import cn.breeze.modules.connect.mapper.ConnectMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 第三方账号绑定数据访问。
 *
 * <p>绑定关系有两个唯一性维度：一个 openid 只能绑一个会员、一个会员只能绑一个 openid。
 * 两个查询分别对应这两个方向，方法名区分开，避免只查一侧就下结论。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class ConnectRepository {

    private final ConnectMapper connectMapper;

    /**
     * 按第三方标识查绑定（判断 openid 是否已被占用）。
     *
     * @param unionId   第三方唯一标识
     * @param unionType 绑定类型
     * @return 绑定（不存在时为空）
     */
    public Optional<Connect> findByUnionIdAndType(String unionId, String unionType) {
        return Optional.ofNullable(connectMapper.selectOne(new LambdaQueryWrapper<Connect>()
                .eq(Connect::getUnionId, unionId)
                .eq(Connect::getUnionType, unionType)
                .last("limit 1")));
    }

    /**
     * 按会员查绑定（判断该会员是否已绑过同类型账号）。
     *
     * @param userId    会员主键
     * @param unionType 绑定类型
     * @return 绑定（不存在时为空）
     */
    public Optional<Connect> findByUserIdAndType(String userId, String unionType) {
        return Optional.ofNullable(connectMapper.selectOne(new LambdaQueryWrapper<Connect>()
                .eq(Connect::getUserId, userId)
                .eq(Connect::getUnionType, unionType)
                .last("limit 1")));
    }
    /**
     * 按第三方标识 + 类型解绑（用户取消关注时清理）。
     *
     * @param unionId   第三方唯一标识
     * @param unionType 绑定类型
     * @return 影响行数
     */
    public int deleteByUnionIdAndType(String unionId, String unionType) {
        return connectMapper.delete(new LambdaQueryWrapper<Connect>()
                .eq(Connect::getUnionId, unionId)
                .eq(Connect::getUnionType, unionType));
    }

    /**
     * 按第三方标识 + 类型查绑定（多条时抛异常，与 {@code selectOne(wrapper)} 一致）。
     *
     * <p>与 `findByUnionIdAndType` 的区别：后者带 `limit 1`，用于「是否已被占用」的存在性判断；
     * 登录流程需要「唯一命中」的语义，出现重复绑定应当暴露而不是悄悄取第一条。
     *
     * @param unionId   第三方唯一标识
     * @param unionType 绑定类型
     * @return 绑定（不存在时为空）
     */
    public Optional<Connect> findOneByUnionIdAndType(String unionId, String unionType) {
        return Optional.ofNullable(connectMapper.selectOne(new LambdaQueryWrapper<Connect>()
                .eq(Connect::getUnionId, unionId)
                .eq(Connect::getUnionType, unionType)));
    }

    /**
     * 查某会员的全部绑定（绑定列表展示用）。
     *
     * @param userId 会员主键
     * @return 绑定列表
     */
    public java.util.List<Connect> listByUserId(String userId) {
        return connectMapper.selectList(new LambdaQueryWrapper<Connect>().eq(Connect::getUserId, userId));
    }

    /**
     * 按会员 + 类型解绑。
     *
     * @param userId    会员主键
     * @param unionType 绑定类型
     * @return 受影响行数
     */
    public int deleteByUserIdAndType(String userId, String unionType) {
        return connectMapper.delete(
                new LambdaQueryWrapper<Connect>().eq(Connect::getUserId, userId).eq(Connect::getUnionType, unionType));
    }

    /**
     * 新增绑定。
     *
     * @param connect 绑定
     * @return 是否成功
     */
    public boolean insert(Connect connect) {
        return connectMapper.insert(connect) > 0;
    }

    /**
     * 按主键更新绑定。
     *
     * @param connect 绑定
     * @return 是否成功
     */
    public boolean updateById(Connect connect) {
        return connectMapper.updateById(connect) > 0;
    }

    /**
     * 按主键删除绑定。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return connectMapper.deleteById(id) > 0;
    }

    /**
     * 批量查多个会员在某渠道的绑定（导出时一次性预加载 openid）。
     *
     * @param userIds   会员主键集合
     * @param unionType 绑定类型
     * @return 绑定列表
     */
    public java.util.List<Connect> listByUserIdsAndType(java.util.Collection<String> userIds, String unionType) {
        if (userIds == null || userIds.isEmpty()) {
            return java.util.List.of();
        }
        return connectMapper.selectList(new LambdaQueryWrapper<Connect>()
                .in(Connect::getUserId, userIds)
                .eq(Connect::getUnionType, unionType));
    }
}
