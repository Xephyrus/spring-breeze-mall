package cn.breeze.modules.procurement.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.procurement.entity.dos.StockReason;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 出入库原因业务接口
 * 定义分页查询等业务能力
 * @author Bulbasaur
 * @since 2025-12-18
 */
public interface StockReasonService {

    /**
     * 新增原因。
     *
     * @param stockReason 原因
     * @return 是否成功
     */
    boolean save(StockReason stockReason);

    /**
     * 按主键更新。
     *
     * @param stockReason 原因
     * @return 是否成功
     */
    boolean updateById(StockReason stockReason);

    /**
     * 按主键删除。
     *
     * @param id 主键
     * @return 是否成功
     */
    boolean removeById(String id);

    /**
     * 分页查询出入库原因
     * @param reason 原因关键词
     * @param category 类别
     * @param page 分页参数
     * @return 出入库原因分页数据
     */
    IPage<StockReason> page(String reason, String category, Page<StockReason> page);

    /**
     * 分页查询出入库原因。
     *
     * @param reason   原因关键词
     * @param category 类别
     * @param pageVO   分页参数
     * @return 出入库原因分页数据
     */
    IPage<StockReason> page(String reason, String category, PageVO pageVO);
}
