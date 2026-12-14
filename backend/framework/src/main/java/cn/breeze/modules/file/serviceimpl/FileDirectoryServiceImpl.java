package cn.breeze.modules.file.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.file.entity.FileDirectory;
import cn.breeze.modules.file.entity.dto.FileDirectoryDTO;
import cn.breeze.modules.file.repository.FileDirectoryRepository;
import cn.breeze.modules.file.service.FileDirectoryService;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 文件管理业务层实现。
 *
 * <p>不再继承 {@code ServiceImpl}：目录的增删改查由 {@link FileDirectoryRepository} 收口，
 * 归属校验仍留在业务层（它依赖业务语义，不属于数据访问）。
 *
 * @author Chopper
 * @since 2020/11/26 17:50
 */
@Service
@RequiredArgsConstructor
public class FileDirectoryServiceImpl implements FileDirectoryService {

    private final FileDirectoryRepository fileDirectoryRepository;

    @Override
    public void save(FileDirectory fileDirectory) {
        fileDirectoryRepository.insert(fileDirectory);
    }

    @Override
    public FileDirectory getById(String id) {
        return fileDirectoryRepository.findById(id).orElse(null);
    }

    @Override
    public boolean updateById(FileDirectory fileDirectory) {
        return fileDirectoryRepository.updateById(fileDirectory);
    }

    @Override
    public boolean removeById(String id) {
        return fileDirectoryRepository.deleteById(id);
    }

    @Override
    public void addFileDirectory(UserEnums userEnum, String id, String ownerName) {
        FileDirectory fileDirectory = new FileDirectory();
        fileDirectory.setOwnerId(id);
        fileDirectory.setDirectoryName(ownerName);
        fileDirectory.setDirectoryType(userEnum.name());
        fileDirectoryRepository.insert(fileDirectory);
    }

    @Override
    public List<FileDirectoryDTO> getFileDirectoryList(String ownerId) {
        return getFileDirectoryList(ownerId, null);
    }

    @Override
    public List<FileDirectoryDTO> getFileDirectoryList(String ownerId, String directoryType) {
        List<FileDirectory> fileDirectoryList = fileDirectoryRepository.listByOwner(ownerId, directoryType);
        List<FileDirectoryDTO> fileDirectoryDTOList = new ArrayList<>();

        fileDirectoryList.forEach(item -> {
            if (item.getLevel() == 0) {
                FileDirectoryDTO fileDirectoryDTO = new FileDirectoryDTO(item);
                initChild(fileDirectoryDTO, fileDirectoryList);
                fileDirectoryDTOList.add(fileDirectoryDTO);
            }
        });

        return fileDirectoryDTOList;
    }

    @Override
    public void assertDirectoryOwned(String directoryId, String ownerId, String directoryType) {
        if (Strings.isBlank(directoryId)) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        FileDirectory directory = getById(directoryId);
        if (directory == null) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        // 同时校验 ownerId 与 directoryType，防止跨店铺或跨角色操作
        if (!Strings.equals(ownerId, directory.getOwnerId())
                || !Strings.equals(directoryType, directory.getDirectoryType())) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
    }

    /**
     * 递归初始化子树
     */
    private void initChild(FileDirectoryDTO fileDirectoryDTO, List<FileDirectory> fileDirectoryList) {
        if (fileDirectoryList == null) {
            return;
        }
        fileDirectoryList.stream()
                // 用 Objects.equals：根目录的 parentId 为 null，反过来调 equals 会 NPE
                .filter(item -> Objects.equals(item.getParentId(), fileDirectoryDTO.getId()))
                .forEach(child -> {
                    FileDirectoryDTO childTree = new FileDirectoryDTO(child);
                    initChild(childTree, fileDirectoryList);
                    fileDirectoryDTO.getChildren().add(childTree);
                });
    }
}
