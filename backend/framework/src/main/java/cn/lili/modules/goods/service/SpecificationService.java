package cn.lili.modules.goods.service;

import cn.lili.modules.goods.entity.dos.Specification;
import cn.lili.modules.goods.entity.dto.SpecificationDTO;
import cn.lili.modules.goods.entity.dto.SpecificationSearchDTO;
import cn.lili.modules.goods.entity.vo.SpecificationVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 商品规格业务层
 *
 * @author Bulbasaur
 * @since 2020-02-23 9:14:33
 */
public interface SpecificationService extends IService<Specification> {

    /**
     * 按规格名称模糊分页查询，返回时一并带上规格值与关联分类
     *
     * @param specificationSearchDTO 规格名称及分页条件
     * @return 规格分页
     */
    IPage<SpecificationVO> page(SpecificationSearchDTO specificationSearchDTO);

    /**
     * 查询规格详情
     *
     * @param id 规格ID
     * @return 规格详情，不存在时返回 null
     */
    SpecificationVO detail(String id);

    /**
     * 新增规格及其规格值、类目关联
     *
     * @param specificationDTO 规格信息
     * @return 是否新增成功
     */
    boolean save(SpecificationDTO specificationDTO);

    /**
     * 编辑规格：规格值整体重建，类目关联非空时重建
     *
     * @param specificationDTO 规格信息
     * @return 是否编辑成功
     */
    boolean update(SpecificationDTO specificationDTO);

    /**
     * 删除规格及其规格值、类目关联
     *
     * @param id 规格ID
     * @return 是否删除成功
     */
    boolean remove(String id);
}
