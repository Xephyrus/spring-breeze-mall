package cn.breeze.modules.goods.serviceimpl;

import cn.breeze.modules.goods.entity.dos.StudioCommodity;
import cn.breeze.modules.goods.service.StudioCommodityService;
import org.springframework.stereotype.Service;

/**
 * 直播间-商品关联业务层实现
 *
 * @author Bulbasaur
 * @since 2021/5/17 3:20 下午
 */
@Service
@lombok.RequiredArgsConstructor
public class StudioCommodityServiceImpl implements StudioCommodityService {

    private final cn.breeze.modules.goods.repository.StudioCommodityRepository studioCommodityRepository;

    @Override
    public boolean save(StudioCommodity studioCommodity) {
        return studioCommodityRepository.insert(studioCommodity);
    }
}
