package cn.breeze.modules.file.plugin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.breeze.common.properties.LocalFileProperties;
import cn.breeze.modules.file.plugin.impl.LocalFilePlugin;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

class FilePluginFactoryTest {

    @TempDir
    Path tempDir;

    /**
     * 验证缺少对象存储配置时使用本地文件存储。
     */
    @Test
    void filePluginShouldUseLocalStorageWhenOssSettingMissing() throws Exception {
        SettingService settingService = mock(SettingService.class);
        when(settingService.get(SettingEnum.OSS_SETTING.name())).thenReturn(null);

        LocalFileProperties localFileProperties = new LocalFileProperties();
        localFileProperties.setPath(tempDir.toString());
        localFileProperties.setUrlPrefix("/files");

        FilePluginFactory factory = new FilePluginFactory(null, null);
        ReflectionTestUtils.setField(factory, "settingService", settingService);
        ReflectionTestUtils.setField(factory, "localFileProperties", localFileProperties);

        FilePlugin plugin = factory.filePlugin();
        String url = plugin.inputStreamUpload(
                new ByteArrayInputStream("default".getBytes(StandardCharsets.UTF_8)), "default/a.txt", "text/plain");

        assertInstanceOf(LocalFilePlugin.class, plugin);
        assertEquals("/files/default/a.txt", url);
        assertEquals("default", Files.readString(tempDir.resolve("default/a.txt")));
    }
}
