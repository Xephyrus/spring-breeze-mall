package cn.lili.modules.connect.repository;

import cn.lili.modules.connect.entity.Connect;
import cn.lili.modules.connect.mapper.ConnectMapper;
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
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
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
}
