package cn.breeze.modules.order.aftersale.repository;

import cn.breeze.modules.order.aftersale.entity.dos.AfterSaleLog;
import cn.breeze.modules.order.aftersale.mapper.AfterSaleLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 售后操作日志数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class AfterSaleLogRepository {

    private final AfterSaleLogMapper afterSaleLogMapper;

    /**
     * 查某售后单的操作轨迹。
     *
     * @param sn 售后单号
     * @return 日志列表
     */
    /**
     * 新增售后日志。
     *
     * @param afterSaleLog 日志
     * @return 是否成功
     */
    public boolean insert(AfterSaleLog afterSaleLog) {
        return afterSaleLogMapper.insert(afterSaleLog) > 0;
    }

    public List<AfterSaleLog> listBySn(String sn) {
        return afterSaleLogMapper.selectList(new LambdaQueryWrapper<AfterSaleLog>().eq(AfterSaleLog::getSn, sn));
    }
}
