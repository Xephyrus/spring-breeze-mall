package cn.lili.modules.order.aftersale.serviceimpl;

import cn.lili.modules.order.aftersale.entity.dos.AfterSaleLog;
import cn.lili.modules.order.aftersale.mapper.AfterSaleLogMapper;
import cn.lili.modules.order.aftersale.repository.AfterSaleLogRepository;
import cn.lili.modules.order.aftersale.service.AfterSaleLogService;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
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
public class AfterSaleLogServiceImpl extends ServiceImpl<AfterSaleLogMapper, AfterSaleLog>
        implements AfterSaleLogService {

    private final AfterSaleLogRepository afterSaleLogRepository;

    @Override
    public List<AfterSaleLog> getAfterSaleLog(String sn) {
        return afterSaleLogRepository.listBySn(sn);
    }
}
