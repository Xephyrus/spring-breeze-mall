package cn.lili.modules.goods.serviceimpl;

import cn.lili.modules.goods.entity.dos.StudioCommodity;
import cn.lili.modules.goods.service.StudioCommodityService;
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

    private final cn.lili.modules.goods.repository.StudioCommodityRepository studioCommodityRepository;

    @Override
    public boolean save(StudioCommodity studioCommodity) {
        return studioCommodityRepository.insert(studioCommodity);
    }
}
