package cn.breeze.modules.wechat.util;

import cn.breeze.cache.Cache;
import cn.breeze.common.enums.ClientTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.HttpClientUtils;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.message.entity.dos.ShortLink;
import cn.breeze.modules.message.service.ShortLinkService;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

/**
 * 微信小程序码 / URL Link 工具。出站 HTTP 统一走 {@link HttpClientUtils}。
 *
 * @author Chopper
 * @version v1.0
 * 2020-12-10 19:25
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WechatMpCodeUtil {

    private static final String UN_LIMIT_API = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token=";
    private static final String CREATE_QR_CODE = "https://api.weixin.qq.com/cgi-bin/wxaapp/createwxaqrcode?access_token=";
    private static final String URL_LINK_API = "https://api.weixin.qq.com/wxa/generate_urllink?access_token=";
    private static final String MP_URL_LINK_CACHE_PREFIX = "MP_URL_LINK:";

    private final WechatAccessTokenUtil wechatAccessTokenUtil;
    private final ShortLinkService shortLinkService;
    private final Cache<Object> cache;

    /**
     * 小程序 URL Link 打开版本：release / trial / develop / auto（依次尝试）
     */
    @Value("${breeze.wechat.mp.url-link-env-version:auto}")
    private String urlLinkEnvVersion;

    /**
     * 生成分享二维码
     *
     * @param path 路径
     * @return Base64 图片
     */
    public String createQrCode(String path) {
        try {
            String accessToken = wechatAccessTokenUtil.cgiAccessToken(ClientTypeEnum.WECHAT_MP);
            Map<String, Object> params = new HashMap<>(4);
            params.put("path", path);
            params.put("width", 430);
            byte[] bytes = requireQrImage(HttpClientUtils.doPostJsonBinary(
                    CREATE_QR_CODE + accessToken, JsonUtil.toJson(params)));
            return Base64.getEncoder().encodeToString(bytes);
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("生成二维码错误：", e);
            throw new ServiceException(ResultCode.WECHAT_QRCODE_ERROR);
        }
    }

    /**
     * 生成不限制小程序码
     *
     * @param page  页面
     * @param scene 场景参数
     * @return Base64 图片
     */
    public String createCode(String page, String scene) {
        try {
            ShortLink shortLink = new ShortLink();
            shortLink.setOriginalParams(scene);
            List<ShortLink> shortLinks = shortLinkService.queryShortLinks(shortLink);
            if (!shortLinks.isEmpty()) {
                shortLink = shortLinks.get(0);
            } else {
                shortLink.setOriginalParams(scene);
                shortLinkService.save(shortLink);
                shortLink = shortLinkService.queryShortLinks(shortLink).get(0);
            }
            String accessToken = wechatAccessTokenUtil.cgiAccessToken(ClientTypeEnum.WECHAT_MP);
            Map<String, Object> params = new HashMap<>(4);
            params.put("page", page);
            params.put("scene", shortLink.getId());
            params.put("width", "280");
            byte[] bytes = requireQrImage(HttpClientUtils.doPostJsonBinary(
                    UN_LIMIT_API + accessToken, JsonUtil.toJson(params)));
            return Base64.getEncoder().encodeToString(bytes);
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("生成二维码错误：", e);
            throw new ServiceException(ResultCode.WECHAT_QRCODE_ERROR);
        }
    }

    /**
     * 微信小程序码接口错误时也可能返回 HTTP 200 + JSON；只有图片响应才允许交给前端当图片使用。
     */
    static byte[] requireQrImage(HttpClientUtils.BinaryResponse response) {
        byte[] body = response == null || response.body() == null ? new byte[0] : response.body();
        if (isImageResponse(response == null ? null : response.contentType(), body)) {
            return body;
        }
        String text = new String(body, StandardCharsets.UTF_8);
        String errmsg = null;
        try {
            JsonNode json = JsonUtil.parseTree(text);
            if (json != null) {
                errmsg = JsonUtil.getText(json, "errmsg");
            }
        } catch (Exception ignored) {
            // 非 JSON 的错误正文按通用二维码错误处理
        }
        if (Strings.isNotBlank(errmsg)) {
            throw new ServiceException(ResultCode.WECHAT_QRCODE_ERROR, errmsg);
        }
        log.error(
                "微信小程序码响应不是图片：contentType={}，bodyLength={}",
                response == null ? null : response.contentType(),
                body.length);
        throw new ServiceException(ResultCode.WECHAT_QRCODE_ERROR);
    }

    private static boolean isImageResponse(String contentType, byte[] body) {
        if (body.length == 0) {
            return false;
        }
        String normalized = contentType == null
                ? ""
                : contentType.split(";", 2)[0].trim().toLowerCase(Locale.ROOT);
        if (normalized.startsWith("image/")) {
            return true;
        }
        if (body.length >= 8
                && (body[0] & 0xFF) == 0x89
                && (body[1] & 0xFF) == 0x50
                && (body[2] & 0xFF) == 0x4E
                && (body[3] & 0xFF) == 0x47) {
            return true;
        }
        return body.length >= 3
                && (body[0] & 0xFF) == 0xFF
                && (body[1] & 0xFF) == 0xD8
                && (body[2] & 0xFF) == 0xFF;
    }

    /**
     * 生成小程序 URL Link（wxmpurl.cn）
     *
     * @param path  页面路径，如 pages/product/goods
     * @param query 页面参数，如 id=1&goodsId=2
     * @return 小程序短链，失败返回 null
     */
    public String createUrlLink(String path, String query) {
        if (Strings.isBlank(path)) {
            return null;
        }
        String normalizedPath = path.startsWith("/") ? path.substring(1) : path;
        String normalizedQuery = Strings.blankToDefault(query, "");
        String cacheKey = MP_URL_LINK_CACHE_PREFIX + normalizedPath + "?" + normalizedQuery;
        try {
            String cached = cache.getString(cacheKey);
            if (Strings.isNotBlank(cached)) {
                return cached;
            }
        } catch (Exception e) {
            log.warn("读取小程序 URL Link 缓存失败", e);
        }
        try {
            String urlLink = requestUrlLink(normalizedPath, normalizedQuery);
            if (Strings.isNotBlank(urlLink)) {
                cache.put(cacheKey, urlLink, 29L, TimeUnit.DAYS);
                return urlLink;
            }
        } catch (Exception e) {
            log.error("生成小程序 URL Link 异常", e);
        }
        return null;
    }

    private String requestUrlLink(String normalizedPath, String normalizedQuery) {
        String accessToken = wechatAccessTokenUtil.cgiAccessToken(ClientTypeEnum.WECHAT_MP);
        if (Strings.isBlank(accessToken)) {
            return null;
        }
        for (String envVersion : resolveUrlLinkEnvVersions()) {
            String urlLink = doCreateUrlLink(accessToken, normalizedPath, normalizedQuery, envVersion);
            if (Strings.isNotBlank(urlLink)) {
                log.info("生成小程序 URL Link 成功，env_version={}", envVersion);
                return urlLink;
            }
        }
        return null;
    }

    private String[] resolveUrlLinkEnvVersions() {
        if (Strings.isBlank(urlLinkEnvVersion) || "auto".equalsIgnoreCase(urlLinkEnvVersion.trim())) {
            return new String[] {"release", "trial", "develop"};
        }
        return new String[] {urlLinkEnvVersion.trim()};
    }

    private String doCreateUrlLink(
            String accessToken, String normalizedPath, String normalizedQuery, String envVersion) {
        try {
            Map<String, Object> params = new HashMap<>(8);
            params.put("path", normalizedPath);
            if (Strings.isNotBlank(normalizedQuery)) {
                params.put("query", normalizedQuery);
            }
            params.put("expire_type", 1);
            params.put("expire_interval", 30);
            params.put("env_version", envVersion);
            String response = HttpClientUtils.doPostWithJson(URL_LINK_API + accessToken, params);
            if (Strings.isBlank(response)) {
                log.error("生成小程序 URL Link 失败：微信接口无响应，env_version={}", envVersion);
                return null;
            }
            JsonNode json = JsonUtil.parseTree(response);
            Integer errcode = JsonUtil.getInt(json, "errcode");
            String urlLink = JsonUtil.getText(json, "url_link");
            if (errcode != null && errcode == 0 && Strings.isNotBlank(urlLink)) {
                return urlLink;
            }
            log.error("生成小程序 URL Link 失败，env_version={}，微信返回：{}", envVersion, response);
        } catch (Exception e) {
            log.error("生成小程序 URL Link 异常，env_version={}", envVersion, e);
        }
        return null;
    }
}
