package cn.breeze.modules.order.trade.serviceimpl;

import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.order.trade.entity.dos.OrderLog;
import cn.breeze.modules.order.trade.service.OrderLogService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 订单日志业务层实现
 *
 * @author Chopper
 * @since 2020-02-25 14:10:16
 */
@Service
@lombok.RequiredArgsConstructor
public class OrderLogServiceImpl implements OrderLogService {

    private final cn.breeze.modules.order.trade.repository.OrderLogRepository orderLogRepository;

    @Override
    public OrderLog getById(String id) {
        return orderLogRepository.findById(id).orElse(null);
    }

    @Override
    public boolean save(OrderLog orderLog) {
        return orderLogRepository.insert(orderLog);
    }

    @Override
    public boolean saveBatch(java.util.List<OrderLog> orderLogs) {
        return orderLogRepository.saveBatch(orderLogs);
    }

    @Override
    public List<OrderLog> getOrderLog(String orderSn) {
        LambdaQueryWrapper<OrderLog> lambdaQueryWrapper = Wrappers.lambdaQuery();
        lambdaQueryWrapper.eq(OrderLog::getOrderSn, orderSn);
        return orderLogRepository.listMatching(lambdaQueryWrapper);
    }

    @Override
    public IPage<OrderLog> getByPage(OrderLog entity, SearchVO searchVO, PageVO pageVO) {
        return orderLogRepository.pageMatching(PageUtil.initPage(pageVO), PageUtil.initWrapper(entity, searchVO));
    }
}
