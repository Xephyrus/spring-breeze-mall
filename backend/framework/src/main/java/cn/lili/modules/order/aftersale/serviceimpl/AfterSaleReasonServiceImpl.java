package cn.lili.modules.order.aftersale.serviceimpl;

import cn.lili.common.sensitive.SensitiveFilterScene;
import cn.lili.common.sensitive.SensitiveWordsHelper;
import cn.lili.common.vo.PageVO;
import cn.lili.modules.order.aftersale.entity.dos.AfterSaleReason;
import cn.lili.modules.order.aftersale.mapper.AfterSaleReasonMapper;
import cn.lili.modules.order.aftersale.repository.AfterSaleReasonRepository;
import cn.lili.modules.order.aftersale.service.AfterSaleReasonService;
import cn.lili.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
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
public class AfterSaleReasonServiceImpl extends ServiceImpl<AfterSaleReasonMapper, AfterSaleReason>
        implements AfterSaleReasonService {

    private final AfterSaleReasonRepository afterSaleReasonRepository;

    @Override
    public boolean save(AfterSaleReason entity) {
        // 过滤售后原因敏感词
        entity.setReason(SensitiveWordsHelper.filter(SensitiveFilterScene.REASON, entity.getReason()));
        return super.save(entity);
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
