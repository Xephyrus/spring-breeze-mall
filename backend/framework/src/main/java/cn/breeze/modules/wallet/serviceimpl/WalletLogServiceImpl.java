package cn.breeze.modules.wallet.serviceimpl;

import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.order.trade.entity.vo.DepositQueryVO;
import cn.breeze.modules.wallet.entity.dos.WalletLog;
import cn.breeze.modules.wallet.repository.WalletRepository;
import cn.breeze.modules.wallet.service.WalletLogService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Date;
import org.springframework.stereotype.Service;

/**
 * 预存款日志业务层实现
 *
 * @author pikachu
 * @since 2020-02-25 14:10:16
 */
@Service
@lombok.RequiredArgsConstructor
public class WalletLogServiceImpl implements WalletLogService {

    private final WalletRepository walletRepository;

    @Override
    public boolean save(WalletLog walletLog) {
        return walletRepository.insertLog(walletLog);
    }

    @Override
    public IPage<WalletLog> depositLogPage(PageVO page, DepositQueryVO depositQueryVO) {
        Date start = null;
        Date end = null;
        if (!Strings.isEmpty(depositQueryVO.getStartDate()) && !Strings.isEmpty(depositQueryVO.getEndDate())) {
            start = cn.breeze.common.utils.DateUtil.parse(depositQueryVO.getStartDate());
            end = cn.breeze.common.utils.DateUtil.parse(depositQueryVO.getEndDate());
        }
        return walletRepository.pageWalletLogs(
                PageUtil.initPage(page), depositQueryVO.getMemberName(), depositQueryVO.getMemberId(), start, end);
    }

    @Override
    public IPage<WalletLog> memberWalletLogPage(String memberId, PageVO pageVO) {
        return walletRepository.pageWalletLogsByMember(PageUtil.initPage(pageVO), memberId);
    }
}
