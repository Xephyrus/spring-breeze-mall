package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.BargainActivity;
import cn.breeze.modules.promotion.mapper.BargainActivityMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 砍价活动数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-14
 */
@Repository
@RequiredArgsConstructor
public class BargainActivityRepository {

    private final BargainActivityMapper bargainActivityMapper;

    /**
     * 按条件统计活动数（同商品同时间段重名校验）。
     *
     * @param wrapper 查询条件
     * @return 数量
     */
    public long countMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<BargainActivity> wrapper) {
        return bargainActivityMapper.selectCount(wrapper);
    }

    /**
     * 按条件查单条活动。
     *
     * @param wrapper 查询条件
     * @return 活动（不存在时为空）
     */
    public Optional<BargainActivity> findOneMatching(
            com.baomidou.mybatisplus.core.conditions.Wrapper<BargainActivity> wrapper) {
        return Optional.ofNullable(bargainActivityMapper.selectOne(wrapper));
    }

    /**
     * 活动分页。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<BargainActivity> pageMatching(
            IPage<BargainActivity> page, com.baomidou.mybatisplus.core.conditions.Wrapper<BargainActivity> wrapper) {
        return bargainActivityMapper.selectPage(page, wrapper);
    }

    /**
     * 按主键查询活动。
     *
     * @param id 主键
     * @return 活动（不存在时为空）
     */
    public Optional<BargainActivity> findById(String id) {
        return Optional.ofNullable(bargainActivityMapper.selectById(id));
    }

    /**
     * 新增活动。
     *
     * @param activity 活动
     * @return 是否成功
     */
    public boolean insert(BargainActivity activity) {
        return bargainActivityMapper.insert(activity) > 0;
    }

    /**
     * 按主键更新活动。
     *
     * @param activity 活动
     * @return 是否成功
     */
    public boolean updateById(BargainActivity activity) {
        return bargainActivityMapper.updateById(activity) > 0;
    }

    /**
     * 结束砍价活动（置为 END）。
     *
     * @param activityId 活动 ID
     * @return 是否成功
     */
    public boolean endBargainActivity(String activityId) {
        return bargainActivityMapper.update(
                        null,
                        Wrappers.<BargainActivity>lambdaUpdate()
                                .eq(BargainActivity::getId, activityId)
                                .set(
                                        BargainActivity::getStatus,
                                        cn.breeze.modules.promotion.entity.enums.BargainStatusEnum.END.name()))
                > 0;
    }
}
