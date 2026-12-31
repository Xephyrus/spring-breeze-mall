package cn.breeze.modules.wxchannels.serviceimpl;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import cn.breeze.modules.wxchannels.entity.dto.WxChannelsSetting;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 视频号同步接口失败时必须向调用方抛错，不能把同步失败当成成功继续执行。
 */
class WxChannelsApiServiceImplTest {

    private HttpServer server;
    private ExecutorService executor;
    private WxChannelsApiServiceImpl service;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/token", exchange -> write(exchange, 200, "{\"access_token\":\"token-1\"}"));
        server.createContext("/goods/inventory/update", exchange -> write(exchange, 502, "bad gateway"));
        server.createContext("/goods/status/update", exchange -> write(exchange, 502, "bad gateway"));
        executor = Executors.newCachedThreadPool();
        server.setExecutor(executor);
        server.start();
        String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();

        WxChannelsSetting setting = new WxChannelsSetting();
        setting.setAppId("app-id");
        setting.setAppSecret("app-secret");
        setting.setApiBase(baseUrl);
        setting.setTokenUrl(baseUrl + "/token");
        Setting stored = new Setting();
        stored.setSettingValue(JsonUtil.toJson(setting));
        SettingService settingService = mock(SettingService.class);
        when(settingService.get(SettingEnum.WX_CHANNELS.name())).thenReturn(stored);
        service = new WxChannelsApiServiceImpl(settingService);
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    @Test
    void updateInventoryPropagatesUpstreamFailure() {
        assertThatThrownBy(() -> service.updateInventory("sku-1", 1))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("502");
    }

    @Test
    void changeStatusPropagatesUpstreamFailure() {
        assertThatThrownBy(() -> service.changeStatus("goods-1", "APPROVED"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("502");
    }

    private static void write(com.sun.net.httpserver.HttpExchange exchange, int status, String body)
            throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
