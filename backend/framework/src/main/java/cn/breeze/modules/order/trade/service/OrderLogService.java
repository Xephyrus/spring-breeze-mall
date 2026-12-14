package cn.breeze.modules.order.trade.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.order.trade.entity.dos.OrderLog;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

/**
 * 订单日志业务层
 *
 * @author Chopper
 * @since 2020-02-25 14:10:16
 */
public interface OrderLogService {

    /**
     * 记录一条订单日志。
     *
     * @param orderLog 日志
     * @return 是否成功
     */
    boolean save(OrderLog orderLog);

    /**
     * 按主键查询订单日志。
     *
     * @param id 主键
     * @return 日志，不存在时返回 null
     */
    OrderLog getById(String id);

    /**
     * 批量记录订单日志。
     *
     * @param orderLogs 日志列表
     * @return 是否全部成功
     */
    boolean saveBatch(java.util.List<OrderLog> orderLogs);

    /**
     * 根据订单编号获取订单日志列表
     * @param orderSn 订单编号
     * @return 订单日志列表
     */
    List<OrderLog> getOrderLog(String orderSn);

    /**
     * 订单日志分页查询
     *
     * @param entity 查询参数
     * @param searchVO 查询条件
     * @param pageVO 分页参数
     * @return 分页结果
     */
    IPage<OrderLog> getByPage(OrderLog entity, SearchVO searchVO, PageVO pageVO);
}
