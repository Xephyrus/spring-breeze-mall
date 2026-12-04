package cn.lili.modules.file.plugin;

import cn.lili.modules.file.entity.enums.OssEnum;

import java.io.InputStream;
import java.util.List;

/**
 * 文件插件接口
 *
 * @author Chopper
 */
public interface FilePlugin {


    /**
     * 插件名称
     */
    OssEnum pluginName();

    /**
     * 文件路径上传
     *
     * @param filePath
     * @param key
     * @return
     */
    String pathUpload(String filePath, String key);

    /**
     * 文件流上传
     *
     * @param inputStream
     * @param key
     * @return
     */
    default String inputStreamUpload(InputStream inputStream, String key) {
        return inputStreamUpload(inputStream, key, "application/octet-stream");
    }

    /**
     * 文件流上传（携带内容类型）
     *
     * @param inputStream 文件流
     * @param key         文件key
     * @param contentType 文件类型
     * @return 文件访问地址
     */
    String inputStreamUpload(InputStream inputStream, String key, String contentType);

    /**
     * 文件流上传（携带内容类型与「是否强制附件下载」）。
     *
     * <p>为什么要有这个参数：对象存储（OSS/COS/OBS/MinIO）由存储服务直接返回文件，
     * 后端加不了响应头。SVG 是可执行文档，必须在**上传时**就把
     * {@code Content-Disposition: attachment} 写进对象元数据，直接访问才会变成下载。
     * 做成必实现方法（而不是带默认实现的便利方法），避免某个插件悄悄忽略该策略。
     *
     * @param inputStream 文件流
     * @param key         文件key
     * @param contentType 文件类型
     * @param attachment  true-强制附件下载
     * @return 文件访问地址
     */
    String inputStreamUpload(InputStream inputStream, String key, String contentType, boolean attachment);


    /**
     * 删除文件
     *
     * @param key
     */
    void deleteFile(List<String> key);

}
