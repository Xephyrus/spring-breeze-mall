package cn.lili.modules.distribution.convert;

import cn.lili.modules.distribution.entity.dos.Distribution;
import cn.lili.modules.distribution.entity.dos.DistributionCash;
import cn.lili.modules.distribution.entity.dos.DistributionGoods;
import cn.lili.modules.distribution.entity.dos.DistributionOrder;
import cn.lili.modules.distribution.entity.dos.DistributionWalletLog;
import cn.lili.modules.distribution.entity.vos.DistributionCashVO;
import cn.lili.modules.distribution.entity.vos.DistributionFeaturedGoodsSettingVO;
import cn.lili.modules.distribution.entity.vos.DistributionGoodsVO;
import cn.lili.modules.distribution.entity.vos.DistributionOrderVO;
import cn.lili.modules.distribution.entity.vos.DistributionVO;
import cn.lili.modules.distribution.entity.vos.DistributionWalletLogVO;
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
    /**
     * 分销员 → 视图。
     *
     * @param distribution 分销员
     * @return 视图
     */
    DistributionVO toDistributionVO(Distribution distribution);

    /**
     * 分销订单 → 视图。
     *
     * @param order 分销订单
     * @return 视图
     */
    DistributionOrderVO toDistributionOrderVO(DistributionOrder order);

    /**
     * 分销商品 → 视图。
     *
     * @param goods 分销商品
     * @return 视图
     */
    DistributionGoodsVO toDistributionGoodsVO(DistributionGoods goods);
    /**
     * 分销钱包流水 → 视图。
     *
     * @param log 流水
     * @return 视图
     */
    DistributionWalletLogVO toDistributionWalletLogVO(DistributionWalletLog log);
}
