package cn.breeze.modules.verification.service.impl;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.breeze.cache.Cache;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.LocalFileProperties;
import cn.breeze.modules.system.service.SettingService;
import cn.breeze.modules.verification.entity.dto.VerificationDTO;
import cn.breeze.modules.verification.service.VerificationSourceService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 验证码配置缺失时的错误语义。
 *
 * <p>`checkCreateVerification` 需要从配置里取「底图」和「滑块模板」两张图。
 * 原来直接 `get(0)`：管理员没配图、或配置被清空时，抛的是 `IndexOutOfBoundsException`，
 * 前端只看到 500，运维也不知道是「没配验证码图片」。
 *
 * <p>这里把两种情况固化成**明确业务错误**，避免和真正的服务故障混在一起：
 * 资源列表为空、滑块列表为空。
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class VerificationServiceImplConfigGuardTest {

    private VerificationSourceService verificationSourceService;
    private VerificationServiceImpl service;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        verificationSourceService = mock(VerificationSourceService.class);
        service = new VerificationServiceImpl(
                verificationSourceService,
                mock(Cache.class),
                mock(SettingService.class),
                mock(LocalFileProperties.class));
    }

    @DisplayName("资源图未配置：给业务错误，而不是下标越界")
    @Test
    void missingResourcesReportsBusinessError() {
        VerificationDTO dto = new VerificationDTO();
        dto.setVerificationResources(List.of());
        dto.setVerificationSlider(List.of());
        when(verificationSourceService.getVerificationCache()).thenReturn(dto);

        assertThatThrownBy(() -> service.checkCreateVerification("RESOURCE", "/tmp/a.png"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.VERIFICATION_EXIST.message());
    }

    @DisplayName("滑块模板未配置：同样给业务错误")
    @Test
    void missingSliderReportsBusinessError() {
        VerificationDTO dto = new VerificationDTO();
        dto.setVerificationResources(List.of(new cn.breeze.modules.verification.entity.dos.VerificationSource()));
        dto.setVerificationSlider(List.of());
        when(verificationSourceService.getVerificationCache()).thenReturn(dto);

        assertThatThrownBy(() -> service.checkCreateVerification("SLIDER", "/tmp/a.png"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.VERIFICATION_EXIST.message());
    }

    @DisplayName("类型或文件路径为空：仍然是原来的参数校验错误")
    @Test
    void blankArgumentsAreRejected() {
        assertThatThrownBy(() -> service.checkCreateVerification("", "/tmp/a.png"))
                .isInstanceOf(ServiceException.class);
        assertThatThrownBy(() -> service.checkCreateVerification("RESOURCE", ""))
                .isInstanceOf(ServiceException.class);
    }
}
