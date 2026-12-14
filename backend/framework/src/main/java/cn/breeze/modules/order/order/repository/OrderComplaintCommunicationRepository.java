package cn.breeze.modules.order.order.repository;

import cn.breeze.modules.order.order.entity.dos.OrderComplaintCommunication;
import cn.breeze.modules.order.order.mapper.OrderComplainCommunicationMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 交易投诉沟通记录数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class OrderComplaintCommunicationRepository {

    private final OrderComplainCommunicationMapper orderComplainCommunicationMapper;

    /**
     * 查某投诉下的全部沟通记录。
     *
     * @param complaintId 投诉 ID
     * @return 沟通记录列表
     */
    public java.util.List<OrderComplaintCommunication> listByComplaintId(String complaintId) {
        return orderComplainCommunicationMapper.selectList(
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<OrderComplaintCommunication>lambdaQuery()
                        .eq(OrderComplaintCommunication::getComplainId, complaintId));
    }

    /**
     * 新增沟通记录。
     *
     * @param communication 沟通记录
     * @return 是否成功
     */
    public boolean insert(OrderComplaintCommunication communication) {
        return orderComplainCommunicationMapper.insert(communication) > 0;
    }

    /**
     * 沟通记录分页。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<OrderComplaintCommunication> pageMatching(
            IPage<OrderComplaintCommunication> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<OrderComplaintCommunication> wrapper) {
        return orderComplainCommunicationMapper.selectPage(page, wrapper);
    }
}
