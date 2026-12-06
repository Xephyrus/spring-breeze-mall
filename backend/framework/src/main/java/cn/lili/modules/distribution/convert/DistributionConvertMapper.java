package cn.lili.modules.distribution.convert;

import cn.lili.modules.distribution.entity.dos.Distribution;
import cn.lili.modules.distribution.entity.dos.DistributionCash;
import cn.lili.modules.distribution.entity.vos.DistributionCashVO;
import cn.lili.modules.distribution.entity.vos.DistributionFeaturedGoodsSettingVO;
import cn.lili.modules.system.entity.dto.DistributionFeaturedGoodsSetting;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 分销域转换
 *
 * <p>替代原 {@code BeanUtil/BeanUtils.copyProperties} 反射拷贝；
 * 视图/DTO 由业务补充的字段不参与映射，故用 {@code unmappedTargetPolicy = IGNORE}。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DistributionConvertMapper {

    /** 静态实例 */
    DistributionConvertMapper INSTANCE = Mappers.getMapper(DistributionConvertMapper.class);

    /**
     * 精选商品设置 → 设置视图。
     *
     * @param setting 设置
     * @param target  目标视图
     */
    void copyFeaturedGoodsSetting(
            DistributionFeaturedGoodsSetting setting, @MappingTarget DistributionFeaturedGoodsSettingVO target);

    /**
     * 分销数据脱敏复制。
     *
     * @param source 源
     * @param target 目标
     */
    void copyDistribution(Distribution source, @MappingTarget Distribution target);
    /**
     * 提现申请实体 → 视图（身份证/银行账号按脱敏策略输出）。
     *
     * @param cash 提现申请
     * @return 提现申请视图
     */
    DistributionCashVO toDistributionCashVO(DistributionCash cash);
}
