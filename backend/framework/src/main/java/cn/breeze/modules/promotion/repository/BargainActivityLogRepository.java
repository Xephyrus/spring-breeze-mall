package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.BargainActivityLog;
import cn.breeze.modules.promotion.mapper.BargainActivityLogMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 砍价活动参与记录数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class BargainActivityLogRepository {

    private final BargainActivityLogMapper bargainActivityLogMapper;

    /**
     * 查某会员在某砍价活动下的参与记录。
     *
     * @param activityId 活动 ID
     * @param memberId   会员 ID
     * @return 参与记录（不存在时为空）
     */
    public java.util.Optional<BargainActivityLog> findByActivityAndMember(String activityId, String memberId) {
        return java.util.Optional.ofNullable(bargainActivityLogMapper.selectOne(
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<BargainActivityLog>lambdaQuery()
                        .eq(BargainActivityLog::getBargainActivityId, activityId)
                        .eq(BargainActivityLog::getBargainMemberId, memberId)));
    }

    /**
     * 参与记录分页。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<BargainActivityLog> pageMatching(
            IPage<BargainActivityLog> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<BargainActivityLog> wrapper) {
        return bargainActivityLogMapper.selectPage(page, wrapper);
    }

    /**
     * 按条件统计参与记录数。
     *
     * @param wrapper 查询条件
     * @return 数量
     */
    public long countMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<BargainActivityLog> wrapper) {
        return bargainActivityLogMapper.selectCount(wrapper);
    }

    /**
     * 新增参与记录。
     *
     * @param log 记录
     * @return 是否成功
     */
    public boolean insert(BargainActivityLog log) {
        return bargainActivityLogMapper.insert(log) > 0;
    }
}
