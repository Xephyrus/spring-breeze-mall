package cn.breeze.modules.procurement.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.procurement.entity.dos.InventoryCount;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 盘点单业务接口
 * 定义盘点单创建与分页查询
 * @author Bulbasaur
 * @since 2025-12-18
 */
public interface InventoryCountService {

    /**
     * 按主键查询盘点单。
     *
     * @param id 主键
     * @return 盘点单，不存在时返回 null
     */
    InventoryCount getById(String id);
    /**
     * 创建盘点单
     * @return 新建的盘点单
     */
    InventoryCount create();
    /**
     * 盘点单分页查询
     * @param pageVO 分页参数
     * @return 盘点单分页数据
     */
    IPage<InventoryCount> page(PageVO pageVO);
}
