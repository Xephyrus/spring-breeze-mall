package cn.breeze.modules.verification.convert;

import cn.breeze.modules.verification.entity.dos.VerificationSource;
import cn.breeze.modules.verification.entity.vo.VerificationSourceVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 核验域转换。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VerificationConvertMapper {

    /** 静态实例 */
    VerificationConvertMapper INSTANCE = Mappers.getMapper(VerificationConvertMapper.class);

    /**
     * 核验源实体 → 视图。
     *
     * @param source 核验源
     * @return 核验源视图
     */
    VerificationSourceVO toVerificationSourceVO(VerificationSource source);
}
