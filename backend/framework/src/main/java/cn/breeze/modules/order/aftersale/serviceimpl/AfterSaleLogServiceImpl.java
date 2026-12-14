package cn.breeze.modules.order.aftersale.serviceimpl;

import cn.breeze.modules.order.aftersale.entity.dos.AfterSaleLog;
import cn.breeze.modules.order.aftersale.repository.AfterSaleLogRepository;
import cn.breeze.modules.order.aftersale.service.AfterSaleLogService;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 订单日志业务层实现
 *
 * @author Chopper
 * @since 2020/11/17 7:37 下午
 */
@Service
@lombok.RequiredArgsConstructor
public class AfterSaleLogServiceImpl implements AfterSaleLogService {

    private final AfterSaleLogRepository afterSaleLogRepository;

    @Override
    public boolean save(AfterSaleLog afterSaleLog) {
        return afterSaleLogRepository.insert(afterSaleLog);
    }

    @Override
    public List<AfterSaleLog> getAfterSaleLog(String sn) {
        return afterSaleLogRepository.listBySn(sn);
    }
}
