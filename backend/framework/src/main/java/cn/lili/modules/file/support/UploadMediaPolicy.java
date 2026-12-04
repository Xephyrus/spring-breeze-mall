package cn.lili.modules.file.support;

import cn.hutool.core.text.CharSequenceUtil;

import java.util.Locale;
import java.util.Set;

/**
 * 上传文件的类型与响应策略。
 *
 * <p>为什么需要：文件一旦落到对象存储（OSS / COS / OBS / MinIO），就由存储服务或 CDN
 * 直接返回，后端再也加不了响应头。而 SVG 是**可执行文档**（内部可含 {@code <script>}），
 * 若以 {@code image/svg+xml} 内联返回，任何登录用户上传一个带脚本的 SVG 并诱导他人打开，
 * 就能在存储域/自定义域下执行脚本。
 *
 * <p>所以在**上传时**就把「必须当附件下载」写进对象元数据（Content-Disposition: attachment）：
 * 直接访问变下载，而 {@code <img src>} 引用不受影响（图片上下文里 SVG 脚本不会执行）。
 *
 * <p>内容类型也不再直接采信客户端声明：扩展名为 {@code .svg} 时强制规范成
 * {@code image/svg+xml}，避免「.svg 文件 + 客户端谎报 image/png」绕过附件策略。
 *
 * @author Bulishi
 */
public final class UploadMediaPolicy {

    /** 必须强制附件下载的类型（可执行/可渲染脚本的文档） */
    private static final Set<String> ATTACHMENT_TYPES = Set.of("image/svg+xml");

    /** 强制附件下载的扩展名 */
    private static final Set<String> ATTACHMENT_EXTENSIONS = Set.of("svg");

    private UploadMediaPolicy() {
    }

    /**
     * 解析上传文件应使用的类型与下载策略。
     *
     * @param originalFilename    原始文件名（可为 null）
     * @param declaredContentType 客户端声明的 Content-Type
     * @return 类型与是否强制附件
     */
    public static UploadMeta resolve(String originalFilename, String declaredContentType) {
        String declared = CharSequenceUtil.blankToDefault(declaredContentType, "application/octet-stream").trim();
        String extension = extensionOf(originalFilename);

        if (ATTACHMENT_EXTENSIONS.contains(extension)) {
            // 扩展名优先：即使客户端谎报 image/png，也按 SVG 处理
            return new UploadMeta("image/svg+xml", true);
        }
        String normalized = declared.toLowerCase(Locale.ROOT);
        if (ATTACHMENT_TYPES.contains(normalized)) {
            return new UploadMeta("image/svg+xml", true);
        }
        return new UploadMeta(declared, false);
    }

    /**
     * 是否是需要强制附件下载的类型。
     *
     * @param contentType 内容类型
     * @return true-需要附件下载
     */
    public static boolean requiresAttachment(String contentType) {
        return contentType != null
                && ATTACHMENT_TYPES.contains(contentType.trim().toLowerCase(Locale.ROOT));
    }

    private static String extensionOf(String filename) {
        if (CharSequenceUtil.isBlank(filename)) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT).trim();
    }

    /**
     * 上传元数据。
     *
     * @param contentType 实际写入对象存储的内容类型
     * @param attachment  是否强制附件下载
     */
    public record UploadMeta(String contentType, boolean attachment) {
    }
}
