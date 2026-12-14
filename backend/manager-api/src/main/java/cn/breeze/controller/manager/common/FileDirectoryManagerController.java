package cn.breeze.controller.manager.common;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.file.entity.FileDirectory;
import cn.breeze.modules.file.entity.dto.FileDirectoryDTO;
import cn.breeze.modules.file.service.FileDirectoryService;
import cn.breeze.modules.file.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 平台端文件目录（素材分组）管理接口。
 * <p>
 * 分组按管理员维度隔离：ownerId 为当前管理员 ID，directoryType 为 MANAGER。
 *
 * @author Chopper
 * @since 2020/11/26 15:41
 */
@RestController
@Tag(name = "文件目录管理接口")
@RequestMapping("/manager/common/fileDirectory")
@RequiredArgsConstructor
public class FileDirectoryManagerController {

    private final FileDirectoryService fileDirectoryService;
    private final FileService fileService;

    @Operation(summary = "获取文件目录列表")
    @GetMapping
    public ResultMessage<List<FileDirectoryDTO>> getSceneFileList() {
        AuthUser authUser = UserContext.getCurrentUser();
        return ResultUtil.data(fileDirectoryService.getFileDirectoryList(authUser.getId(), UserEnums.MANAGER.name()));
    }

    @Operation(summary = "添加文件目录")
    @PostMapping
    public ResultMessage<FileDirectory> addSceneFileList(@RequestBody @Valid FileDirectory fileDirectory) {
        AuthUser authUser = UserContext.getCurrentUser();
        fileDirectory.setDirectoryType(UserEnums.MANAGER.name());
        fileDirectory.setOwnerId(authUser.getId());
        fileDirectoryService.save(fileDirectory);
        return ResultUtil.data(fileDirectory);
    }

    @Operation(summary = "修改文件目录")
    @PutMapping
    public ResultMessage<FileDirectory> editSceneFileList(@RequestBody @Valid FileDirectory fileDirectory) {
        AuthUser authUser = UserContext.getCurrentUser();
        // 仅允许修改本人创建的管理员分组
        fileDirectoryService.assertDirectoryOwned(fileDirectory.getId(), authUser.getId(), UserEnums.MANAGER.name());
        fileDirectory.setDirectoryType(UserEnums.MANAGER.name());
        fileDirectory.setOwnerId(authUser.getId());
        fileDirectoryService.updateById(fileDirectory);
        return ResultUtil.data(fileDirectory);
    }

    @Operation(summary = "删除文件目录")
    @DeleteMapping("/{id}")
    public ResultMessage<Object> deleteSceneFileList(@PathVariable String id) {
        AuthUser authUser = UserContext.getCurrentUser();
        // 仅允许删除本人创建的管理员分组
        fileDirectoryService.assertDirectoryOwned(id, authUser.getId(), UserEnums.MANAGER.name());
        if (fileService.countByDirectory(id)) {
            return ResultUtil.error(ResultCode.FILE_DIRECTORY_NOT_EMPTY);
        }
        fileDirectoryService.removeById(id);
        return ResultUtil.success();
    }
}
