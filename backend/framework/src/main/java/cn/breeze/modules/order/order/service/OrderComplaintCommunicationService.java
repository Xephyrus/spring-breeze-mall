package cn.breeze.modules.order.order.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.order.order.entity.dos.OrderComplaintCommunication;
import cn.breeze.modules.order.order.entity.vo.OrderComplaintCommunicationSearchParams;
import cn.breeze.modules.order.order.entity.vo.OrderComplaintCommunicationVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 订单投诉通信业务层
 *
 * @author paulG
 * @since 2020/12/5
 **/
public interface OrderComplaintCommunicationService {

    /**
     * 查某投诉下的全部沟通记录。
     *
     * @param complaintId 投诉 ID
     * @return 沟通记录列表
     */
    java.util.List<OrderComplaintCommunication> listByComplaintId(String complaintId);

    /**
     * 添加订单投诉通信
     *
     * @param communicationVO 投诉通信VO
     * @return 状态
     */
    boolean addCommunication(OrderComplaintCommunicationVO communicationVO);

    /**
     * 获取通信记录
     *
     * @param searchParams 参数
     * @param pageVO       分页
     * @return
     */
    IPage<OrderComplaintCommunication> getCommunication(
            OrderComplaintCommunicationSearchParams searchParams, PageVO pageVO);
}
