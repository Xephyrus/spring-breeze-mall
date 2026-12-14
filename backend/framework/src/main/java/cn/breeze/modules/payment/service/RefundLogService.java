package cn.breeze.modules.payment.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.payment.entity.RefundLog;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 退款日志 业务层
 *
 * @author Chopper
 * @since 2020-12-19 09:25
 */
public interface RefundLogService {

    /**
     * 新增退款日志。
     *
     * @param refundLog 日志
     * @return 是否成功
     */
    boolean save(RefundLog refundLog);

    /**
     * 新增或按主键更新退款日志。
     *
     * @param refundLog 日志
     * @return 是否成功
     */
    boolean saveOrUpdate(RefundLog refundLog);

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 日志，不存在时返回 null
     */
    RefundLog getById(String id);

    /**
     * 按条件计数。
     *
     * @param entity   查询条件载体
     * @param searchVO 时间等搜索条件
     * @return 数量
     */
    long count(RefundLog entity, SearchVO searchVO);
    /**
     * 根据售后sn查询退款日志
     * @param sn
     * @return
     */
    RefundLog queryByAfterSaleSn(String sn);

    /**
     * 退款日志分页查询
     *
     * @param entity 查询参数
     * @param searchVO 查询条件
     * @param pageVO 分页参数
     * @return 分页结果
     */
    IPage<RefundLog> getByPage(RefundLog entity, SearchVO searchVO, PageVO pageVO);
}
