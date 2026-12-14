package cn.breeze.modules.system.repository;

import cn.breeze.modules.system.entity.dos.TimedTask;
import cn.breeze.modules.system.mapper.TimedTaskMapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 定时任务数据访问。
 *
 * <p>任务表是小字典表（个数有限），全量查询是刻意的。
 *
 * @author Bulbasaur
 * @since 2026-12-12
 */
@Repository
@RequiredArgsConstructor
public class TimedTaskRepository {

    private final TimedTaskMapper timedTaskMapper;

    /**
     * 查询全部任务。
     *
     * @return 任务列表
     */
    public List<TimedTask> listAll() {
        return timedTaskMapper.selectList(null);
    }

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 任务（不存在时为空）
     */
    public Optional<TimedTask> findById(String id) {
        return Optional.ofNullable(timedTaskMapper.selectById(id));
    }

    /**
     * 按主键更新。
     *
     * @param timedTask 任务
     * @return 是否成功
     */
    public boolean updateById(TimedTask timedTask) {
        return timedTaskMapper.updateById(timedTask) > 0;
    }
}
