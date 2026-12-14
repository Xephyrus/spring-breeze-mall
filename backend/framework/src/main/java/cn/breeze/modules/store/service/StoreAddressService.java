package cn.breeze.modules.store.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.store.entity.dos.StoreAddress;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 店铺地址（自提点）详细业务层
 *
 * @author Bulbasaur
 * @since 2020-03-07 09:24:33
 */
public interface StoreAddressService {

    /**
     * 获取当前商家的自提点列表
     *
     * @param pageVo 分页
     * @return 自提点列表
     */
    /**
     * 按主键查询自提点（下单时校验自提地址用）。
     *
     * @param id 主键
     * @return 自提点，不存在时返回 null
     */
    StoreAddress getById(String id);

    /**
     * 新增自提点（控制器直接落库用）。
     *
     * @param storeAddress 自提点
     * @return 是否成功
     */
    boolean save(StoreAddress storeAddress);

    /**
     * 按主键更新自提点（控制器直接落库用）。
     *
     * @param storeAddress 自提点
     * @return 是否成功
     */
    boolean updateById(StoreAddress storeAddress);

    /**
     * 按主键删除自提点（控制器直接落库用）。
     *
     * @param id 主键
     * @return 是否成功
     */
    boolean removeById(String id);

    IPage<StoreAddress> getStoreAddress(String storeId, PageVO pageVo);

    /**
     * 添加商家自提点
     *
     * @param storeAddress 自提点
     * @return 自提点
     */
    StoreAddress addStoreAddress(String storeId, StoreAddress storeAddress);

    /**
     * 修改商家自提点
     *
     * @param storeAddress 自提点
     * @return 自提点
     */
    StoreAddress editStoreAddress(String storeId, StoreAddress storeAddress);

    /**
     * 删除商家自提点
     *
     * @param id 自提点ID
     * @return 操作状态
     */
    Boolean removeStoreAddress(String id);
}
