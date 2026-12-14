package cn.breeze.modules.system.service;

import cn.breeze.modules.system.entity.dos.TimedTask;

/**
 * 定时任务业务层接口
 *
 * @author Bulbasaur
 * @since 2026-10-29
 */
public interface TimedTaskService {

    /**
     * 查询全部任务。
     *
     * @return 任务列表
     */
    java.util.List<TimedTask> list();

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 任务，不存在时返回 null
     */
    TimedTask getById(String id);

    /**
     * 按主键更新。
     *
     * @param timedTask 任务
     * @return 是否成功
     */
    boolean updateById(TimedTask timedTask);
}
