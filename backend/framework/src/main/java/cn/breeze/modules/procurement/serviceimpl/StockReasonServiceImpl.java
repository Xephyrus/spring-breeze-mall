package cn.breeze.modules.procurement.serviceimpl;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.procurement.entity.dos.StockReason;
import cn.breeze.modules.procurement.repository.StockReasonRepository;
import cn.breeze.modules.procurement.service.StockReasonService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 出入库原因业务实现
 * 提供出入库原因的分页查询、增删改能力
 * @author Bulbasaur
 * @since 2025-12-18
 */
@Service
@RequiredArgsConstructor
public class StockReasonServiceImpl implements StockReasonService {

    @Override
    public boolean save(StockReason stockReason) {
        return stockReasonRepository.insert(stockReason);
    }

    @Override
    public boolean updateById(StockReason stockReason) {
        return stockReasonRepository.updateById(stockReason);
    }

    @Override
    public boolean removeById(String id) {
        return stockReasonRepository.deleteById(id);
    }

    private final StockReasonRepository stockReasonRepository;

    @Override
    public IPage<StockReason> page(String reason, String category, Page<StockReason> page) {
        return stockReasonRepository.pageByCondition(page, reason, category);
    }

    @Override
    public IPage<StockReason> page(String reason, String category, PageVO pageVO) {
        Page<StockReason> page = new Page<>(pageVO.getPageNumber(), pageVO.getPageSize());
        return this.page(reason, category, page);
    }
}
