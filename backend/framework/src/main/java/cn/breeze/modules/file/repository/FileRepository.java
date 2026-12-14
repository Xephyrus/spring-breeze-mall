package cn.breeze.modules.file.repository;

import cn.breeze.common.utils.Strings;
import cn.breeze.modules.file.entity.File;
import cn.breeze.modules.file.entity.dto.FileOwnerDTO;
import cn.breeze.modules.file.entity.enums.FileCategoryEnum;
import cn.breeze.modules.file.mapper.FileMapper;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 文件数据访问。
 *
 * <p>Repository 收口试点的样板：业务层只表达意图（「按这些 id 查」「删掉这个目录下的」），
 * 不再自己拼 {@code LambdaQueryWrapper}。这样查询条件集中在一处，改索引/加租户/加软删除都不用翻业务代码。
 *
 * <p>约定：
 * <ul>
 *   <li>方法名描述意图，不暴露 Wrapper 参数；</li>
 *   <li>复杂动态查询（多可选条件）在本类内部组装，必要时再抽 {@code *QuerySupport}；</li>
 *   <li>写操作返回受影响行数或 void，读操作返回实体/分页，不返回 Mapper 或 Wrapper。</li>
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
@Repository
@RequiredArgsConstructor
public class FileRepository {

    private final FileMapper fileMapper;

    /**
     * 按主键批量查文件。
     *
     * @param ids 文件主键
     * @return 文件列表
     */
    public List<File> listByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return fileMapper.selectList(new LambdaQueryWrapper<File>().in(File::getId, ids));
    }

    /**
     * 查某个目录下的全部文件。
     *
     * @param directoryId 目录 ID
     * @return 文件列表
     */
    public List<File> listByDirectory(String directoryId) {
        return fileMapper.selectList(new LambdaQueryWrapper<File>().eq(File::getFileDirectoryId, directoryId));
    }

    /**
     * 目录下是否还有文件。
     *
     * @param directoryId 目录 ID
     * @return 有文件返回 true
     */
    public boolean existsInDirectory(String directoryId) {
        return fileMapper.selectCount(new LambdaQueryWrapper<File>().eq(File::getFileDirectoryId, directoryId)) > 0;
    }

    /**
     * 按「归属方 + 归属类型」查文件：用于删除前做范围校验，避免越权删别人的文件。
     *
     * @param ids       文件主键
     * @param userEnums 归属类型（MEMBER / STORE / MANAGER）
     * @param ownerId   归属 ID，为空时不限制
     * @return 文件列表
     */
    public List<File> listOwnedByIds(List<String> ids, String userEnums, String ownerId) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        LambdaQueryWrapper<File> wrapper = new LambdaQueryWrapper<File>()
                .in(File::getId, ids)
                .eq(File::getUserEnums, userEnums)
                .eq(Strings.isNotEmpty(ownerId), File::getOwnerId, ownerId);
        return fileMapper.selectList(wrapper);
    }

    /**
     * 平台端文件分页（可按归属名称、归属类型、分类、时间范围筛选）。
     *
     * @param query 查询条件
     * @return 文件分页
     */
    public IPage<File> pageForManager(FileOwnerDTO query) {
        LambdaQueryWrapper<File> wrapper = new LambdaQueryWrapper<File>()
                .like(Strings.isNotEmpty(query.getName()), File::getName, query.getName())
                .like(Strings.isNotEmpty(query.getOwnerName()), File::getOwnerName, query.getOwnerName())
                .eq(Strings.isNotEmpty(query.getUserEnums()), File::getUserEnums, query.getUserEnums())
                .eq(
                        Strings.isNotEmpty(query.getFileDirectoryId()),
                        File::getFileDirectoryId,
                        query.getFileDirectoryId())
                .like(Strings.isNotEmpty(query.getFileKey()), File::getFileKey, query.getFileKey());
        applyCategoryFilter(wrapper, query);
        applyDateRange(wrapper, query);
        return fileMapper.selectPage(PageUtil.initPage(query), wrapper);
    }

    /**
     * 归属方自己的文件分页（固定按 ownerId 收口）。
     *
     * @param query 查询条件
     * @return 文件分页
     */
    public IPage<File> pageForOwner(FileOwnerDTO query) {
        LambdaQueryWrapper<File> wrapper = new LambdaQueryWrapper<File>()
                .eq(Strings.isNotEmpty(query.getOwnerId()), File::getOwnerId, query.getOwnerId())
                .eq(File::getUserEnums, query.getUserEnums())
                .eq(
                        Strings.isNotEmpty(query.getFileDirectoryId()),
                        File::getFileDirectoryId,
                        query.getFileDirectoryId())
                .like(Strings.isNotEmpty(query.getName()), File::getName, query.getName())
                .like(Strings.isNotEmpty(query.getFileKey()), File::getFileKey, query.getFileKey());
        applyCategoryFilter(wrapper, query);
        applyDateRange(wrapper, query);
        return fileMapper.selectPage(PageUtil.initPage(query), wrapper);
    }

    /**
     * 新增文件记录。
     *
     * @param file 文件
     */
    public void insert(File file) {
        fileMapper.insert(file);
    }

    /**
     * 按主键查文件。
     *
     * @param id 主键
     * @return 文件（不存在时为空）
     */
    public java.util.Optional<File> findById(String id) {
        return java.util.Optional.ofNullable(fileMapper.selectById(id));
    }

    /**
     * 按主键更新文件元信息（不改文件内容）。
     *
     * @param file 文件
     * @return 是否成功
     */
    public boolean updateById(File file) {
        return fileMapper.updateById(file) > 0;
    }

    /**
     * 按主键删除。
     *
     * @param ids 文件主键
     */
    public void deleteByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        fileMapper.delete(new LambdaQueryWrapper<File>().in(File::getId, ids));
    }

    /**
     * 删除目录下的全部文件。
     *
     * @param directoryId 目录 ID
     */
    public void deleteByDirectory(String directoryId) {
        fileMapper.delete(new LambdaQueryWrapper<File>().eq(File::getFileDirectoryId, directoryId));
    }

    /**
     * 按「归属方 + 归属类型」删除：与 {@link #listOwnedByIds} 同一套范围条件，避免越权删。
     *
     * @param ids       文件主键
     * @param userEnums 归属类型
     * @param ownerId   归属 ID，为空时不限制（仅管理端）
     */
    public void deleteOwnedByIds(List<String> ids, String userEnums, String ownerId) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        fileMapper.delete(new LambdaQueryWrapper<File>()
                .in(File::getId, ids)
                .eq(File::getUserEnums, userEnums)
                .eq(Strings.isNotEmpty(ownerId), File::getOwnerId, ownerId));
    }

    /**
     * 按文件分类筛选，兼容旧版 fileType=image/video 参数。
     */
    private void applyCategoryFilter(LambdaQueryWrapper<File> wrapper, FileOwnerDTO query) {
        if (Strings.isNotEmpty(query.getFileCategory())) {
            wrapper.eq(File::getFileCategory, query.getFileCategory());
            return;
        }
        FileCategoryEnum legacyCategory = FileCategoryEnum.fromLegacyFileType(query.getFileType());
        if (legacyCategory != null) {
            wrapper.eq(File::getFileCategory, legacyCategory.name());
            return;
        }
        wrapper.like(Strings.isNotEmpty(query.getFileType()), File::getFileType, query.getFileType());
    }

    /**
     * 创建时间区间筛选（两端都有值时才生效）。
     */
    private void applyDateRange(LambdaQueryWrapper<File> wrapper, FileOwnerDTO query) {
        wrapper.between(
                Strings.isNotEmpty(query.getStartDate()) && Strings.isNotEmpty(query.getEndDate()),
                File::getCreateTime,
                query.getStartDate(),
                query.getEndDate());
    }
}
