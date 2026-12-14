package cn.breeze.modules.message.repository;

import cn.breeze.common.utils.Strings;
import cn.breeze.modules.message.entity.dos.StoreMessage;
import cn.breeze.modules.message.entity.vos.StoreMessageQueryVO;
import cn.breeze.modules.message.mapper.StoreMessageMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 店铺接收消息数据访问。
 *
 * <p>分页走 mapper 自定义 SQL（{@code queryByParams}），所以 Wrapper 在这里组装后传下去。
 *
 * @author Bulbasaur
 * @since 2026-12-12
 */
@Repository
@RequiredArgsConstructor
public class StoreMessageRepository {

    private final StoreMessageMapper storeMessageMapper;

    /**
     * 多条件分页（消息 id / 商家 id / 状态，按状态排序）。
     *
     * @param page  分页参数
     * @param query 查询条件
     * @return 分页结果
     */
    public IPage<StoreMessage> pageQuery(IPage<StoreMessage> page, StoreMessageQueryVO query) {
        QueryWrapper<StoreMessage> queryWrapper = new QueryWrapper<>();
        if (Strings.isNotEmpty(query.getMessageId())) {
            queryWrapper.eq("message_id", query.getMessageId());
        }
        if (Strings.isNotEmpty(query.getStoreId())) {
            queryWrapper.eq("store_id", query.getStoreId());
        }
        if (query.getStatus() != null) {
            queryWrapper.eq("status", query.getStatus());
        }
        queryWrapper.orderByDesc("status");
        return storeMessageMapper.queryByParams(page, queryWrapper);
    }

    /**
     * 店铺改名后同步消息里的店铺名称（与 {@code StoreChangeEvent} 的其它数据源保持同一语义）。
     *
     * @param storeId   店铺 ID
     * @param storeName 新店铺名
     * @return 受影响行数
     */
    public int renameStore(String storeId, String storeName) {
        return storeMessageMapper.update(
                null,
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<StoreMessage>()
                        .eq("store_id", storeId)
                        .set("store_name", storeName));
    }

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 消息（不存在时为空）
     */
    public Optional<StoreMessage> findById(String id) {
        return Optional.ofNullable(storeMessageMapper.selectById(id));
    }

    /**
     * 按主键更新。
     *
     * @param storeMessage 消息
     * @return 是否成功
     */
    public boolean updateById(StoreMessage storeMessage) {
        return storeMessageMapper.updateById(storeMessage) > 0;
    }

    /**
     * 按主键删除。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return storeMessageMapper.deleteById(id) > 0;
    }

    /**
     * 批量保存。
     *
     * @param messages 消息列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<StoreMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (StoreMessage message : messages) {
            inserted += storeMessageMapper.insert(message);
        }
        return inserted == messages.size();
    }
}
