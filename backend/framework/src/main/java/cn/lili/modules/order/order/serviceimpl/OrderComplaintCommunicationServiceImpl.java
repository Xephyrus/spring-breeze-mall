package cn.lili.modules.order.order.serviceimpl;

import cn.lili.common.vo.PageVO;
import cn.lili.modules.order.convert.OrderConvertMapper;
import cn.lili.modules.order.order.entity.dos.OrderComplaintCommunication;
import cn.lili.modules.order.order.entity.vo.OrderComplaintCommunicationSearchParams;
import cn.lili.modules.order.order.entity.vo.OrderComplaintCommunicationVO;
import cn.lili.modules.order.order.service.OrderComplaintCommunicationService;
import cn.lili.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.stereotype.Service;

/**
 * 交易投诉通信业务层实现
 *
 * @author paulG
 * @since 2020/12/5
 **/
@Service
@lombok.RequiredArgsConstructor
public class OrderComplaintCommunicationServiceImpl implements OrderComplaintCommunicationService {

    private final cn.lili.modules.order.order.repository.OrderComplaintCommunicationRepository
            orderComplaintCommunicationRepository;

    @Override
    public java.util.List<OrderComplaintCommunication> listByComplaintId(String complaintId) {
        return orderComplaintCommunicationRepository.listByComplaintId(complaintId);
    }

    @Override
    public boolean addCommunication(OrderComplaintCommunicationVO communicationVO) {
        return orderComplaintCommunicationRepository.insert(
                OrderConvertMapper.INSTANCE.toComplaintCommunication(communicationVO));
    }

    @Override
    public IPage<OrderComplaintCommunication> getCommunication(
            OrderComplaintCommunicationSearchParams searchParams, PageVO pageVO) {
        return orderComplaintCommunicationRepository.pageMatching(
                PageUtil.initPage(pageVO), searchParams.lambdaQueryWrapper());
    }
}
