package cn.breeze.modules.store.repository;

import cn.breeze.modules.store.entity.dos.StoreAddress;
import cn.breeze.modules.store.mapper.StoreAddressMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 店铺地址（自提点）数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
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
    /**
     * 新增自提点。
     *
     * @param storeAddress 自提点
     * @return 是否成功
     */
    public boolean insert(StoreAddress storeAddress) {
        return storeAddressMapper.insert(storeAddress) > 0;
    }

    /**
     * 按主键查询自提点。
     *
     * @param id 主键
     * @return 自提点（不存在时为空）
     */
    public java.util.Optional<StoreAddress> findById(String id) {
        return java.util.Optional.ofNullable(storeAddressMapper.selectById(id));
    }

    /**
     * 按主键更新自提点。
     *
     * @param storeAddress 自提点
     * @return 是否成功
     */
    public boolean updateById(StoreAddress storeAddress) {
        return storeAddressMapper.updateById(storeAddress) > 0;
    }

    /**
     * 按主键删除自提点。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return storeAddressMapper.deleteById(id) > 0;
    }

    public IPage<StoreAddress> pageByStoreId(IPage<StoreAddress> page, String storeId) {
        return storeAddressMapper.selectPage(
                page, new LambdaQueryWrapper<StoreAddress>().eq(StoreAddress::getStoreId, storeId));
    }
}
