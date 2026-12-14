package cn.breeze.modules.goods.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.goods.convert.GoodsConvertMapper;
import cn.breeze.modules.goods.entity.dos.Brand;
import cn.breeze.modules.goods.entity.dos.CategoryBrand;
import cn.breeze.modules.goods.entity.dos.Goods;
import cn.breeze.modules.goods.entity.dto.BrandPageDTO;
import cn.breeze.modules.goods.entity.vos.BrandVO;
import cn.breeze.modules.goods.repository.BrandRepository;
import cn.breeze.modules.goods.repository.CategoryBrandRepository;
import cn.breeze.modules.goods.service.BrandService;
import cn.breeze.modules.goods.service.CategoryBrandService;
import cn.breeze.modules.goods.service.CategoryService;
import cn.breeze.modules.goods.service.GoodsService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 商品品牌业务层实现
 *
 * @author pikachu
 * @since 2020-02-18 16:18:56
 */
@Service
@RequiredArgsConstructor
@lombok.extern.slf4j.Slf4j
public class BrandServiceImpl implements BrandService {

    /**
     * 分类品牌绑定
     */
    private final CategoryBrandService categoryBrandService;

    private final CategoryService categoryService;

    private final BrandRepository brandRepository;

    private final CategoryBrandRepository categoryBrandRepository;

    private final GoodsService goodsService;

    @Override
    public Brand getById(String id) {
        return brandRepository.findById(id).orElse(null);
    }

    @Override
    public boolean updateById(Brand brand) {
        return brandRepository.updateById(brand);
    }

    @Override
    public List<Brand> listByIds(java.util.Collection<String> ids) {
        return brandRepository.listByIds(ids);
    }

    @Override
    public IPage<Brand> getBrandsByPage(BrandPageDTO page) {
        return brandRepository.pageByName(PageUtil.initPage(page), page.getName());
    }

    @Override
    public List<Brand> getBrandsByCategory(String categoryId) {
        List<CategoryBrand> list = categoryBrandRepository.listByCategoryId(categoryId);
        if (list != null && !list.isEmpty()) {
            List<String> collect = list.stream().map(CategoryBrand::getBrandId).collect(Collectors.toList());
            return brandRepository.listByIds(collect);
        }
        return new ArrayList<>();
    }

    @Override
    public List<Map<String, Object>> getBrandsMapsByCategory(List<String> categoryIds, String columns) {
        return brandRepository.listMapsByIds(categoryIds, columns);
    }

    @Override
    public boolean addBrand(BrandVO brandVO) {

        if (brandRepository.findByName(brandVO.getName()).isPresent()) {
            throw new ServiceException(ResultCode.BRAND_NAME_EXIST_ERROR);
        }
        return brandRepository.insert(GoodsConvertMapper.INSTANCE.toBrand(brandVO));
    }

    @Override
    public boolean updateBrand(BrandVO brandVO) {
        this.checkExist(brandVO.getId());
        if (brandRepository
                .findByNameExcluding(brandVO.getName(), brandVO.getId())
                .isPresent()) {
            throw new ServiceException(ResultCode.BRAND_NAME_EXIST_ERROR);
        }
        return brandRepository.updateById(GoodsConvertMapper.INSTANCE.toBrand(brandVO));
    }

    @Override
    public boolean brandDisable(String brandId, boolean disable) {
        Brand brand = this.checkExist(brandId);
        // 如果是要禁用，则需要先判定绑定关系
        if (Boolean.TRUE.equals(disable)) {
            List<String> ids = new ArrayList<>();
            ids.add(brandId);
            checkBind(ids);
        }
        brand.setDeleteFlag(disable);
        return updateById(brand);
    }

    @Override
    public List<Brand> listNotDeleted() {
        return brandRepository.listNotDeleted();
    }

    @Override
    public void deleteBrands(List<String> ids) {
        checkBind(ids);
        brandRepository.deleteByIds(ids);
    }

    /**
     * 校验绑定关系
     *
     * @param brandIds 品牌Ids
     */
    private void checkBind(List<String> brandIds) {
        // 分了绑定关系查询
        List<CategoryBrand> categoryBrands = categoryBrandService.getCategoryBrandListByBrandId(brandIds);
        if (!categoryBrands.isEmpty()) {
            List<String> categoryIds =
                    categoryBrands.stream().map(CategoryBrand::getCategoryId).collect(Collectors.toList());
            throw new ServiceException(
                    ResultCode.BRAND_USE_DISABLE_ERROR,
                    JsonUtil.toJson(categoryService.getCategoryNameByIds(categoryIds)));
        }

        // 分了商品绑定关系查询
        List<Goods> goods = goodsService.getByBrandIds(brandIds);
        if (!goods.isEmpty()) {
            List<String> goodsNames = goods.stream().map(Goods::getGoodsName).collect(Collectors.toList());
            throw new ServiceException(ResultCode.BRAND_BIND_GOODS_ERROR, JsonUtil.toJson(goodsNames));
        }
    }

    /**
     * 校验是否存在
     *
     * @param brandId 品牌ID
     * @return 品牌
     */
    private Brand checkExist(String brandId) {
        Brand brand = getById(brandId);
        if (brand == null) {
            log.error("品牌ID为" + brandId + "的品牌不存在");
            throw new ServiceException(ResultCode.BRAND_NOT_EXIST);
        }
        return brand;
    }
}
