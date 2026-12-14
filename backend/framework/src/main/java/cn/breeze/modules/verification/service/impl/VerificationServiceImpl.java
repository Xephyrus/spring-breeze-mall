package cn.breeze.modules.verification.service.impl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.LocalFileProperties;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.LocalDataPathResolver;
import cn.breeze.common.utils.StringUtils;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.SerializableStream;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.dto.VerificationSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import cn.breeze.modules.verification.SliderImageUtil;
import cn.breeze.modules.verification.entity.dos.VerificationSource;
import cn.breeze.modules.verification.entity.dto.VerificationDTO;
import cn.breeze.modules.verification.entity.enums.VerificationEnums;
import cn.breeze.modules.verification.entity.enums.VerificationSourceEnum;
import cn.breeze.modules.verification.service.VerificationService;
import cn.breeze.modules.verification.service.VerificationSourceService;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Random;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 认证处理类
 *
 * @author Chopper
 * @version v1.0
 * 2020-11-17 14:59
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VerificationServiceImpl implements VerificationService {

    private final VerificationSourceService verificationSourceService;

    private final Cache<Object> cache;

    private final SettingService settingService;

    private final LocalFileProperties localFileProperties;

    /**
     * 获取验证码设置（优先从系统设置读取，若未配置则使用默认设置）
     */
    private VerificationSetting getVerificationSetting() {
        if (settingService != null) {
            try {
                Setting setting = settingService.get(SettingEnum.VERIFICATION_SETTING.name());
                if (setting != null && Strings.isNotBlank(setting.getSettingValue())) {
                    return JsonUtil.parseObject(setting.getSettingValue(), VerificationSetting.class);
                }
            } catch (Exception e) {
                log.error("获取验证码系统设置失败，使用默认配置", e);
            }
        }
        return new VerificationSetting();
    }

    /**
     * 创建校验
     *
     * @return 验证码参数
     */
    @Override
    public Map<String, Object> createVerification(VerificationEnums verificationEnums, String uuid) {

        if (uuid == null) {
            throw new ServiceException(ResultCode.ILLEGAL_REQUEST_ERROR);
        }

        // 获取验证码配置
        VerificationDTO verificationDTO = verificationSourceService.getVerificationCache();

        List<VerificationSource> verificationResources = verificationDTO.getVerificationResources();
        List<VerificationSource> verificationSlider = verificationDTO.getVerificationSlider();

        if (verificationResources == null
                || verificationResources.isEmpty()
                || verificationSlider == null
                || verificationSlider.isEmpty()) {
            throw new ServiceException(
                    ResultCode.ERROR, "验证码资源未配置：请向 breeze_verification_source 写入 RESOURCE/SLIDER 图片后重试");
        }

        Random random = new Random();
        // 随机选择需要切的图下标
        int resourceNum = random.nextInt(verificationResources.size());
        // 随机选择剪切模版下标
        int sliderNum = random.nextInt(verificationSlider.size());

        // 随机选择需要切的图片地址
        String originalResource = verificationResources.get(resourceNum).getResource();
        // 随机选择剪切模版图片地址
        String sliderResource = verificationSlider.get(sliderNum).getResource();
        // 干扰块
        String interfereResource = verificationSlider
                .get(sliderNum == verificationSlider.size() - 1 ? sliderNum - 1 : sliderNum + 1)
                .getResource();

        try {
            VerificationSetting verificationSetting = getVerificationSetting();
            // 获取缓存中的资源
            SerializableStream originalFile = getInputStream(originalResource);
            SerializableStream sliderFile = getInputStream(sliderResource);
            SerializableStream interfereSliderFile =
                    verificationSetting.getInterfereNum() > 0 ? getInputStream(interfereResource) : null;
            // 生成数据
            Map<String, Object> resultMap = SliderImageUtil.pictureTemplatesCut(
                    sliderFile,
                    interfereSliderFile,
                    originalFile,
                    verificationSetting.getWatermark(),
                    verificationSetting.getInterfereNum());
            // 生成验证参数 有效时间
            cache.put(
                    cacheKey(verificationEnums, uuid),
                    resultMap.get("randomX"),
                    verificationSetting.getEffectiveTime());
            resultMap.put("key", cacheKey(verificationEnums, uuid));
            resultMap.put("effectiveTime", verificationSetting.getEffectiveTime());
            // 移除横坐标移动距离
            resultMap.remove("randomX");
            return resultMap;
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("生成验证码失败", e);
            throw new ServiceException(ResultCode.ERROR);
        }
    }

    /**
     * 根据网络地址，获取源文件
     * 这里简单说一下，这里是将不可序列化的inputstream序列化对象，存入redis缓存
     *
     * @param originalResource
     * @return
     */
    private SerializableStream getInputStream(String originalResource) throws Exception {

        Object object = cache.get(CachePrefix.VERIFICATION_IMAGE.getPrefix() + originalResource);
        if (object != null) {
            // 缓存里可能是不同版本的序列化结果：新值反序列化为实体，历史值是普通 JSON 对象。
            // 统一按 Map 读（换序列化器后旧值走「普通 JSON」兜底，得到的就是 Map）。
            if (object instanceof Map<?, ?> cachedJson) {
                Object base64Value = cachedJson.get("base64");
                String base64 = base64Value == null ? null : String.valueOf(base64Value);
                if (base64 != null) {
                    SerializableStream stream = new SerializableStream();
                    stream.setBase64(base64);
                    return stream;
                }
            } else if (object instanceof SerializableStream) {
                return (SerializableStream) object;
            } else {
                log.warn(
                        "Unexpected cache object type: {}, clearing cache for key: {}",
                        object.getClass().getName(),
                        CachePrefix.VERIFICATION_IMAGE.getPrefix() + originalResource);
                // 清除异常的缓存数据
                cache.remove(CachePrefix.VERIFICATION_IMAGE.getPrefix() + originalResource);
            }
        }
        if (StringUtils.isNotEmpty(originalResource)) {
            InputStream inputStream = openResourceStream(originalResource);
            SerializableStream serializableStream = new SerializableStream(inputStream);
            cache.put(CachePrefix.VERIFICATION_IMAGE.getPrefix() + originalResource, serializableStream);
            return serializableStream;
        }
        return null;
    }

    /**
     * 优先读本地文件（file://、/files/**），避免依赖浏览器不可用的本地协议或自调用 HTTP。
     */
    private InputStream openResourceStream(String resource) throws Exception {
        Path localFile = resolveLocalFile(resource);
        if (localFile != null && Files.isRegularFile(localFile)) {
            return Files.newInputStream(localFile);
        }
        URL url = URI.create(resource).toURL();
        return url.openStream();
    }

    private Path resolveLocalFile(String resource) {
        if (Strings.isBlank(resource)) {
            return null;
        }
        try {
            String uploadsPath = localFileProperties != null ? localFileProperties.getPath() : "data/uploads";
            Path uploadsRoot = LocalDataPathResolver.resolveExistingDir(uploadsPath);
            Path verificationRoot = LocalDataPathResolver.resolveVerificationDir(uploadsPath);

            if (resource.startsWith("file:")) {
                Path filePath = Paths.get(URI.create(resource)).toAbsolutePath().normalize();
                if (Files.isRegularFile(filePath)) {
                    return filePath;
                }
                Path fileName = filePath.getFileName();
                String name = fileName == null ? "" : fileName.toString();
                Path underVerification = verificationRoot.resolve(name);
                if (Files.isRegularFile(underVerification)) {
                    return underVerification;
                }
                return filePath;
            }

            String filesPrefix = "/files/";
            int idx = resource.indexOf(filesPrefix);
            if (idx >= 0) {
                String relative = resource.substring(idx + filesPrefix.length());
                if (relative.startsWith("verification/")) {
                    String name = relative.substring(relative.lastIndexOf('/') + 1);
                    Path underVerification = verificationRoot.resolve(name);
                    if (Files.isRegularFile(underVerification)) {
                        return underVerification;
                    }
                }
                Path underUploads = uploadsRoot.resolve(relative).normalize();
                if (Files.isRegularFile(underUploads)) {
                    return underUploads;
                }
            }

            // 兼容历史相对路径 verification/xxx
            if (resource.startsWith("verification/") || resource.startsWith("data/verification/")) {
                String name = resource.substring(resource.lastIndexOf('/') + 1);
                Path underVerification = verificationRoot.resolve(name);
                if (Files.isRegularFile(underVerification)) {
                    return underVerification;
                }
                return uploadsRoot.resolve("verification").resolve(name).normalize();
            }

            // Windows 绝对路径（无 file:// 前缀）
            if (resource.length() > 2
                    && resource.charAt(1) == ':'
                    && (resource.charAt(2) == '/' || resource.charAt(2) == '\\')) {
                Path winPath = Paths.get(resource).toAbsolutePath().normalize();
                if (Files.isRegularFile(winPath)) {
                    return winPath;
                }
            }
        } catch (Exception e) {
            log.debug("resolve local verification resource failed: {}", resource, e);
        }
        return null;
    }

    /**
     * 预校验图片 用于前端回显
     *
     * @param xPos              X轴移动距离
     * @param verificationEnums 验证key
     * @return 验证是否成功
     */
    @Override
    public boolean preCheck(Integer xPos, String uuid, VerificationEnums verificationEnums) {
        Integer randomX = cache.get(cacheKey(verificationEnums, uuid));
        if (randomX == null) {
            throw new ServiceException(ResultCode.VERIFICATION_CODE_INVALID);
        }
        log.debug("{}{}", randomX, xPos);
        VerificationSetting verificationSetting = getVerificationSetting();
        // 验证结果正确 && 删除标记成功
        if (xPos != null
                && Math.abs(randomX - xPos) < verificationSetting.getFaultTolerant()
                && cache.remove(cacheKey(verificationEnums, uuid))) {
            // 验证成功，则记录验证结果 验证有效时间与验证码创建有效时间一致
            cache.put(cacheResult(verificationEnums, uuid), true, verificationSetting.getEffectiveTime());
            return true;
        }
        cache.remove(cacheKey(verificationEnums, uuid));
        return false;
    }

    /**
     * 验证码校验
     *
     * @param uuid              用户标识
     * @param verificationEnums 验证key
     * @return 验证是否成功
     */
    @Override
    public boolean check(String uuid, VerificationEnums verificationEnums) {
        VerificationSetting verificationSetting = getVerificationSetting();
        // 本地 all-in-one 验收环境可通过配置跳过登录滑块，普通部署默认关闭。
        if (VerificationEnums.LOGIN.equals(verificationEnums)
                && Boolean.TRUE.equals(verificationSetting.getLoginBypassEnabled())) {
            return true;
        }
        // 如果有校验标记，则返回校验结果
        if (Boolean.TRUE.equals(cache.remove(cacheResult(verificationEnums, uuid)))) {
            return true;
        }
        throw new ServiceException(ResultCode.VERIFICATION_CODE_INVALID);
    }

    /**
     * 生成缓存key 记录缓存需要验证的内容
     *
     * @param verificationEnums 验证码枚举
     * @param uuid              用户uuid
     * @return 缓存key
     */
    public static String cacheKey(VerificationEnums verificationEnums, String uuid) {
        return CachePrefix.VERIFICATION_KEY.getPrefix() + verificationEnums.name() + uuid;
    }

    /**
     * 生成缓存key 记录缓存验证的结果
     *
     * @param verificationEnums 验证码枚举
     * @param uuid              用户uuid
     * @return 缓存key
     */
    public static String cacheResult(VerificationEnums verificationEnums, String uuid) {
        return CachePrefix.VERIFICATION_RESULT.getPrefix() + verificationEnums.name() + uuid;
    }

    @Override
    public Boolean checkCreateVerification(String type, String filePath) {
        if (Strings.isBlank(type) || Strings.isBlank(filePath)) {
            throw new ServiceException(ResultCode.ILLEGAL_REQUEST_ERROR);
        }

        // 获取验证码配置
        VerificationDTO verificationDTO = verificationSourceService.getVerificationCache();

        List<VerificationSource> verificationResources = verificationDTO.getVerificationResources();

        List<VerificationSource> verificationSlider = verificationDTO.getVerificationSlider();

        // 配置缺失时给出明确业务错误：原来直接 get(0)，未配置验证码图片就是 NPE → 500
        if (verificationResources == null
                || verificationResources.isEmpty()
                || verificationSlider == null
                || verificationSlider.isEmpty()) {
            throw new ServiceException(ResultCode.VERIFICATION_EXIST);
        }

        // 随机选择需要切的图片地址
        String originalResource = verificationResources.get(0).getResource();
        // 随机选择剪切模版图片地址
        String sliderResource = verificationSlider.get(0).getResource();

        if (VerificationSourceEnum.RESOURCE.name().equals(type)) {
            originalResource = filePath;
        } else if (VerificationSourceEnum.SLIDER.name().equals(type)) {
            sliderResource = filePath;
        }

        try {
            // 获取缓存中的资源
            SerializableStream originalFile = getInputStream(originalResource);
            SerializableStream sliderFile = getInputStream(sliderResource);
            VerificationSetting verificationSetting = getVerificationSetting();
            // 生成数据
            SliderImageUtil.pictureTemplatesCut(
                    sliderFile,
                    sliderFile,
                    originalFile,
                    verificationSetting.getWatermark(),
                    verificationSetting.getInterfereNum());
        } catch (Exception e) {
            throw new ServiceException("当前图片不符合规则，请上传正确格式的图片！");
        }
        return true;
    }
}
