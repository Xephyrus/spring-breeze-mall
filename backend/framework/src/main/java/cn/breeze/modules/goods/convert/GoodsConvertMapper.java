package cn.breeze.modules.goods.convert;

import cn.breeze.modules.goods.entity.dos.Brand;
import cn.breeze.modules.goods.entity.dos.Category;
import cn.breeze.modules.goods.entity.dos.Commodity;
import cn.breeze.modules.goods.entity.dos.Goods;
import cn.breeze.modules.goods.entity.dos.GoodsGroup;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.entity.dos.GoodsUnit;
import cn.breeze.modules.goods.entity.dos.Parameters;
import cn.breeze.modules.goods.entity.dos.StoreGoodsLabel;
import cn.breeze.modules.goods.entity.dos.Studio;
import cn.breeze.modules.goods.entity.dto.GoodsInfo;
import cn.breeze.modules.goods.entity.dto.GoodsParamsDTO;
import cn.breeze.modules.goods.entity.dto.GoodsSkuDTO;
import cn.breeze.modules.goods.entity.vos.BrandVO;
import cn.breeze.modules.goods.entity.vos.CategoryVO;
import cn.breeze.modules.goods.entity.vos.GoodsGroupVO;
import cn.breeze.modules.goods.entity.vos.GoodsParamsVO;
import cn.breeze.modules.goods.entity.vos.GoodsSkuVO;
import cn.breeze.modules.goods.entity.vos.GoodsUnitVO;
import cn.breeze.modules.goods.entity.vos.GoodsVO;
import cn.breeze.modules.goods.entity.vos.StoreGoodsLabelVO;
import cn.breeze.modules.goods.entity.vos.StudioVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 商品域转换：实体 ↔ VO/DTO。
 *
 * <p>替代原来的 {@code BeanUtil/BeanUtils.copyProperties} 反射拷贝。
 * 视图/DTO 上由业务另行填充的字段不参与映射，故显式声明
 * {@code unmappedTargetPolicy = IGNORE}。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface GoodsConvertMapper {

    /** 静态实例：调用方不需要 Spring 注入 */
    GoodsConvertMapper INSTANCE = Mappers.getMapper(GoodsConvertMapper.class);

    /**
     * 分类 → 分类视图。
     *
     * @param category 分类
     * @param target   目标视图
     */
    void copyCategory(Category category, @MappingTarget CategoryVO target);

    /**
     * 商品 SKU → SKU 视图。
     *
     * @param goodsSku 商品 SKU
     * @param target   目标视图
     */
    void copyGoodsSku(GoodsSku goodsSku, @MappingTarget GoodsSkuVO target);

    /**
     * 商品 SKU → SKU DTO。
     *
     * @param goodsSku 商品 SKU
     * @param target   目标 DTO
     */
    void copyGoodsSkuDto(GoodsSku goodsSku, @MappingTarget GoodsSkuDTO target);

    /**
     * 商品信息 → 商品 DTO。
     *
     * @param commodity 商品信息
     * @param target    目标 DTO
     */
    void copyCommodity(Commodity commodity, @MappingTarget GoodsInfo target);

    /**
     * 直播间 → 直播间视图。
     *
     * @param studio 直播间
     * @param target 目标视图
     */
    void copyStudio(Studio studio, @MappingTarget StudioVO target);

    /**
     * 商品 → 商品视图。
     *
     * @param goods  商品
     * @param target 目标视图
     */
    void copyGoods(Goods goods, @MappingTarget GoodsVO target);

    /**
     * 参数 DTO → 参数实体。
     *
     * @param dto    参数 DTO
     * @param target 目标实体
     */
    void applyParams(GoodsParamsDTO dto, @MappingTarget Parameters target);

    /**
     * 参数实体 → 参数 DTO。
     *
     * @param parameters 参数实体
     * @param target     目标 DTO
     */
    void toParamsDto(Parameters parameters, @MappingTarget GoodsParamsDTO target);
    /**
     * 品牌视图 → 品牌实体。
     *
     * @param vo 品牌视图
     * @return 品牌实体
     */
    Brand toBrand(BrandVO vo);

    /**
     * 品牌实体 → 视图。
     *
     * @param brand 品牌实体
     * @return 品牌视图
     */
    BrandVO toBrandVO(Brand brand);

    /**
     * 商品参数 DTO → 参数实体。
     *
     * @param dto 参数 DTO
     * @return 参数实体
     */
    Parameters toParameters(GoodsParamsDTO dto);

    /**
     * 商品 SKU DTO → SKU 实体。
     *
     * @param dto SKU DTO
     * @return SKU 实体
     */
    GoodsSku toGoodsSku(GoodsSkuDTO dto);

    /**
     * 商品 SKU 视图 → SKU 实体。
     *
     * @param vo SKU 视图
     * @return SKU 实体
     */
    GoodsSku toGoodsSkuFromVO(GoodsSkuVO vo);
    /**
     * 参数实体 → 商品参数视图。
     *
     * @param parameters 参数实体
     * @return 参数视图
     */
    GoodsParamsVO toGoodsParamsVO(Parameters parameters);
    /**
     * 分类视图 → 分类实体（更新场景）。
     *
     * @param vo 分类视图
     * @return 分类实体
     */
    Category toCategory(CategoryVO vo);
    /**
     * 商品 SKU 实体 → SKU 视图。
     *
     * @param goodsSku SKU 实体
     * @return SKU 视图
     */
    GoodsSkuVO toGoodsSkuVO(GoodsSku goodsSku);
    /**
     * 商品实体 → 商品视图。
     *
     * @param goods 商品实体
     * @return 商品视图
     */
    GoodsVO toGoodsVO(Goods goods);

    /**
     * 计量单位实体 → 视图。
     *
     * @param goodsUnit 计量单位
     * @return 计量单位视图
     */
    GoodsUnitVO toGoodsUnitVO(GoodsUnit goodsUnit);
    /**
     * 店铺商品分类实体 → 视图。
     *
     * @param label 店铺商品分类
     * @return 分类视图
     */
    StoreGoodsLabelVO toStoreGoodsLabelVO(StoreGoodsLabel label);
    /**
     * 商品分类实体 → 分类视图。
     *
     * @param category 分类实体
     * @return 分类视图
     */
    CategoryVO toCategoryVO(Category category);
    /**
     * 商品分组 → 视图。
     *
     * @param group 分组实体
     * @return 视图
     */
    GoodsGroupVO toGoodsGroupVO(GoodsGroup group);
}
