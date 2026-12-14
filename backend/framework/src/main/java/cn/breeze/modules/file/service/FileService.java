package cn.breeze.modules.file.service;

import cn.breeze.common.security.AuthUser;
import cn.breeze.modules.file.entity.File;
import cn.breeze.modules.file.entity.dto.FileOwnerDTO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

/**
 * 文件管理业务层
 *
 * @author Chopper
 */
public interface FileService {

    /**
     * 新增文件记录。
     *
     * @param file 文件
     */
    void save(File file);

    /**
     * 按主键查询文件。
     *
     * @param id 主键
     * @return 文件，不存在时返回 null
     */
    File getById(String id);

    /**
     * 按主键更新文件元信息。
     *
     * @param file 文件
     * @return 是否成功
     */
    boolean updateById(File file);

    /**
     * 批量删除
     *
     * @param ids
     */
    void batchDelete(List<String> ids);
    /**
     * 根据文件夹ID批量删除
     *
     * @param directoryId 文件夹ID
     */
    void batchDeleteByDirectory(String directoryId);

    /**
     * 根据文件夹ID查看是否有文件
     * @param directoryId 文件夹ID
     * @return
     */
    Boolean countByDirectory(String directoryId);

    /**
     * 所有者批量删除
     *
     * @param ids      ID
     * @param authUser 操作者
     */
    void batchDelete(List<String> ids, AuthUser authUser);

    /**
     * 自定义搜索分页
     *
     *
     * @param fileOwnerDTO 文件查询
     *
     * @return
     */
    IPage<File> customerPage(FileOwnerDTO fileOwnerDTO);

    /**
     * 所属文件数据查询
     *
     * @param ownerDTO 文件查询
     * @return
     */
    IPage<File> customerPageOwner(FileOwnerDTO ownerDTO);
}
