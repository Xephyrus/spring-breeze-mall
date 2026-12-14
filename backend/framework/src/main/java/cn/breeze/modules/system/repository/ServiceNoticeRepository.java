package cn.breeze.modules.system.repository;

import cn.breeze.modules.system.entity.dos.ServiceNotice;
import cn.breeze.modules.system.mapper.ServiceNoticeMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 服务订阅消息数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-12
 */
@Repository
@RequiredArgsConstructor
public class ServiceNoticeRepository {

    private final ServiceNoticeMapper serviceNoticeMapper;

    /**
     * 分页查询。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<ServiceNotice> page(IPage<ServiceNotice> page, Wrapper<ServiceNotice> wrapper) {
        return serviceNoticeMapper.selectPage(page, wrapper);
    }

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 记录（不存在时为空）
     */
    public Optional<ServiceNotice> findById(String id) {
        return Optional.ofNullable(serviceNoticeMapper.selectById(id));
    }

    /**
     * 新增或按主键更新。
     *
     * @param serviceNotice 记录
     * @return 是否成功
     */
    public boolean saveOrUpdate(ServiceNotice serviceNotice) {
        if (serviceNotice.getId() == null) {
            return serviceNoticeMapper.insert(serviceNotice) > 0;
        }
        return serviceNoticeMapper.updateById(serviceNotice) > 0;
    }

    /**
     * 按主键集合批量删除。
     *
     * @param ids 主键集合
     * @return 删除行数
     */
    public int deleteByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return serviceNoticeMapper.deleteByIds(ids);
    }
}
