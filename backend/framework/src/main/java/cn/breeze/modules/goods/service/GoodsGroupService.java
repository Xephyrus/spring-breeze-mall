/**
 * 作者：mike
 * 日期：2026-03-30
 */
package cn.breeze.modules.goods.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.goods.entity.dos.GoodsGroup;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 商品分组业务服务接口（Service）。
 * <p>
 * 继承 {@link IService}，提供 {@link GoodsGroup} 的通用 CRUD 能力。
 * </p>
 *
 * @author mike
 * @date 2026-03-30
 */
public interface GoodsGroupService {

    /**
     * 查询全部分组。
     *
     * @return 分组列表
     */
    java.util.List<GoodsGroup> list();

    /**
     * 按主键查询分组。
     *
     * @param id 主键
     * @return 分组，不存在时返回 null
     */
    GoodsGroup getById(String id);

    /**
     * 新增分组。
     *
     * @param goodsGroup 分组
     * @return 是否成功
     */
    boolean save(GoodsGroup goodsGroup);

    /**
     * 按主键更新分组。
     *
     * @param goodsGroup 分组
     * @return 是否成功
     */
    boolean updateById(GoodsGroup goodsGroup);

    /**
     * 按主键删除分组。
     *
     * @param id 主键
     * @return 是否成功
     */
    boolean removeById(String id);

    /**
     * 管理端分页查询商品分组。
     *
     * @param pageVO 分页参数
     * @return 商品分组分页数据
     */
    IPage<GoodsGroup> getByPage(PageVO pageVO);
}
