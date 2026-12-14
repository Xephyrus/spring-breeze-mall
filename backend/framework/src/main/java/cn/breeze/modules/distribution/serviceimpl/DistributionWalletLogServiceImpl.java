package cn.breeze.modules.distribution.serviceimpl;

import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.distribution.entity.dos.DistributionWalletLog;
import cn.breeze.modules.distribution.service.DistributionWalletLogService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.stereotype.Service;

/**
 * 分销钱包流水服务实现
 *
 * @author Bulbasaur
 * @since 2026-07-28
 */
@Service
@lombok.RequiredArgsConstructor
public class DistributionWalletLogServiceImpl implements DistributionWalletLogService {

    private final cn.breeze.modules.distribution.repository.DistributionWalletLogRepository
            distributionWalletLogRepository;

    /**
     * 分页查询分销员钱包流水。
     *
     * @param distributionId 分销员ID
     * @param bizType        业务类型
     * @param bizSn          业务单号
     * @param page           分页参数
     * @return 流水分页
     */
    @Override
    public IPage<DistributionWalletLog> pageByDistribution(
            String distributionId, String bizType, String bizSn, PageVO page) {
        LambdaQueryWrapper<DistributionWalletLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Strings.isNotEmpty(distributionId), DistributionWalletLog::getDistributionId, distributionId);
        wrapper.eq(Strings.isNotEmpty(bizType), DistributionWalletLog::getBizType, bizType);
        wrapper.eq(Strings.isNotEmpty(bizSn), DistributionWalletLog::getBizSn, bizSn);
        wrapper.orderByDesc(DistributionWalletLog::getCreateTime);
        return distributionWalletLogRepository.pageMatching(PageUtil.initPage(page), wrapper);
    }
}
