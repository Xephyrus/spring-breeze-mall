package cn.breeze.modules.store.serviceimpl;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.store.entity.dos.StoreAddress;
import cn.breeze.modules.store.repository.StoreAddressRepository;
import cn.breeze.modules.store.service.StoreAddressService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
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
public class StoreAddressServiceImpl implements StoreAddressService {

    private final StoreAddressRepository storeAddressRepository;

    @Override
    public IPage<StoreAddress> getStoreAddress(String storeId, PageVO pageVo) {
        // 获取当前登录商家账号
        return storeAddressRepository.pageByStoreId(PageUtil.initPage(pageVo), storeId);
    }

    @Override
    public StoreAddress getById(String id) {
        return storeAddressRepository.findById(id).orElse(null);
    }

    @Override
    public boolean save(StoreAddress storeAddress) {
        return storeAddressRepository.insert(storeAddress);
    }

    @Override
    public boolean updateById(StoreAddress storeAddress) {
        return storeAddressRepository.updateById(storeAddress);
    }

    @Override
    public boolean removeById(String id) {
        return storeAddressRepository.deleteById(id);
    }

    @Override
    public StoreAddress addStoreAddress(String storeId, StoreAddress storeAddress) {
        // 获取当前登录商家账号
        storeAddress.setStoreId(storeId);
        // 添加自提点
        storeAddressRepository.insert(storeAddress);
        return storeAddress;
    }

    @Override
    public StoreAddress editStoreAddress(String storeId, StoreAddress storeAddress) {
        // 获取当前登录商家账号
        storeAddress.setStoreId(storeId);
        // 添加自提点
        storeAddressRepository.updateById(storeAddress);
        return storeAddress;
    }

    @Override
    public Boolean removeStoreAddress(String id) {
        return storeAddressRepository.deleteById(id);
    }
}
