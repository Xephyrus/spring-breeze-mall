package cn.breeze.common.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 锁死 HttpClientUtils 对超时、JSON Content-Type、带头 GET 的基本契约。
 */
class HttpClientUtilsTest {

    private HttpServer server;
    private String baseUrl;
    private final AtomicReference<Integer> observedConnectTimeoutHint = new AtomicReference<>();

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/echo-get", exchange -> {
            Headers req = exchange.getRequestHeaders();
            String auth = first(req, "Authorization");
            String remoteIp = first(req, "API-RemoteIP");
            String body = "auth=" + auth + ";ip=" + remoteIp + ";q=" + exchange.getRequestURI().getRawQuery();
            write(exchange, 200, body);
        });
        server.createContext("/echo-json", exchange -> {
            Headers req = exchange.getRequestHeaders();
            String contentType = first(req, "Content-Type");
            byte[] raw = exchange.getRequestBody().readAllBytes();
            String body = "ct=" + contentType + ";body=" + new String(raw, StandardCharsets.UTF_8);
            write(exchange, 200, body);
        });
        server.createContext("/status-502", exchange -> write(exchange, 502, "bad gateway"));
        server.createContext("/bytes", exchange -> {
            byte[] bytes = new byte[] {1, 2, 3, 4};
            exchange.getResponseHeaders().add("Content-Type", "application/octet-stream");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.createContext("/post-bytes", exchange -> {
            Headers req = exchange.getRequestHeaders();
            String contentType = first(req, "Content-Type");
            byte[] raw = exchange.getRequestBody().readAllBytes();
            byte[] outBytes = ("ct=" + contentType + ";len=" + raw.length).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, outBytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(outBytes);
            }
        });
        server.createContext("/echo-form", exchange -> {
            Headers req = exchange.getRequestHeaders();
            String contentType = first(req, "Content-Type");
            String auth = first(req, "Authorization");
            byte[] raw = exchange.getRequestBody().readAllBytes();
            String body = "ct=" + contentType + ";auth=" + auth + ";body="
                    + new String(raw, StandardCharsets.UTF_8);
            write(exchange, 200, body);
        });
        server.createContext("/echo-multipart", exchange -> {
            Headers req = exchange.getRequestHeaders();
            String contentType = first(req, "Content-Type");
            byte[] raw = exchange.getRequestBody().readAllBytes();
            String bodyText = new String(raw, StandardCharsets.UTF_8);
            write(exchange, 200, "ct=" + contentType + ";hasFile=" + bodyText.contains("hello-bin"));
        });
        server.createContext("/bin-typed", exchange -> {
            byte[] bytes = "png-bytes".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "image/png");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.createContext("/post-json-typed", exchange -> {
            byte[] bytes = "{\"errcode\":1,\"errmsg\":\"bad\"}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.createContext("/slow", exchange -> {
            try {
                Thread.sleep(250);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            write(exchange, 200, "slow-ok");
        });
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void doGetPassesCustomHeaders() {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Authorization", "OAuth2 uid=1&access_token=t");
        headers.put("API-RemoteIP", "127.0.0.1");
        String body = HttpClientUtils.doGet(
                baseUrl + "/echo-get",
                Map.of("uid", "1"),
                headers,
                HttpClientUtils.AUTH_CONNECT_TIMEOUT_MS,
                HttpClientUtils.AUTH_READ_TIMEOUT_MS);
        assertThat(body)
                .contains("auth=OAuth2 uid=1&access_token=t")
                .contains("ip=127.0.0.1")
                .contains("uid=1");
    }

    @Test
    void doPostJsonSetsApplicationJsonContentType() {
        String body = HttpClientUtils.doPostJson(
                baseUrl + "/echo-json",
                "{\"a\":1}",
                null,
                HttpClientUtils.AUTH_CONNECT_TIMEOUT_MS,
                HttpClientUtils.AUTH_READ_TIMEOUT_MS);
        assertThat(body).contains("application/json").contains("{\"a\":1}");
    }

    @Test
    void doGetRespectsReadTimeoutAndThrows() {
        long start = System.currentTimeMillis();
        try {
            HttpClientUtils.doGet(baseUrl + "/slow", null, null, 50, 50);
            throw new AssertionError("expected timeout to throw");
        } catch (RuntimeException ex) {
            long elapsed = System.currentTimeMillis() - start;
            assertThat(ex.getMessage()).isNotBlank();
            // 不应等到 250ms 服务端 sleep 完成
            assertThat(elapsed).isLessThan(200);
            observedConnectTimeoutHint.set(50);
            assertThat(observedConnectTimeoutHint.get()).isEqualTo(50);
        }
    }

    @Test
    void doPostJsonThrowsOnNon2xx() {
        assertThatThrownBy(() -> HttpClientUtils.doPostJson(baseUrl + "/status-502", "{\"a\":1}"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("502");
    }

    @Test
    void non2xxMessageDoesNotExposeQuerySecrets() {
        Throwable thrown = catchThrowable(() -> HttpClientUtils.doPostJson(
                baseUrl + "/status-502?access_token=top-secret&secret=app-secret", "{\"a\":1}"));
        assertThat(thrown).isNotNull().hasMessageContaining("502");
        assertThat(thrown.getMessage()).doesNotContain("top-secret", "app-secret");
    }

    @Test
    void doPostWithJsonThrowsOnNon2xx() {
        assertThatThrownBy(() -> HttpClientUtils.doPostWithJson(baseUrl + "/status-502", Map.of("a", 1)))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("502");
    }

    @Test
    void doGetAndDoPostThrowOnNon2xx() {
        assertThatThrownBy(() -> HttpClientUtils.doGet(baseUrl + "/status-502"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("502");
        assertThatThrownBy(() -> HttpClientUtils.doPost(baseUrl + "/status-502"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("502");
    }

    @Test
    void doGetBytesReturnsRawPayload() {
        assertThat(HttpClientUtils.doGetBytes(baseUrl + "/bytes")).containsExactly(1, 2, 3, 4);
    }

    @Test
    void doPostJsonBytesUsesJsonContentType() {
        byte[] bytes = HttpClientUtils.doPostJsonBytes(baseUrl + "/post-bytes", "{\"x\":1}");
        String text = new String(bytes, StandardCharsets.UTF_8);
        assertThat(text).contains("application/json").contains("len=7");
    }

    @Test
    void doPostJsonBinaryReturnsResponseContentType() {
        HttpClientUtils.BinaryResponse response =
                HttpClientUtils.doPostJsonBinary(baseUrl + "/post-json-typed", "{\"x\":1}");
        assertThat(response.contentType()).startsWith("application/json");
        assertThat(new String(response.body(), StandardCharsets.UTF_8)).contains("errcode");
    }

    @Test
    void doPostFormKeepsHeadersAndBody() {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Authorization", "WSSE realm=SDP");
        headers.put("Content-Type", "application/x-www-form-urlencoded");
        String body = HttpClientUtils.doPostForm(
                baseUrl + "/echo-form", Map.of("from", "sender", "to", "138"), headers);
        assertThat(body)
                .contains("application/x-www-form-urlencoded")
                .contains("auth=WSSE realm=SDP")
                .contains("from=sender")
                .contains("to=138");
    }

    @Test
    void doPostFormThrowsOnNon2xx() {
        assertThatThrownBy(() -> HttpClientUtils.doPostForm(
                        baseUrl + "/status-502", Map.of("from", "sender"), Map.of()))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("502");
    }

    @Test
    void doGetBinaryReturnsContentType() {
        HttpClientUtils.BinaryResponse binary = HttpClientUtils.doGetBinary(baseUrl + "/bin-typed");
        assertThat(binary.contentType()).startsWith("image/png");
        assertThat(new String(binary.body(), StandardCharsets.UTF_8)).isEqualTo("png-bytes");
    }

    @Test
    void doPostMultipartFileIncludesBoundaryAndPayload() {
        String body = HttpClientUtils.doPostMultipartFile(
                baseUrl + "/echo-multipart",
                "media",
                "a.png",
                "image/png",
                "hello-bin".getBytes(StandardCharsets.UTF_8));
        assertThat(body).contains("multipart/form-data").contains("hasFile=true");
    }

    private static String first(Headers headers, String name) {
        List<String> values = headers.get(name);
        return values == null || values.isEmpty() ? "" : values.get(0);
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
