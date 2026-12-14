package cn.breeze.modules.payment.serviceimpl;

import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.payment.entity.RefundLog;
import cn.breeze.modules.payment.repository.RefundLogRepository;
import cn.breeze.modules.payment.service.RefundLogService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.stereotype.Service;

/**
 * 退款日志 业务实现
 *
 * @author Chopper
 * @since 2020-12-19 09:25
 */
@Service
@lombok.RequiredArgsConstructor
public class RefundLogServiceImpl implements RefundLogService {

    private final RefundLogRepository refundLogRepository;

    @Override
    public boolean save(RefundLog refundLog) {
        return refundLogRepository.insert(refundLog);
    }

    @Override
    public boolean saveOrUpdate(RefundLog refundLog) {
        return refundLogRepository.saveOrUpdate(refundLog);
    }

    @Override
    public RefundLog getById(String id) {
        return refundLogRepository.findById(id).orElse(null);
    }

    @Override
    public long count(RefundLog entity, SearchVO searchVO) {
        return refundLogRepository.countMatching(entity);
    }

    @Override
    public RefundLog queryByAfterSaleSn(String sn) {
        return refundLogRepository.findByAfterSaleNo(sn).orElse(null);
    }

    @Override
    public IPage<RefundLog> getByPage(RefundLog entity, SearchVO searchVO, PageVO pageVO) {
        return refundLogRepository.pageMatching(PageUtil.initPage(pageVO), entity);
    }
}
