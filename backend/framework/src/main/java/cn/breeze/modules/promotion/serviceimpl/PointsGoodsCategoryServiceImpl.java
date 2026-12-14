package cn.breeze.modules.promotion.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dos.PointsGoodsCategory;
import cn.breeze.modules.promotion.entity.vos.PointsGoodsCategoryVO;
import cn.breeze.modules.promotion.service.PointsGoodsCategoryService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 积分商品分类业务层实现
 *
 * @author paulG
 * @since 2020/8/21
 **/
@Slf4j
@Service
@lombok.RequiredArgsConstructor
public class PointsGoodsCategoryServiceImpl implements PointsGoodsCategoryService {

    private final cn.breeze.modules.promotion.repository.PointsGoodsCategoryRepository pointsGoodsCategoryRepository;

    /**
     * 添加积分商品分类
     *
     * @param pointsGoodsCategory 积分商品分类信息
     * @return 是否添加成功
     */
    @Override
    public boolean addCategory(PointsGoodsCategoryVO pointsGoodsCategory) {
        this.checkNameDuplicate(pointsGoodsCategory.getName(), null);
        return pointsGoodsCategoryRepository.insert(
                PromotionConvertMapper.INSTANCE.toPointsGoodsCategory(pointsGoodsCategory));
    }

    /**
     * 更新积分商品分类
     *
     * @param pointsGoodsCategory 积分商品分类信息
     * @return 是否更新成功
     */
    @Override
    public boolean updateCategory(PointsGoodsCategoryVO pointsGoodsCategory) {
        this.checkExist(pointsGoodsCategory.getId());
        this.checkNameDuplicate(pointsGoodsCategory.getName(), pointsGoodsCategory.getId());
        return pointsGoodsCategoryRepository.updateById(
                PromotionConvertMapper.INSTANCE.toPointsGoodsCategory(pointsGoodsCategory));
    }

    /**
     * 删除积分商品类型
     *
     * @param id 积分商品分类id
     * @return 是否删除成功
     */
    @Override
    public boolean deleteCategory(String id) {
        return pointsGoodsCategoryRepository.deleteById(id);
    }

    /**
     * 分页获取积分商品类型
     *
     * @param name 类型名称
     * @param page 分页参数
     * @return 积分商品类型分页数据
     */
    @Override
    public IPage<PointsGoodsCategoryVO> getCategoryByPage(String name, PageVO page) {
        LambdaQueryWrapper<PointsGoodsCategory> queryWrapper = new LambdaQueryWrapper<>();
        if (Strings.isNotEmpty(name)) {
            queryWrapper.like(PointsGoodsCategory::getName, name);
        }
        page.setOrder("ASC");
        page.setSort("sort_order");
        return pointsGoodsCategoryRepository
                .pageMatching(PageUtil.initPage(page), queryWrapper)
                .convert(PromotionConvertMapper.INSTANCE::toPointsGoodsCategoryVO);
    }

    /**
     * 获取积分商品类型详情
     *
     * @param id 积分商品类型id
     * @return 积分商品类型详情
     */
    @Override
    public PointsGoodsCategoryVO getCategoryDetail(String id) {
        return PromotionConvertMapper.INSTANCE.toPointsGoodsCategoryVO(this.checkExist(id));
    }

    private void checkNameDuplicate(String name, String id) {
        LambdaQueryWrapper<PointsGoodsCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PointsGoodsCategory::getName, name);
        if (id != null) {
            queryWrapper.ne(PointsGoodsCategory::getId, id);
        }
        if (pointsGoodsCategoryRepository.existsMatching(queryWrapper)) {
            log.error("当前积分商品分类名称" + name + "已存在！");
            throw new ServiceException(ResultCode.POINT_GOODS_CATEGORY_EXIST);
        }
    }

    /**
     * 根据ID检查积分商品分类是否存在，如存在则范围积分商品分类
     *
     * @param id 积分商品分类ID
     * @return 积分商品分类
     */
    private PointsGoodsCategory checkExist(String id) {
        PointsGoodsCategory category =
                pointsGoodsCategoryRepository.findById(id).orElse(null);
        if (category == null) {
            log.error("积分商品分类id为" + id + "的分类不存在");
            throw new ServiceException();
        }
        return category;
    }
}
