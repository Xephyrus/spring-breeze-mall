package cn.lili.modules.statistics.serviceimpl;

import cn.lili.common.security.context.UserContext;
import cn.lili.common.security.enums.UserEnums;
import cn.lili.common.utils.Strings;
import cn.lili.modules.statistics.mapper.BillStatisticsMapper;
import cn.lili.modules.statistics.service.BillStatisticsService;
import cn.lili.modules.store.entity.dos.Bill;
import cn.lili.modules.store.entity.enums.BillStatusEnum;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import java.util.Objects;
import org.springframework.stereotype.Service;

/**
 * 结算单统计
 *
 * @author Chopper
 * @since 2020/11/17 4:28 下午
 */
@Service
public class BillStatisticsServiceImpl extends ServiceImpl<BillStatisticsMapper, Bill>
        implements BillStatisticsService {

    @Override
    public long billNum(BillStatusEnum billStatusEnum) {
        LambdaUpdateWrapper<Bill> lambdaUpdateWrapper = Wrappers.lambdaUpdate();
        lambdaUpdateWrapper.eq(Bill::getBillStatus, billStatusEnum.name());
        lambdaUpdateWrapper.eq(
                Strings.equals(
                        Objects.requireNonNull(UserContext.getCurrentUser())
                                .getRole()
                                .name(),
                        UserEnums.STORE.name()),
                Bill::getStoreId,
                UserContext.getCurrentUser().getStoreId());
        return this.count(lambdaUpdateWrapper);
    }
}
