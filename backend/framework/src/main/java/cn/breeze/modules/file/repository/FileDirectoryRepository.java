package cn.breeze.modules.file.repository;

import cn.breeze.common.utils.Strings;
import cn.breeze.modules.file.entity.FileDirectory;
import cn.breeze.modules.file.mapper.FileDirectoryMapper;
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

    /**
     * 新增目录。
     *
     * @param fileDirectory 目录
     */
    public void insert(FileDirectory fileDirectory) {
        fileDirectoryMapper.insert(fileDirectory);
    }

    /**
     * 按主键查目录。
     *
     * @param id 主键
     * @return 目录（不存在时为空）
     */
    public java.util.Optional<FileDirectory> findById(String id) {
        return java.util.Optional.ofNullable(fileDirectoryMapper.selectById(id));
    }

    /**
     * 按主键更新目录。
     *
     * @param fileDirectory 目录
     * @return 是否成功
     */
    public boolean updateById(FileDirectory fileDirectory) {
        return fileDirectoryMapper.updateById(fileDirectory) > 0;
    }

    /**
     * 按主键删除目录。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return fileDirectoryMapper.deleteById(id) > 0;
    }
}
