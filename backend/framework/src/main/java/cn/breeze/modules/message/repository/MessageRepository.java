package cn.breeze.modules.message.repository;

import cn.breeze.modules.message.entity.dos.Message;
import cn.breeze.modules.message.entity.vos.MessageVO;
import cn.breeze.modules.message.mapper.MessageMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 站内信消息数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-12
 */
@Repository
@RequiredArgsConstructor
public class MessageRepository {

    private final MessageMapper messageMapper;

    /**
     * 分页查询（条件由 {@link MessageVO#lambdaQueryWrapper()} 提供，收在本类内）。
     *
     * @param page  分页参数
     * @param query 查询条件
     * @return 分页结果
     */
    public IPage<Message> pageQuery(IPage<Message> page, MessageVO query) {
        return messageMapper.selectPage(page, query.lambdaQueryWrapper());
    }

    /**
     * 新增消息。
     *
     * @param message 消息
     * @return 是否成功
     */
    public boolean insert(Message message) {
        return messageMapper.insert(message) > 0;
    }

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 消息（不存在时为空）
     */
    public Optional<Message> findById(String id) {
        return Optional.ofNullable(messageMapper.selectById(id));
    }

    /**
     * 按主键删除。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return messageMapper.deleteById(id) > 0;
    }
}
