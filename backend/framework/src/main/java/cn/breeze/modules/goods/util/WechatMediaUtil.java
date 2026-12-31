package cn.breeze.modules.goods.util;

import cn.breeze.common.enums.ClientTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.HttpClientUtils;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.wechat.util.WechatAccessTokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

/**
 * 微信媒体工具
 *
 * @author Bulbasaur
 * @since 2021/5/19 8:02 下午
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WechatMediaUtil {
    private final WechatAccessTokenUtil wechatAccessTokenUtil;

    /**
     * 上传多媒体数据到微信服务器
     *
     * @param mediaFileUrl 来自网络上面的媒体文件地址
     * @return
     */
    public String uploadMedia(String type, String mediaFileUrl) {
        // 获取token
        String accessToken = wechatAccessTokenUtil.cgiAccessToken(ClientTypeEnum.WECHAT_MP);
        /*
         * 上传媒体文件到微信服务器需要请求的地址
         */
        String MEDIA_URL = "https://api.weixin.qq.com/cgi-bin/media/upload?access_token=ACCESS_TOKEN&type=TYPE";

        String resultStr = null;
        // 拼装url地址
        String mediaStr = MEDIA_URL.replace("ACCESS_TOKEN", accessToken).replace("TYPE", type);
        try {
            HttpClientUtils.BinaryResponse media = HttpClientUtils.doGetBinary(mediaFileUrl);
            String contentType = media.contentType();
            String fileExt = judgeType(contentType);
            String filename = System.currentTimeMillis() + fileExt;
            resultStr = HttpClientUtils.doPostMultipartFile(
                    mediaStr, "media", filename, contentType, media.body());
        } catch (Exception e) {
            log.error("微信媒体上传失败", e);
        }
        assert resultStr != null;
        JsonNode jsonObject = JsonUtil.parseTree(resultStr);
        log.info("微信媒体上传:" + jsonObject);
        // 判断是否传递成功，如果token过期则重新获取
        int errcode = jsonObject.path("errcode").asInt();
        if (errcode == 40001) {
            wechatAccessTokenUtil.removeAccessToken(ClientTypeEnum.WECHAT_MP);
            return this.uploadMedia(type, mediaFileUrl);
        } else if (errcode != 0) {
            throw new ServiceException(jsonObject.path("errmsg").asString(null));
        } else {
            return jsonObject.path("media_id").asString(null);
        }
    }

    /**
     * 通过传过来的contentType判断是哪一种类型
     *
     * @param contentType 获取来自连接的contentType
     * @return
     */
    public String judgeType(String contentType) {
        String fileExt = "";
        // Content-Type 可能带 charset，取主类型比对
        String normalized = contentType == null ? "" : contentType.split(";", 2)[0].trim();
        switch (normalized) {
            case "image/png":
                fileExt = ".png";
                break;
            case "image/jpeg":
                fileExt = ".jpeg";
                break;
            case "image/jpg":
                fileExt = ".jpg";
                break;
            default:
                throw new ServiceException(ResultCode.IMAGE_FILE_EXT_ERROR);
        }
        return fileExt;
    }
}
