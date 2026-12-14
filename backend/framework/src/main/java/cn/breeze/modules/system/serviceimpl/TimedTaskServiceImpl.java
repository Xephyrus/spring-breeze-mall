package cn.breeze.modules.system.serviceimpl;

import cn.breeze.modules.system.entity.dos.TimedTask;
import cn.breeze.modules.system.repository.TimedTaskRepository;
import cn.breeze.modules.system.service.TimedTaskService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 定时任务业务层实现。
 *
 * <p>不再继承 {@code ServiceImpl}：任务表是小字典表，读取与更新由 {@link TimedTaskRepository} 收口。
 *
 * @author Bulbasaur
 * @since 2026-10-29
 */
@Service
@RequiredArgsConstructor
public class TimedTaskServiceImpl implements TimedTaskService {

    private final TimedTaskRepository timedTaskRepository;

    @Override
    public List<TimedTask> list() {
        return timedTaskRepository.listAll();
    }

    @Override
    public TimedTask getById(String id) {
        return timedTaskRepository.findById(id).orElse(null);
    }

    @Override
    public boolean updateById(TimedTask timedTask) {
        return timedTaskRepository.updateById(timedTask);
    }
}
