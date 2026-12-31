package cn.breeze.common.utils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.SequenceInputStream;
import java.net.URI;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLHandshakeException;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.NoHttpResponseException;
import org.apache.http.client.HttpRequestRetryHandler;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.routing.HttpRoute;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.LayeredConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.AbstractHttpEntity;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.util.EntityUtils;

/**
 * 出站 HTTP 统一入口（Apache HttpClient 连接池）。
 *
 * <p>超时约定：
 * <ul>
 *   <li>Auth / 原 {@code new HttpUtils()}：{@link #AUTH_CONNECT_TIMEOUT_MS}/{@link #AUTH_READ_TIMEOUT_MS}
 *       （对齐原 xkcoding {@code HttpConfig.DEFAULT_TIMEOUT}=3000）</li>
 *   <li>原静态 JSON POST：{@link #LONG_CONNECT_TIMEOUT_MS}/{@link #LONG_READ_TIMEOUT_MS}</li>
 *   <li>无显式超时的 {@link #doGet(String, Map)}：沿用连接池默认 60s（地区等存量调用）</li>
 * </ul>
 */
@Slf4j
public class HttpClientUtils {

    /** 对齐原 xkcoding HttpConfig.DEFAULT_TIMEOUT */
    public static final int AUTH_CONNECT_TIMEOUT_MS = 3000;

    /** 对齐原 xkcoding HttpConfig.DEFAULT_TIMEOUT */
    public static final int AUTH_READ_TIMEOUT_MS = 3000;

    /** 对齐原 HttpUtils.HTTP_CONN_TIMEOUT */
    public static final int LONG_CONNECT_TIMEOUT_MS = 100_000;

    /** 对齐原 HttpUtils.HTTP_SOCKET_TIMEOUT */
    public static final int LONG_READ_TIMEOUT_MS = 100_000;

    private static CloseableHttpClient httpClient = null;

    static final int CONNECTION_REQUEST_TIMEOUT = 30000;
    static final int CONNECT_TIMEOUT = 60000;
    static final int SOCKET_TIMEOUT = 60000;
    static final int MAX_TOTAL = 500;
    static final int MAX_PER_ROUTE = 100;
    static final String DETAIL_HOST_NAME = "http://www.baidu.com";
    static final int DETAIL_PORT = 80;
    static final int DETAIL_MAX_PER_ROUTE = 100;

    private static synchronized CloseableHttpClient getHttpClient() {
        if (null == httpClient) {
            httpClient = init();
        }
        return httpClient;
    }

    private static CloseableHttpClient init() {
        ConnectionSocketFactory plainsf = PlainConnectionSocketFactory.getSocketFactory();
        LayeredConnectionSocketFactory sslsf = SSLConnectionSocketFactory.getSocketFactory();
        Registry<ConnectionSocketFactory> registry = RegistryBuilder.<ConnectionSocketFactory>create()
                .register("http", plainsf)
                .register("https", sslsf)
                .build();
        PoolingHttpClientConnectionManager cm = new PoolingHttpClientConnectionManager(registry);
        cm.setMaxTotal(MAX_TOTAL);
        cm.setDefaultMaxPerRoute(MAX_PER_ROUTE);

        HttpHost httpHost = new HttpHost(DETAIL_HOST_NAME, DETAIL_PORT);
        cm.setMaxPerRoute(new HttpRoute(httpHost), DETAIL_MAX_PER_ROUTE);

        HttpRequestRetryHandler httpRequestRetryHandler = (exception, executionCount, context) -> {
            if (executionCount >= 2) {
                return false;
            }
            if (exception instanceof NoHttpResponseException) {
                return true;
            }
            if (exception instanceof SSLHandshakeException) {
                return false;
            }
            if (exception instanceof InterruptedIOException) {
                return false;
            }
            if (exception instanceof UnknownHostException) {
                return false;
            }
            if (exception instanceof SSLException) {
                return false;
            }
            HttpClientContext clientContext = HttpClientContext.adapt(context);
            HttpRequest request = clientContext.getRequest();
            return !(request instanceof HttpEntityEnclosingRequest);
        };

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectionRequestTimeout(CONNECTION_REQUEST_TIMEOUT)
                .setConnectTimeout(CONNECT_TIMEOUT)
                .setSocketTimeout(SOCKET_TIMEOUT)
                .build();
        return HttpClients.custom()
                .setConnectionManager(cm)
                .setDefaultRequestConfig(requestConfig)
                .setRetryHandler(httpRequestRetryHandler)
                .build();
    }

    /**
     * GET（连接池默认超时）；仅在 HTTP 200 时返回正文。存量地区等调用保留此语义。
     */
    public static String doGet(String url, Map<String, String> param) {
        CloseableHttpClient client = getHttpClient();
        String resultString = "";
        CloseableHttpResponse response = null;
        try {
            URIBuilder builder = new URIBuilder(url);
            if (param != null) {
                for (Map.Entry<String, String> entry : param.entrySet()) {
                    builder.addParameter(entry.getKey(), entry.getValue());
                }
            }
            HttpGet httpGet = new HttpGet(builder.build());
            response = client.execute(httpGet);
            if (response.getStatusLine().getStatusCode() == 200) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
            }
        } catch (Exception e) {
            log.error("get请求错误", e);
        } finally {
            closeQuietly(response);
        }
        return resultString;
    }

    /** Auth / 三方登录默认超时 GET（无 query、无 headers）。 */
    public static String doGet(String url) {
        return doGet(url, null, null, AUTH_CONNECT_TIMEOUT_MS, AUTH_READ_TIMEOUT_MS);
    }

    /**
     * GET：可带 params/headers 与显式超时。仅 2xx 返回正文；非 2xx、IO / 超时均向上抛
     * （对齐原 xkcoding 客户端语义）。
     */
    public static String doGet(
            String url, Map<String, String> params, Map<String, String> headers, int connectMs, int readMs) {
        CloseableHttpResponse response = null;
        try {
            URIBuilder builder = new URIBuilder(url);
            if (params != null) {
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    builder.addParameter(entry.getKey(), entry.getValue());
                }
            }
            HttpGet httpGet = new HttpGet(builder.build());
            httpGet.setConfig(requestConfig(connectMs, readMs));
            applyHeaders(httpGet, headers);
            response = getHttpClient().execute(httpGet);
            requireSuccess(response);
            return readEntity(response, StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("get请求错误", e);
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            closeQuietly(response);
        }
    }

    /**
     * GET：显式超时与编码（ConnectServiceImpl 等）。
     * 非 2xx 抛错，对齐原 {@code HttpURLConnection#getInputStream} 对错误状态的失败语义。
     */
    public static String doGet(String url, String encoding, int connectMs, int readMs) {
        Charset charset = Charset.forName(encoding);
        CloseableHttpResponse response = null;
        try {
            HttpGet httpGet = new HttpGet(URI.create(url));
            httpGet.setConfig(requestConfig(connectMs, readMs));
            response = getHttpClient().execute(httpGet);
            int status = response.getStatusLine().getStatusCode();
            if (status < 200 || status >= 300) {
                throw new RuntimeException("HTTP " + status);
            }
            return readEntity(response, charset);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            closeQuietly(response);
        }
    }

    /** Auth 默认超时的空 body POST；失败抛错（对齐原 simple-http）。 */
    public static String doPost(String url) {
        CloseableHttpResponse response = null;
        try {
            HttpPost httpPost = new HttpPost(URI.create(url));
            httpPost.setConfig(requestConfig(AUTH_CONNECT_TIMEOUT_MS, AUTH_READ_TIMEOUT_MS));
            response = getHttpClient().execute(httpPost);
            requireSuccess(response);
            return readEntity(response, StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("请求异常", e);
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            closeQuietly(response);
        }
    }

    /** Auth 默认超时的 JSON POST（字符串 body）。 */
    public static String doPostJson(String url, String jsonBody) {
        return doPostJson(url, jsonBody, null, AUTH_CONNECT_TIMEOUT_MS, AUTH_READ_TIMEOUT_MS);
    }

    /** 长超时 JSON POST；非 2xx、IO / 超时等失败抛错，成功正文 {@code trim}。 */
    public static String doPostWithJson(String url, Object body) {
        return doPostJson(
                url, JsonUtil.toJson(body), null, LONG_CONNECT_TIMEOUT_MS, LONG_READ_TIMEOUT_MS);
    }

    /** 长超时 JSON POST（Map 便捷重载）。 */
    public static String doPostWithJson(String url, Map<String, String> jsonParameters) {
        return doPostWithJson(url, (Object) jsonParameters);
    }

    /**
     * POST JSON：可带头与显式超时。{@code jsonBody == null} 时发空 body（仍可带 Content-Type）。
     * 非 2xx、IO / 超时等失败向上抛（对齐原 xkcoding 实例 {@code post}）；成功正文 {@code trim}。
     */
    public static String doPostJson(
            String url, String jsonBody, Map<String, String> headers, int connectMs, int readMs) {
        return executeJsonPost(url, jsonBody, headers, connectMs, readMs);
    }

    /**
     * GET 原始字节（微信二维码图片等）。长超时；非 2xx 抛错。
     */
    public static byte[] doGetBytes(String url) {
        return doGetBytes(url, LONG_CONNECT_TIMEOUT_MS, LONG_READ_TIMEOUT_MS);
    }

    /** GET 原始字节，显式超时。 */
    public static byte[] doGetBytes(String url, int connectMs, int readMs) {
        CloseableHttpResponse response = null;
        try {
            HttpGet httpGet = new HttpGet(URI.create(url));
            httpGet.setConfig(requestConfig(connectMs, readMs));
            response = getHttpClient().execute(httpGet);
            requireSuccess(response);
            return readEntityBytes(response);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("get字节请求错误", e);
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            closeQuietly(response);
        }
    }

    /**
     * POST JSON 并返回原始字节（微信小程序码接口成功时返回图片流）。长超时；非 2xx 抛错。
     */
    public static byte[] doPostJsonBytes(String url, String jsonBody) {
        return doPostJsonBytes(url, jsonBody, LONG_CONNECT_TIMEOUT_MS, LONG_READ_TIMEOUT_MS);
    }

    /** POST JSON → 原始字节，显式超时。 */
    public static byte[] doPostJsonBytes(String url, String jsonBody, int connectMs, int readMs) {
        return doPostJsonBinary(url, jsonBody, connectMs, readMs).body();
    }

    /** POST JSON 并返回原始字节和 Content-Type。长超时；非 2xx 抛错。 */
    public static BinaryResponse doPostJsonBinary(String url, String jsonBody) {
        return doPostJsonBinary(url, jsonBody, LONG_CONNECT_TIMEOUT_MS, LONG_READ_TIMEOUT_MS);
    }

    /** POST JSON → 原始字节 + Content-Type，显式超时。 */
    public static BinaryResponse doPostJsonBinary(String url, String jsonBody, int connectMs, int readMs) {
        CloseableHttpResponse response = null;
        try {
            HttpPost httpPost = new HttpPost(URI.create(url));
            httpPost.setConfig(requestConfig(connectMs, readMs));
            httpPost.setHeader("Accept", "*/*");
            if (jsonBody != null) {
                httpPost.setEntity(new StringEntity(
                        jsonBody, ContentType.create("application/json", StandardCharsets.UTF_8)));
            } else {
                httpPost.setHeader("Content-Type", "application/json; charset=utf-8");
            }
            response = getHttpClient().execute(httpPost);
            requireSuccess(response);
            return new BinaryResponse(readEntityBytes(response), contentType(response));
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("post字节请求错误", e);
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            closeQuietly(response);
        }
    }

    /**
     * GET 二进制并带回 Content-Type（微信媒体拉图等）。长超时；非 2xx 抛错。
     */
    public static BinaryResponse doGetBinary(String url) {
        return doGetBinary(url, LONG_CONNECT_TIMEOUT_MS, LONG_READ_TIMEOUT_MS);
    }

    /** GET 二进制 + Content-Type，显式超时。 */
    public static BinaryResponse doGetBinary(String url, int connectMs, int readMs) {
        CloseableHttpResponse response = null;
        try {
            HttpGet httpGet = new HttpGet(URI.create(url));
            httpGet.setConfig(requestConfig(connectMs, readMs));
            response = getHttpClient().execute(httpGet);
            requireSuccess(response);
            return new BinaryResponse(readEntityBytes(response), contentType(response));
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("get二进制请求错误", e);
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            closeQuietly(response);
        }
    }

    /** POST {@code application/x-www-form-urlencoded}（Map 参数）。失败抛错；调用方负责记录/处理。 */
    public static String doPostForm(String url, Map<String, String> form, Map<String, String> headers) {
        return executeFormPost(url, encodeForm(form), headers, CONNECT_TIMEOUT, SOCKET_TIMEOUT);
    }

    /** POST 已编码的 form body。失败抛错；成功返回正文。使用默认连接池超时；不再 trust-all。 */
    public static String doPostFormBody(String url, String formBody, Map<String, String> headers) {
        return executeFormPost(url, formBody, headers, CONNECT_TIMEOUT, SOCKET_TIMEOUT);
    }

    /**
     * POST multipart 单文件字段（微信媒体上传）。长超时；非 2xx 抛错。
     */
    public static String doPostMultipartFile(
            String url, String fieldName, String filename, String contentType, byte[] fileBytes) {
        String boundary = "----WebKitFormBoundaryOYXo8heIv9pgpGjT";
        CloseableHttpResponse response = null;
        try {
            HttpPost httpPost = new HttpPost(URI.create(url));
            httpPost.setConfig(requestConfig(LONG_CONNECT_TIMEOUT_MS, LONG_READ_TIMEOUT_MS));
            byte[] prefix = ("--" + boundary + "\r\n"
                            + "Content-Disposition: form-data; name=\""
                            + fieldName
                            + "\"; filename=\""
                            + filename
                            + "\"\r\n"
                            + "Content-Type: "
                            + contentType
                            + "\r\n\r\n")
                    .getBytes(StandardCharsets.UTF_8);
            byte[] suffix = ("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8);
            httpPost.setEntity(new MultipartFileEntity(prefix, fileBytes, suffix));
            httpPost.setHeader("Content-Type", "multipart/form-data; boundary=" + boundary);
            response = getHttpClient().execute(httpPost);
            requireSuccess(response);
            return readEntity(response, StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("multipart 请求错误", e);
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            closeQuietly(response);
        }
    }

    /** GET/媒体拉取返回：正文 + Content-Type。 */
    public record BinaryResponse(byte[] body, String contentType) {}

    /** multipart 单文件实体：分三段直接写出，不再把整个文件复制进 ByteArrayOutputStream。 */
    private static final class MultipartFileEntity extends AbstractHttpEntity {
        private final byte[] prefix;
        private final byte[] fileBytes;
        private final byte[] suffix;

        private MultipartFileEntity(byte[] prefix, byte[] fileBytes, byte[] suffix) {
            this.prefix = prefix;
            this.fileBytes = fileBytes == null ? new byte[0] : fileBytes;
            this.suffix = suffix;
        }

        @Override
        public boolean isRepeatable() {
            return true;
        }

        @Override
        public long getContentLength() {
            return (long) prefix.length + fileBytes.length + suffix.length;
        }

        @Override
        public InputStream getContent() {
            return new SequenceInputStream(
                    new SequenceInputStream(new ByteArrayInputStream(prefix), new ByteArrayInputStream(fileBytes)),
                    new ByteArrayInputStream(suffix));
        }

        @Override
        public void writeTo(OutputStream outStream) throws IOException {
            outStream.write(prefix);
            outStream.write(fileBytes);
            outStream.write(suffix);
        }

        @Override
        public boolean isStreaming() {
            return false;
        }
    }

    private static String executeFormPost(
            String url,
            String formBody,
            Map<String, String> headers,
            int connectMs,
            int readMs) {
        CloseableHttpResponse response = null;
        try {
            HttpPost httpPost = new HttpPost(URI.create(url));
            httpPost.setConfig(requestConfig(connectMs, readMs));
            applyHeaders(httpPost, headers);
            if (headers == null || !containsIgnoreCase(headers, "Content-Type")) {
                httpPost.setHeader("Content-Type", "application/x-www-form-urlencoded");
            }
            if (formBody != null) {
                // 不用 StringEntity(ContentType)，避免盖掉调用方已设的 Content-Type / 鉴权头组合
                httpPost.setEntity(new StringEntity(formBody, StandardCharsets.UTF_8));
            }
            response = getHttpClient().execute(httpPost);
            if (!isSuccess(response)) {
                String errorBody = readEntity(response, StandardCharsets.UTF_8);
                log.error(
                        "form 请求未成功，status={}，body={}",
                        response.getStatusLine().getStatusCode(),
                        abbreviate(errorBody));
                requireSuccess(response);
            }
            return readEntity(response, StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("form 请求异常", e);
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            closeQuietly(response);
        }
    }

    /**
     * 按快递鸟旧实现原样拼接 {@code k=v&k2=v2}（调用方自行编码 value）；不做二次 URL 编码。
     */
    private static String encodeForm(Map<String, String> form) {
        if (form == null || form.isEmpty()) {
            return "";
        }
        StringBuilder param = new StringBuilder();
        for (Map.Entry<String, String> entry : form.entrySet()) {
            if (param.length() > 0) {
                param.append('&');
            }
            param.append(entry.getKey() == null ? "" : entry.getKey());
            param.append('=');
            param.append(entry.getValue() == null ? "" : entry.getValue());
        }
        return param.toString();
    }

    private static String executeJsonPost(
            String url,
            String jsonBody,
            Map<String, String> headers,
            int connectMs,
            int readMs) {
        CloseableHttpResponse response = null;
        try {
            HttpPost httpPost = new HttpPost(URI.create(url));
            httpPost.setConfig(requestConfig(connectMs, readMs));
            if (headers == null || !containsIgnoreCase(headers, "Accept")) {
                httpPost.setHeader("Accept", "application/json");
            }
            applyHeaders(httpPost, headers);
            if (jsonBody != null) {
                // 与原 HttpURLConnection「application/json; charset=utf-8」对齐
                httpPost.setEntity(new StringEntity(
                        jsonBody, ContentType.create("application/json", StandardCharsets.UTF_8)));
            } else if (headers == null || !containsIgnoreCase(headers, "Content-Type")) {
                httpPost.setHeader("Content-Type", "application/json; charset=utf-8");
            }
            response = getHttpClient().execute(httpPost);
            requireSuccess(response);
            String body = readEntity(response, StandardCharsets.UTF_8);
            return body == null ? null : body.trim();
        } catch (Exception e) {
            log.error("请求异常", e);
            if (e instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            closeQuietly(response);
        }
    }

    private static RequestConfig requestConfig(int connectMs, int readMs) {
        return RequestConfig.custom()
                .setConnectionRequestTimeout(CONNECTION_REQUEST_TIMEOUT)
                .setConnectTimeout(connectMs)
                .setSocketTimeout(readMs)
                .build();
    }

    private static void applyHeaders(HttpRequest request, Map<String, String> headers) {
        if (headers == null || headers.isEmpty()) {
            return;
        }
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            if (entry.getKey() != null) {
                request.addHeader(entry.getKey(), entry.getValue());
            }
        }
    }

    private static boolean containsIgnoreCase(Map<String, String> headers, String name) {
        for (String key : headers.keySet()) {
            if (key != null && key.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    private static String readEntity(CloseableHttpResponse response, Charset charset) throws IOException {
        HttpEntity entity = response.getEntity();
        if (entity == null) {
            return "";
        }
        return EntityUtils.toString(entity, charset);
    }

    private static byte[] readEntityBytes(CloseableHttpResponse response) throws IOException {
        HttpEntity entity = response.getEntity();
        if (entity == null) {
            return new byte[0];
        }
        return EntityUtils.toByteArray(entity);
    }

    private static boolean isSuccess(CloseableHttpResponse response) {
        int status = response.getStatusLine().getStatusCode();
        return status >= 200 && status < 300;
    }

    private static void requireSuccess(CloseableHttpResponse response) {
        if (!isSuccess(response)) {
            throw new IllegalStateException("HTTP " + response.getStatusLine().getStatusCode());
        }
    }

    private static String contentType(CloseableHttpResponse response) {
        Header header = response.getFirstHeader("Content-Type");
        return header == null ? null : header.getValue();
    }

    private static String abbreviate(String text) {
        if (text == null || text.length() <= 512) {
            return text;
        }
        return text.substring(0, 512) + "...";
    }

    private static void closeQuietly(CloseableHttpResponse response) {
        if (response == null) {
            return;
        }
        try {
            response.close();
        } catch (IOException e) {
            log.error("关闭响应失败", e);
        }
    }
}
