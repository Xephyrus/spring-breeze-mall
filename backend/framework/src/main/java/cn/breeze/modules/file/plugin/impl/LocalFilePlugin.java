package cn.breeze.modules.file.plugin.impl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.file.entity.enums.OssEnum;
import cn.breeze.modules.file.plugin.FilePlugin;
import cn.breeze.modules.system.entity.dto.OssSetting;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

/**
 * 本地文件存储插件。
 */
@Slf4j
public class LocalFilePlugin implements FilePlugin {

    private static final String DEFAULT_FILE_PATH = "data/uploads";

    private static final String DEFAULT_URL_PREFIX = "/files";

    private final OssSetting ossSetting;

    public LocalFilePlugin(OssSetting ossSetting) {
        this.ossSetting = ossSetting;
    }

    @Override
    public OssEnum pluginName() {
        return OssEnum.LOCAL;
    }

    @Override
    public String pathUpload(String filePath, String key) {
        try {
            return this.inputStreamUpload(new FileInputStream(filePath), key);
        } catch (Exception e) {
            log.error("本地文件上传失败", e);
            throw new ServiceException(ResultCode.OSS_EXCEPTION_ERROR, e.getMessage());
        }
    }

    @Override
    public String inputStreamUpload(InputStream inputStream, String key, String contentType) {
        return inputStreamUpload(inputStream, key, contentType, false);
    }

    @Override
    public String inputStreamUpload(InputStream inputStream, String key, String contentType, boolean attachment) {
        // 本地存储的下载策略在 LocalFileController 里按扩展名统一处理（SVG 走 attachment），
        // 这里不需要额外元数据。
        Path target = resolveSafePath(key);
        try (InputStream source = inputStream) {
            // key 解析到根目录一层时 getParent() 为 null，createDirectories(null) 会 NPE
            Path parent = target.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            return buildAccessUrl(key);
        } catch (Exception e) {
            log.error("本地文件上传失败", e);
            throw new ServiceException(ResultCode.OSS_EXCEPTION_ERROR, e.getMessage());
        }
    }

    @Override
    public void deleteFile(List<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return;
        }
        for (String key : keys) {
            try {
                Files.deleteIfExists(resolveSafePath(key));
            } catch (Exception e) {
                log.error("本地文件删除失败：{}", key, e);
                throw new ServiceException(ResultCode.OSS_DELETE_ERROR, e.getMessage());
            }
        }
    }

    private Path resolveSafePath(String key) {
        Path root = Paths.get(getFilePath()).toAbsolutePath().normalize();
        Path target = root.resolve(cleanKey(key)).normalize();
        if (!target.startsWith(root)) {
            throw new ServiceException(ResultCode.FILE_TYPE_NOT_SUPPORT);
        }
        return target;
    }

    private String buildAccessUrl(String key) {
        String prefix = Strings.blankToDefault(ossSetting.getLocalFileUrlPrefix(), DEFAULT_URL_PREFIX);
        prefix = Strings.removeSuffix(prefix.trim(), "/");
        // 允许配置完整域名（http(s)://...）或路径前缀；路径前缀必须补开头的 /，
        // 否则浏览器会按当前页面路径解析成相对地址（历史 bug：返回 files/xxx 无法显示）
        boolean absolute = prefix.startsWith("http://") || prefix.startsWith("https://");
        if (!absolute && !prefix.startsWith("/")) {
            prefix = "/" + prefix;
        }
        return prefix + "/" + cleanKey(key);
    }

    private String getFilePath() {
        return Strings.blankToDefault(ossSetting.getLocalFilePath(), DEFAULT_FILE_PATH);
    }

    private String cleanKey(String key) {
        return Strings.nullToEmpty(key).replace("\\", "/").replaceAll("^/+", "");
    }
}
