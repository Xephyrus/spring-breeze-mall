package cn.breeze.modules.procurement.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.SnowFlake;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.repository.GoodsSkuRepository;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.procurement.entity.dos.InventoryCount;
import cn.breeze.modules.procurement.entity.dos.InventoryCountItem;
import cn.breeze.modules.procurement.repository.InventoryCountRepository;
import cn.breeze.modules.procurement.service.InventoryCountService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 盘点单业务实现
 * 生成盘点单并快照SKU库存，提供分页查询
 * @author Bulbasaur
 * @since 2025-12-18
 */
@Service
@RequiredArgsConstructor
public class InventoryCountServiceImpl implements InventoryCountService {

    private final GoodsSkuService goodsSkuService;

    private final InventoryCountRepository inventoryCountRepository;

    private final GoodsSkuRepository goodsSkuRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InventoryCount create() {
        AuthUser user = UserContext.getCurrentUser();
        if (user == null || Strings.isEmpty(user.getStoreId())) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        InventoryCount count = new InventoryCount();
        count.setSn(SnowFlake.createStr("IC"));
        count.setStoreId(user.getStoreId());
        count.setMakerId(user.getClerkId());
        count.setMakerName(user.getUsername());
        count.setCountTime(new Date());
        inventoryCountRepository.insert(count);

        List<GoodsSku> skus = goodsSkuRepository.listByStoreId(user.getStoreId());
        List<InventoryCountItem> items = new ArrayList<>();
        for (GoodsSku sku : skus) {
            InventoryCountItem item = new InventoryCountItem();
            item.setCountId(count.getId());
            item.setGoodsId(sku.getGoodsId());
            item.setSkuId(sku.getId());
            item.setGoodsName(sku.getGoodsName());
            item.setSkuName(sku.getSimpleSpecs());
            item.setMarketEnable(sku.getMarketEnable());
            Integer stock = goodsSkuService.getStock(sku.getId());
            item.setQuantity(stock == null ? 0 : stock);
            items.add(item);
        }
        // 明细批量写入统一走 Repository（同时校验插入行数，避免静默少写）
        inventoryCountRepository.saveItems(items);
        count.setItemTotal(items.size());
        inventoryCountRepository.updateById(count);
        return count;
    }

    @Override
    public InventoryCount getById(String id) {
        return inventoryCountRepository.findById(id).orElse(null);
    }

    @Override
    public IPage<InventoryCount> page(PageVO pageVO) {
        AuthUser user = UserContext.getCurrentUser();
        return inventoryCountRepository.pageByStore(PageUtil.initPage(pageVO), user == null ? null : user.getStoreId());
    }
}
