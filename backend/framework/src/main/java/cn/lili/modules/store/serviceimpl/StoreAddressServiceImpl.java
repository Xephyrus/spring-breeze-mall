package cn.lili.modules.store.serviceimpl;

import cn.lili.common.vo.PageVO;
import cn.lili.modules.store.entity.dos.StoreAddress;
import cn.lili.modules.store.mapper.StoreAddressMapper;
import cn.lili.modules.store.repository.StoreAddressRepository;
import cn.lili.modules.store.service.StoreAddressService;
import cn.lili.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 店铺地址（自提点）业务层实现
 *
 * @author Bulbasaur
 * @since 2020/11/22 16:00
 */
@Service
@RequiredArgsConstructor
public class StoreAddressServiceImpl extends ServiceImpl<StoreAddressMapper, StoreAddress>
        implements StoreAddressService {

    private final StoreAddressRepository storeAddressRepository;

    @Override
    public IPage<StoreAddress> getStoreAddress(String storeId, PageVO pageVo) {
        // 获取当前登录商家账号
        return storeAddressRepository.pageByStoreId(PageUtil.initPage(pageVo), storeId);
    }

    @Override
    public StoreAddress addStoreAddress(String storeId, StoreAddress storeAddress) {
        // 获取当前登录商家账号
        storeAddress.setStoreId(storeId);
        // 添加自提点
        this.save(storeAddress);
        return storeAddress;
    }

    @Override
    public StoreAddress editStoreAddress(String storeId, StoreAddress storeAddress) {
        // 获取当前登录商家账号
        storeAddress.setStoreId(storeId);
        // 添加自提点
        this.updateById(storeAddress);
        return storeAddress;
    }

    @Override
    public Boolean removeStoreAddress(String id) {
        return this.removeById(id);
    }
}
