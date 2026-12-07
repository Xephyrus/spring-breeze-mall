package cn.lili.modules.file.repository;

import cn.lili.common.utils.Strings;
import cn.lili.modules.file.entity.FileDirectory;
import cn.lili.modules.file.mapper.FileDirectoryMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 文件目录数据访问。
 *
 * <p>与 {@link FileRepository} 同一套约定：业务层只表达意图，Wrapper 收在 Repository 里。
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
@Repository
@RequiredArgsConstructor
public class FileDirectoryRepository {

    private final FileDirectoryMapper fileDirectoryMapper;

    /**
     * 查某个归属方的全部目录，可按目录类型过滤（商家与平台目录不能混用）。
     *
     * @param ownerId       归属 ID
     * @param directoryType 目录类型，为空则不过滤
     * @return 目录列表
     */
    public List<FileDirectory> listByOwner(String ownerId, String directoryType) {
        return fileDirectoryMapper.selectList(new LambdaQueryWrapper<FileDirectory>()
                .eq(FileDirectory::getOwnerId, ownerId)
                .eq(Strings.isNotEmpty(directoryType), FileDirectory::getDirectoryType, directoryType));
    }
}
