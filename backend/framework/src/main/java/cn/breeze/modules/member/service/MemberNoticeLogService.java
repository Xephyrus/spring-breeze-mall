package cn.breeze.modules.member.service;

import cn.breeze.modules.member.entity.dos.MemberNoticeLog;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;

/**
 * 客户消息业务层
 *
 * @author Chopper
 * @since 2020/11/17 3:44 下午
 */
public interface MemberNoticeLogService {

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 日志，不存在时返回 null
     */
    MemberNoticeLog getById(String id);

    /**
     * 查询全部日志。
     *
     * @return 日志列表
     */
    List<MemberNoticeLog> list();

    /**
     * 分页查询。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    IPage<MemberNoticeLog> page(IPage<MemberNoticeLog> page);

    /**
     * 新增或更新。
     *
     * @param memberNoticeLog 日志实体
     * @return 是否成功
     */
    boolean saveOrUpdate(MemberNoticeLog memberNoticeLog);

    /**
     * 批量删除。
     *
     * @param ids 主键集合
     * @return 是否成功
     */
    boolean removeByIds(Collection<String> ids);
}
