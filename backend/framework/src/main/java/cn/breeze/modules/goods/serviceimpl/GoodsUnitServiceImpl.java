package cn.breeze.modules.goods.serviceimpl;

import cn.breeze.modules.goods.entity.dos.GoodsUnit;
import cn.breeze.modules.goods.repository.GoodsUnitRepository;
import cn.breeze.modules.goods.service.GoodsUnitService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 计量单位业务层实现。
 *
 * <p>原来是 19 行空类：唯一作用是提供 {@code IService} 的通用 CRUD。
 * 现在只暴露单位真正需要的 6 个方法，数据访问走 {@link GoodsUnitRepository}。
 *
 * @author Bulbasaur
 * @since 2020/11/26 16:13
 */
@Service
@RequiredArgsConstructor
public class GoodsUnitServiceImpl implements GoodsUnitService {

    private final GoodsUnitRepository goodsUnitRepository;

    @Override
    public List<GoodsUnit> list() {
        return goodsUnitRepository.listAll();
    }

    @Override
    public IPage<GoodsUnit> page(IPage<GoodsUnit> page) {
        return goodsUnitRepository.page(page);
    }

    @Override
    public GoodsUnit getById(String id) {
        return goodsUnitRepository.findById(id).orElse(null);
    }

    @Override
    public boolean save(GoodsUnit goodsUnit) {
        return goodsUnitRepository.insert(goodsUnit);
    }

    @Override
    public boolean updateById(GoodsUnit goodsUnit) {
        return goodsUnitRepository.updateById(goodsUnit);
    }

    @Override
    public boolean removeByIds(List<String> ids) {
        return goodsUnitRepository.deleteByIds(ids) > 0;
    }
}
