package cn.breeze.modules.message.repository;

import cn.breeze.common.utils.StringUtils;
import cn.breeze.modules.message.entity.dos.MemberMessage;
import cn.breeze.modules.message.entity.vos.MemberMessageQueryVO;
import cn.breeze.modules.message.mapper.MemberMessageMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 客户接收消息数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}：查询条件在本类内组装。
 *
 * @author Bulbasaur
 * @since 2026-12-12
 */
@Repository
@RequiredArgsConstructor
public class MemberMessageRepository {

    private final MemberMessageMapper memberMessageMapper;

    /**
     * 多条件分页（消息 id / 标题 / 客户 id / 状态，按创建时间倒序）。
     *
     * @param page  分页参数
     * @param query 查询条件
     * @return 分页结果
     */
    public IPage<MemberMessage> pageQuery(IPage<MemberMessage> page, MemberMessageQueryVO query) {
        QueryWrapper<MemberMessage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(StringUtils.isNotEmpty(query.getMessageId()), "message_id", query.getMessageId());
        queryWrapper.like(StringUtils.isNotEmpty(query.getTitle()), "title", query.getTitle());
        queryWrapper.eq(StringUtils.isNotEmpty(query.getMemberId()), "member_id", query.getMemberId());
        queryWrapper.eq(StringUtils.isNotEmpty(query.getStatus()), "status", query.getStatus());
        queryWrapper.orderByDesc("create_time");
        return memberMessageMapper.selectPage(page, queryWrapper);
    }

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 消息（不存在时为空）
     */
    public Optional<MemberMessage> findById(String id) {
        return Optional.ofNullable(memberMessageMapper.selectById(id));
    }

    /**
     * 按主键更新。
     *
     * @param memberMessage 消息
     * @return 是否成功
     */
    public boolean updateById(MemberMessage memberMessage) {
        return memberMessageMapper.updateById(memberMessage) > 0;
    }

    /**
     * 按主键删除。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return memberMessageMapper.deleteById(id) > 0;
    }

    /**
     * 批量保存。
     *
     * @param messages 消息列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<MemberMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (MemberMessage message : messages) {
            inserted += memberMessageMapper.insert(message);
        }
        return inserted == messages.size();
    }
}
