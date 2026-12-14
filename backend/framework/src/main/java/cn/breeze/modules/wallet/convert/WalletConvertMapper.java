package cn.breeze.modules.wallet.convert;

import cn.breeze.modules.wallet.entity.dos.Recharge;
import cn.breeze.modules.wallet.entity.dos.WalletLog;
import cn.breeze.modules.wallet.entity.vo.RechargeVO;
import cn.breeze.modules.wallet.entity.vo.WalletLogVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 钱包域转换。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface WalletConvertMapper {

    /** 静态实例 */
    WalletConvertMapper INSTANCE = Mappers.getMapper(WalletConvertMapper.class);

    /**
     * 充值记录 → 视图。
     *
     * @param recharge 充值记录
     * @return 充值视图
     */
    RechargeVO toRechargeVO(Recharge recharge);
    /**
     * 钱包流水 → 视图。
     *
     * @param log 流水
     * @return 视图
     */
    WalletLogVO toWalletLogVO(WalletLog log);
}
