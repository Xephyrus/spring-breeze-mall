package cn.lili.common.utils;

import cn.hutool.core.text.CharSequenceUtil;
import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;

/**
 * 上传分组路径消毒：拒绝 {@code ..} 与绝对路径，避免污染 OSS key / 本地存储路径。
 */
public final class UploadPathSanitizer {

    private UploadPathSanitizer() {
    }

    /**
     * 规范化上传目录。空 / undefined / null → {@code default}；含路径穿越则拒绝。
     *
     * @param directoryPath 客户端传入的分组路径
     * @return 安全路径（正斜杠、无首尾斜杠）
     */
    public static String normalizeDirectoryPath(String directoryPath) {
        String path = CharSequenceUtil.trimToEmpty(directoryPath);
        if (CharSequenceUtil.isBlank(path)
                || "undefined".equalsIgnoreCase(path)
                || "null".equalsIgnoreCase(path)) {
            return "default";
        }
        String normalized = path.replace('\\', '/');
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        while (normalized.endsWith("/") && normalized.length() > 1) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        for (String segment : normalized.split("/")) {
            if ("..".equals(segment) || ".".equals(segment) || CharSequenceUtil.isBlank(segment)) {
                throw new ServiceException(ResultCode.PARAMS_ERROR, "非法上传目录路径");
            }
            if (segment.indexOf(':') >= 0) {
                throw new ServiceException(ResultCode.PARAMS_ERROR, "非法上传目录路径");
            }
        }
        return normalized;
    }
}
