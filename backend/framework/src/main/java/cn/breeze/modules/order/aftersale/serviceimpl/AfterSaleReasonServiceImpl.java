package cn.breeze.modules.order.aftersale.serviceimpl;

import cn.breeze.common.sensitive.SensitiveFilterScene;
import cn.breeze.common.sensitive.SensitiveWordsHelper;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.order.aftersale.entity.dos.AfterSaleReason;
import cn.breeze.modules.order.aftersale.repository.AfterSaleReasonRepository;
import cn.breeze.modules.order.aftersale.service.AfterSaleReasonService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 售后原因业务层实现
 *
 * @author Chopper
 * @since 2020/11/17 7:38 下午
 */
@Service
@lombok.RequiredArgsConstructor
public class AfterSaleReasonServiceImpl implements AfterSaleReasonService {

    private final AfterSaleReasonRepository afterSaleReasonRepository;

    @Override
    public AfterSaleReason getById(String id) {
        return afterSaleReasonRepository.findById(id).orElse(null);
    }

    @Override
    public boolean removeById(String id) {
        return afterSaleReasonRepository.deleteById(id);
    }

    @Override
    public boolean save(AfterSaleReason entity) {
        // 过滤售后原因敏感词
        entity.setReason(SensitiveWordsHelper.filter(SensitiveFilterScene.REASON, entity.getReason()));
        return afterSaleReasonRepository.insert(entity);
    }

    @Override
    public List<AfterSaleReason> afterSaleReasonList(String serviceType) {
        return afterSaleReasonRepository.listByServiceType(serviceType);
    }

    @Override
    public IPage<AfterSaleReason> pageByServiceType(PageVO pageVO, String serviceType) {
        return afterSaleReasonRepository.pageByServiceType(PageUtil.initPage(pageVO), serviceType);
    }

    @Override
    public AfterSaleReason editAfterSaleReason(AfterSaleReason afterSaleReason) {
        // 过滤售后原因敏感词
        afterSaleReason.setReason(
                SensitiveWordsHelper.filter(SensitiveFilterScene.REASON, afterSaleReason.getReason()));
        afterSaleReasonRepository.updateReason(
                afterSaleReason.getId(), afterSaleReason.getReason(), afterSaleReason.getServiceType());
        return afterSaleReason;
    }
}
