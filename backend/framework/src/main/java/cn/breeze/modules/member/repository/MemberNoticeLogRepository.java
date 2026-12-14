package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.MemberNoticeLog;
import cn.breeze.modules.member.mapper.MemberNoticeLogMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 客户消息日志数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.member.repository.ClerkRepository}：
 * 数据访问只暴露「意图明确」的方法，不再通过 `IService` 把通用 CRUD 漏给业务层。
 *
 * @author Bulbasaur
 * @since 2026-12-12
 */
@Repository
@RequiredArgsConstructor
public class MemberNoticeLogRepository {

    private final MemberNoticeLogMapper memberNoticeLogMapper;

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 日志（不存在时为空）
     */
    public Optional<MemberNoticeLog> findById(String id) {
        return Optional.ofNullable(memberNoticeLogMapper.selectById(id));
    }

    /**
     * 查询全部日志（管理端只读列表，表规模可控）。
     *
     * @return 日志列表
     */
    public List<MemberNoticeLog> listAll() {
        return memberNoticeLogMapper.selectList(null);
    }

    /**
     * 分页查询。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    public IPage<MemberNoticeLog> page(IPage<MemberNoticeLog> page) {
        return memberNoticeLogMapper.selectPage(page, null);
    }

    /**
     * 新增或按主键更新。
     *
     * @param memberNoticeLog 日志实体
     * @return 是否成功
     */
    public boolean saveOrUpdate(MemberNoticeLog memberNoticeLog) {
        if (memberNoticeLog.getId() == null) {
            return memberNoticeLogMapper.insert(memberNoticeLog) > 0;
        }
        return memberNoticeLogMapper.updateById(memberNoticeLog) > 0;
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
        return memberNoticeLogMapper.deleteByIds(ids);
    }
}
