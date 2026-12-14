package cn.breeze.modules.wallet.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.order.trade.entity.vo.DepositQueryVO;
import cn.breeze.modules.wallet.entity.dos.WalletLog;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 钱包变动日志业务层
 *
 * @author pikachu
 * @since 2020-02-25 14:10:16
 */
public interface WalletLogService {

    /**
     * 写入一条预存款流水。
     *
     * @param walletLog 流水
     * @return 是否成功
     */
    boolean save(WalletLog walletLog);

    /**
     * 预存款充值日志记录
     *
     * @param page           分页数据
     * @param depositQueryVO 查询条件
     * @return 日志记录分页列表
     */
    IPage<WalletLog> depositLogPage(PageVO page, DepositQueryVO depositQueryVO);

    /**
     * 分页获取客户预存款变动日志
     *
     * @param memberId 客户ID
     * @param pageVO 分页参数
     * @return 日志分页
     */
    IPage<WalletLog> memberWalletLogPage(String memberId, PageVO pageVO);
}
