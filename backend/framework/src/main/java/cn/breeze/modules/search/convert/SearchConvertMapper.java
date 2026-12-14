package cn.breeze.modules.search.convert;

import cn.breeze.modules.search.entity.dos.CustomWords;
import cn.breeze.modules.search.entity.dos.GoodsIndex;
import cn.breeze.modules.search.entity.vo.CustomWordsVO;
import cn.breeze.modules.search.entity.vo.GoodsIndexVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 搜索域转换。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SearchConvertMapper {

    /** 静态实例 */
    SearchConvertMapper INSTANCE = Mappers.getMapper(SearchConvertMapper.class);

    /**
     * 自定义词视图 → 实体。
     *
     * @param vo 自定义词视图
     * @return 实体
     */
    CustomWords toCustomWords(CustomWordsVO vo);
    /**
     * 自定义词实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    CustomWordsVO toCustomWordsVO(CustomWords entity);
    /**
     * 商品索引 → 视图。
     *
     * @param index 索引文档
     * @return 视图
     */
    GoodsIndexVO toGoodsIndexVO(GoodsIndex index);
}
