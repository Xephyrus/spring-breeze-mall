package cn.lili.modules.store.repository;

import cn.lili.modules.store.entity.dos.StoreAddress;
import cn.lili.modules.store.mapper.StoreAddressMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 店铺地址（自提点）数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class StoreAddressRepository {

    private final StoreAddressMapper storeAddressMapper;

    /**
     * 店铺地址分页。
     *
     * @param page    分页参数
     * @param storeId 店铺主键
     * @return 分页结果
     */
    public IPage<StoreAddress> pageByStoreId(IPage<StoreAddress> page, String storeId) {
        return storeAddressMapper.selectPage(
                page, new LambdaQueryWrapper<StoreAddress>().eq(StoreAddress::getStoreId, storeId));
    }
}
