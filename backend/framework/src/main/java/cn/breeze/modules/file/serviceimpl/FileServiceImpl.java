package cn.breeze.modules.file.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.modules.file.entity.File;
import cn.breeze.modules.file.entity.dto.FileOwnerDTO;
import cn.breeze.modules.file.plugin.FilePluginFactory;
import cn.breeze.modules.file.repository.FileRepository;
import cn.breeze.modules.file.service.FileService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 文件管理业务层实现。
 *
 * <p>不再继承 {@code ServiceImpl}：所有数据访问都经 {@link FileRepository}，
 * 删除时的归属范围判定仍留在业务层（客户只能删自己的、商家只能删本店的）。
 *
 * @author Chopper
 * @since 2020/11/26 17:50
 */
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final FilePluginFactory filePluginFactory;

    private final FileRepository fileRepository;

    @Override
    public void save(File file) {
        fileRepository.insert(file);
    }

    @Override
    public File getById(String id) {
        return fileRepository.findById(id).orElse(null);
    }

    @Override
    public boolean updateById(File file) {
        return fileRepository.updateById(file);
    }

    @Override
    public void batchDelete(List<String> ids) {

        List<File> files = fileRepository.listByIds(ids);
        List<String> keys = new ArrayList<>();
        files.forEach(item -> keys.add(item.getFileKey()));
        if (!keys.isEmpty()) {
            filePluginFactory.filePlugin().deleteFile(keys);
        }
        fileRepository.deleteByIds(ids);
    }

    @Override
    public void batchDeleteByDirectory(String directoryId) {
        List<File> files = fileRepository.listByDirectory(directoryId);
        List<String> keys = new ArrayList<>();
        files.forEach(item -> keys.add(item.getFileKey()));
        if (!keys.isEmpty()) {
            filePluginFactory.filePlugin().deleteFile(keys);
        }
        fileRepository.deleteByDirectory(directoryId);
    }

    @Override
    public Boolean countByDirectory(String directoryId) {
        return fileRepository.existsInDirectory(directoryId);
    }

    @Override
    public void batchDelete(List<String> ids, AuthUser authUser) {
        // 操作范围判定：客户只能删自己的，商家只能删本店的，平台不限制
        String ownerId;
        switch (authUser.getRole()) {
            case MEMBER:
                ownerId = authUser.getId();
                break;
            case STORE:
                ownerId = authUser.getStoreId();
                break;
            case MANAGER:
                ownerId = null;
                break;
            default:
                throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        String userEnums = authUser.getRole().name();
        List<File> files = fileRepository.listOwnedByIds(ids, userEnums, ownerId);
        List<String> keys = new ArrayList<>();
        files.forEach(item -> keys.add(item.getFileKey()));
        if (!keys.isEmpty()) {
            filePluginFactory.filePlugin().deleteFile(keys);
        }
        fileRepository.deleteOwnedByIds(ids, userEnums, ownerId);
    }

    @Override
    public IPage<File> customerPage(FileOwnerDTO fileOwnerDTO) {
        return fileRepository.pageForManager(fileOwnerDTO);
    }

    @Override
    public IPage<File> customerPageOwner(FileOwnerDTO fileOwnerDTO) {
        return fileRepository.pageForOwner(fileOwnerDTO);
    }
}
