package cn.breeze.modules.payment.kit.core.http;

import cn.breeze.modules.payment.kit.core.PaymentHttpResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;

/**
 * Http 代理类（JDK HttpClient，替代原 Hutool HttpRequest）。
 *
 * @author Chopper
 * @since 2021-01-25 15:10
 */
public abstract class AbstractHttpDelegate {

    private static final Duration TIMEOUT = Duration.ofSeconds(60);

    private static final HttpClient DEFAULT_CLIENT =
            HttpClient.newBuilder().connectTimeout(TIMEOUT).build();

    /**
     * get 请求
     *
     * @param url 请求url
     * @return {@link String} 请求返回的结果
     */
    public String get(String url) {
        return send(DEFAULT_CLIENT, "GET", url, null, null, null).body();
    }

    /**
     * get 请求
     *
     * @param url      请求url
     * @param paramMap 请求参数
     * @return {@link String} 请求返回的结果
     */
    public String get(String url, Map<String, Object> paramMap) {
        return send(DEFAULT_CLIENT, "GET", appendQuery(url, paramMap), null, null, null)
                .body();
    }

    /**
     * get 请求
     *
     * @param url      请求url
     * @param paramMap 请求参数
     * @param headers  请求头
     * @return {@link PaymentHttpResponse} 请求返回的结果
     */
    public PaymentHttpResponse get(String url, Map<String, Object> paramMap, Map<String, String> headers) {
        return toPayment(send(DEFAULT_CLIENT, "GET", appendQuery(url, paramMap), headers, null, null));
    }

    /**
     * post 请求
     *
     * @param url  请求url
     * @param data 请求参数
     * @return {@link String} 请求返回的结果
     */
    public String post(String url, String data) {
        return send(DEFAULT_CLIENT, "POST", url, null, data, "text/plain;charset=UTF-8")
                .body();
    }

    /**
     * post 请求
     *
     * @param url      请求url
     * @param paramMap 请求参数
     * @return {@link String} 请求返回的结果
     */
    public String post(String url, Map<String, Object> paramMap) {
        String body = toFormBody(paramMap);
        return send(DEFAULT_CLIENT, "POST", url, null, body, "application/x-www-form-urlencoded;charset=UTF-8")
                .body();
    }

    /**
     * post 请求
     *
     * @param url      请求url
     * @param paramMap 请求参数
     * @param headers  请求头
     * @return {@link PaymentHttpResponse}  请求返回的结果
     */
    public PaymentHttpResponse post(String url, Map<String, Object> paramMap, Map<String, String> headers) {
        String body = toFormBody(paramMap);
        return toPayment(
                send(DEFAULT_CLIENT, "POST", url, headers, body, "application/x-www-form-urlencoded;charset=UTF-8"));
    }

    /**
     * post 请求
     *
     * @param url     请求url
     * @param data    请求参数
     * @param headers 请求头
     * @return {@link PaymentHttpResponse}  请求返回的结果
     */
    public PaymentHttpResponse post(String url, String data, Map<String, String> headers) {
        return toPayment(send(DEFAULT_CLIENT, "POST", url, headers, data, contentTypeOrDefault(headers)));
    }

    /**
     * patch 请求
     *
     * @param url      请求url
     * @param paramMap 请求参数
     * @param headers  请求头
     * @return {@link PaymentHttpResponse}  请求返回的结果
     */
    public PaymentHttpResponse patch(String url, Map<String, Object> paramMap, Map<String, String> headers) {
        String body = toFormBody(paramMap);
        return toPayment(
                send(DEFAULT_CLIENT, "PATCH", url, headers, body, "application/x-www-form-urlencoded;charset=UTF-8"));
    }

    /**
     * patch 请求
     *
     * @param url     请求url
     * @param data    请求参数
     * @param headers 请求头
     * @return {@link PaymentHttpResponse}  请求返回的结果
     */
    public PaymentHttpResponse patch(String url, String data, Map<String, String> headers) {
        return toPayment(send(DEFAULT_CLIENT, "PATCH", url, headers, data, contentTypeOrDefault(headers)));
    }

    /**
     * delete 请求
     *
     * @param url      请求url
     * @param paramMap 请求参数
     * @param headers  请求头
     * @return {@link PaymentHttpResponse}  请求返回的结果
     */
    public PaymentHttpResponse delete(String url, Map<String, Object> paramMap, Map<String, String> headers) {
        String body = toFormBody(paramMap);
        return toPayment(
                send(DEFAULT_CLIENT, "DELETE", url, headers, body, "application/x-www-form-urlencoded;charset=UTF-8"));
    }

    /**
     * delete 请求
     *
     * @param url     请求url
     * @param data    请求参数
     * @param headers 请求头
     * @return {@link PaymentHttpResponse}  请求返回的结果
     */
    public PaymentHttpResponse delete(String url, String data, Map<String, String> headers) {
        return toPayment(send(DEFAULT_CLIENT, "DELETE", url, headers, data, contentTypeOrDefault(headers)));
    }

    /**
     * put 请求
     *
     * @param url      请求url
     * @param paramMap 请求参数
     * @param headers  请求头
     * @return {@link PaymentHttpResponse}  请求返回的结果
     */
    public PaymentHttpResponse put(String url, Map<String, Object> paramMap, Map<String, String> headers) {
        String body = toFormBody(paramMap);
        return toPayment(
                send(DEFAULT_CLIENT, "PUT", url, headers, body, "application/x-www-form-urlencoded;charset=UTF-8"));
    }

    /**
     * put 请求
     *
     * @param url     请求url
     * @param data    请求参数
     * @param headers 请求头
     * @return {@link PaymentHttpResponse}  请求返回的结果
     */
    public PaymentHttpResponse put(String url, String data, Map<String, String> headers) {
        return toPayment(send(DEFAULT_CLIENT, "PUT", url, headers, data, contentTypeOrDefault(headers)));
    }

    /**
     * 上传文件
     *
     * @param url      请求url
     * @param data     请求参数
     * @param certPath 证书路径
     * @param certPass 证书密码
     * @param filePath 上传文件路径
     * @param protocol 协议
     * @return {@link String}  请求返回的结果
     */
    public String upload(String url, String data, String certPath, String certPass, String filePath, String protocol) {
        try {
            File file = new File(filePath);
            String boundary = "boundary";
            byte[] fileBytes = Files.readAllBytes(file.toPath());
            String preamble = "--" + boundary + "\r\n"
                    + "Content-Disposition: form-data; name=\"meta\"\r\n\r\n"
                    + data + "\r\n"
                    + "--" + boundary + "\r\n"
                    + "Content-Disposition: form-data; name=\"file\"; filename=\""
                    + file.getName() + "\"\r\n"
                    + "Content-Type: application/octet-stream\r\n\r\n";
            String epilogue = "\r\n--" + boundary + "--\r\n";
            byte[] prefix = preamble.getBytes(StandardCharsets.UTF_8);
            byte[] suffix = epilogue.getBytes(StandardCharsets.UTF_8);
            byte[] body = new byte[prefix.length + fileBytes.length + suffix.length];
            System.arraycopy(prefix, 0, body, 0, prefix.length);
            System.arraycopy(fileBytes, 0, body, prefix.length, fileBytes.length);
            System.arraycopy(suffix, 0, body, prefix.length + fileBytes.length, suffix.length);

            Map<String, String> headers = Map.of("Content-Type", "multipart/form-data;boundary=\"" + boundary + "\"");
            HttpClient client = clientWithCert(protocol, certPass, certPath, null);
            return sendBytes(client, "POST", url, headers, body).body();
        } catch (IOException | GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 上传文件
     *
     * @param url      请求url
     * @param data     请求参数
     * @param certPath 证书路径
     * @param certPass 证书密码
     * @param filePath 上传文件路径
     * @return {@link String}  请求返回的结果
     */
    public String upload(String url, String data, String certPath, String certPass, String filePath) {
        return upload(url, data, certPath, certPass, filePath, "TLSv1");
    }

    /**
     * post 请求
     *
     * @param url      请求url
     * @param data     请求参数
     * @param certPath 证书路径
     * @param certPass 证书密码
     * @param protocol 协议
     * @return {@link String} 请求返回的结果
     */
    public String post(String url, String data, String certPath, String certPass, String protocol) {
        try {
            HttpClient client = clientWithCert(protocol, certPass, certPath, null);
            return send(client, "POST", url, null, data, "application/json;charset=UTF-8")
                    .body();
        } catch (IOException | GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * post 请求
     *
     * @param url      请求url
     * @param data     请求参数
     * @param certPath 证书路径
     * @param certPass 证书密码
     * @return {@link String} 请求返回的结果
     */
    public String post(String url, String data, String certPath, String certPass) {
        return post(url, data, certPath, certPass, "TLSv1");
    }

    /**
     * post 请求
     *
     * @param url      请求url
     * @param data     请求参数
     * @param certFile 证书文件输入流
     * @param certPass 证书密码
     * @param protocol 协议
     * @return {@link String} 请求返回的结果
     */
    public String post(String url, String data, InputStream certFile, String certPass, String protocol) {
        try {
            HttpClient client = clientWithCert(protocol, certPass, null, certFile);
            return send(client, "POST", url, null, data, "application/json;charset=UTF-8")
                    .body();
        } catch (IOException | GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * post 请求
     *
     * @param url      请求url
     * @param data     请求参数
     * @param certFile 证书文件输入流
     * @param certPass 证书密码
     * @return {@link String} 请求返回的结果
     */
    public String post(String url, String data, InputStream certFile, String certPass) {
        return post(url, data, certFile, certPass, "TLSv1");
    }

    private static PaymentHttpResponse toPayment(HttpResponse<String> httpResponse) {
        PaymentHttpResponse response = new PaymentHttpResponse();
        response.setBody(httpResponse.body());
        response.setStatus(httpResponse.statusCode());
        Map<String, List<String>> headers = new LinkedHashMap<>();
        httpResponse.headers().map().forEach((k, v) -> headers.put(k, new ArrayList<>(v)));
        response.setHeaders(headers);
        return response;
    }

    private static HttpResponse<String> send(
            HttpClient client,
            String method,
            String url,
            Map<String, String> headers,
            String body,
            String contentType) {
        try {
            HttpRequest.Builder builder =
                    HttpRequest.newBuilder(URI.create(url)).timeout(TIMEOUT);
            if (headers != null) {
                headers.forEach(builder::header);
            }
            boolean hasContentType =
                    headers != null && headers.keySet().stream().anyMatch(h -> h.equalsIgnoreCase("Content-Type"));
            if (contentType != null && !hasContentType) {
                builder.header("Content-Type", contentType);
            }
            HttpRequest.BodyPublisher publisher = body == null
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8);
            builder.method(method, publisher);
            return client.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static HttpResponse<String> sendBytes(
            HttpClient client, String method, String url, Map<String, String> headers, byte[] body) {
        try {
            HttpRequest.Builder builder =
                    HttpRequest.newBuilder(URI.create(url)).timeout(TIMEOUT);
            if (headers != null) {
                headers.forEach(builder::header);
            }
            builder.method(method, HttpRequest.BodyPublishers.ofByteArray(body));
            return client.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static HttpClient clientWithCert(String protocol, String certPass, String certPath, InputStream certFile)
            throws GeneralSecurityException, IOException {
        SSLContext sslContext = SSLContext.getInstance(protocol);
        sslContext.init(getKeyManager(certPass, certPath, certFile), null, new SecureRandom());
        return HttpClient.newBuilder()
                .connectTimeout(TIMEOUT)
                .sslContext(sslContext)
                .build();
    }

    private static KeyManager[] getKeyManager(String certPass, String certPath, InputStream certFile)
            throws GeneralSecurityException, IOException {
        KeyStore clientStore = KeyStore.getInstance("PKCS12");
        if (certFile != null) {
            clientStore.load(certFile, certPass.toCharArray());
        } else {
            try (InputStream in = new FileInputStream(certPath)) {
                clientStore.load(in, certPass.toCharArray());
            }
        }
        KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(clientStore, certPass.toCharArray());
        return kmf.getKeyManagers();
    }

    private static String appendQuery(String url, Map<String, Object> paramMap) {
        if (paramMap == null || paramMap.isEmpty()) {
            return url;
        }
        String query = toFormBody(paramMap);
        return url + (url.contains("?") ? "&" : "?") + query;
    }

    private static String toFormBody(Map<String, Object> paramMap) {
        if (paramMap == null || paramMap.isEmpty()) {
            return "";
        }
        StringJoiner joiner = new StringJoiner("&");
        for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
            if (entry.getKey() == null) {
                continue;
            }
            String value = entry.getValue() == null ? "" : String.valueOf(entry.getValue());
            joiner.add(encode(entry.getKey()) + "=" + encode(value));
        }
        return joiner.toString();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String contentTypeOrDefault(Map<String, String> headers) {
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                if (entry.getKey() != null && entry.getKey().equalsIgnoreCase("Content-Type")) {
                    return entry.getValue();
                }
            }
        }
        return "application/json;charset=UTF-8";
    }
}
