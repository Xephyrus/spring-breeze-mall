package cn.breeze.modules.goods.service;

import cn.breeze.modules.goods.entity.dos.GoodsUnit;

/**
 * 商品计量单位业务层
 *
 * @author Bulbasaur
 * @since 2020/11/26 16:12
 */
public interface GoodsUnitService {

    /**
     * 查询全部单位。
     *
     * @return 单位列表
     */
    java.util.List<GoodsUnit> list();

    /**
     * 分页查询单位。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    com.baomidou.mybatisplus.core.metadata.IPage<GoodsUnit> page(
            com.baomidou.mybatisplus.core.metadata.IPage<GoodsUnit> page);

    /**
     * 按主键查询单位。
     *
     * @param id 主键
     * @return 单位，不存在时返回 null
     */
    GoodsUnit getById(String id);

    /**
     * 新增单位。
     *
     * @param goodsUnit 单位
     * @return 是否成功
     */
    boolean save(GoodsUnit goodsUnit);

    /**
     * 按主键更新单位。
     *
     * @param goodsUnit 单位
     * @return 是否成功
     */
    boolean updateById(GoodsUnit goodsUnit);

    /**
     * 按主键集合批量删除单位。
     *
     * @param ids 主键集合
     * @return 是否成功
     */
    boolean removeByIds(java.util.List<String> ids);
}
