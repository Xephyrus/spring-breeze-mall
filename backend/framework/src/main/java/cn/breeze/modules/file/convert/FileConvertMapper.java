package cn.breeze.modules.file.convert;

import cn.breeze.modules.file.entity.FileDirectory;
import cn.breeze.modules.file.entity.dto.FileDirectoryDTO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 文件域转换
 *
 * <p>替代原 {@code BeanUtil/BeanUtils.copyProperties} 反射拷贝；
 * 视图/DTO 由业务补充的字段不参与映射，故用 {@code unmappedTargetPolicy = IGNORE}。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FileConvertMapper {

    /** 静态实例 */
    FileConvertMapper INSTANCE = Mappers.getMapper(FileConvertMapper.class);

    /**
     * 文件目录 → 文件目录 DTO。
     *
     * @param directory 文件目录
     * @param target    目标 DTO
     */
    void copyFileDirectory(FileDirectory directory, @MappingTarget FileDirectoryDTO target);
}
