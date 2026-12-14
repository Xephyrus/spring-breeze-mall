package cn.breeze.modules.order.aftersale.service;

import cn.breeze.modules.order.aftersale.entity.dos.AfterSaleLog;
import java.util.List;

/**
 * 订单日志业务层
 *
 * @author Chopper
 * @since 2020/11/17 7:37 下午
 */
public interface AfterSaleLogService {

    /**
     * 记录一条售后日志。
     *
     * @param afterSaleLog 日志
     * @return 是否成功
     */
    boolean save(AfterSaleLog afterSaleLog);

    /**
     * 获取售后日志
     *
     * @param sn 售后编号
     * @return 售后日志列表
     */
    List<AfterSaleLog> getAfterSaleLog(String sn);
}
