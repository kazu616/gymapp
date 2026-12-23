package vn.gymapp.client.data;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.ConnectException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.Objects;
import vn.gymapp.client.dto.response.common.ErrorResponse;

public final class ApiClient {
    private final String baseUrl;
    private final Duration timeout;
    private final CookieManager cookieManager;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ApiClient() {
        this(requiredEnvironmentVariable("GYM_CLIENT_API_URL"),
                Long.parseLong(requiredEnvironmentVariable("GYM_CLIENT_TIMEOUT_SECONDS")));
    }

    ApiClient(String serverUrl, long timeoutSeconds) {
        if (timeoutSeconds <= 0) {
            throw new IllegalArgumentException("Thời gian chờ phải dương.");
        }
        baseUrl = serverUrl.strip().replaceAll("/+$", "") + "/api/";
        timeout = Duration.ofSeconds(timeoutSeconds);
        cookieManager = new CookieManager(null, CookiePolicy.ACCEPT_ORIGINAL_SERVER);
        httpClient = HttpClient.newBuilder()
                .cookieHandler(cookieManager)
                .connectTimeout(timeout)
                .followRedirects(HttpClient.Redirect.NEVER)
                .version(HttpClient.Version.HTTP_1_1)
                .build();
    }

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Thiếu biến môi trường " + name + ".");
        }
        return value;
    }

    private HttpRequest.Builder createRequest(String path) {
        URI address = URI.create(baseUrl + path);
        return HttpRequest.newBuilder(address)
                .timeout(timeout)
                .header("Accept", "application/json");
    }

    private HttpRequest.BodyPublisher createJsonBody(Object body) throws IOException {
        byte[] json = objectMapper.writeValueAsBytes(body);
        return HttpRequest.BodyPublishers.ofByteArray(json);
    }

    public <ResponseType> ResponseType get(String path, Class<ResponseType> responseType) throws IOException {
        HttpRequest request = createRequest(path).GET().build();
        return sendRequest(request, responseType);
    }

    public <ResponseType> ResponseType post(String path, Object body, Class<ResponseType> responseType)
            throws IOException {
        HttpRequest request = createRequest(path)
                .header("Content-Type", "application/json")
                .POST(createJsonBody(body))
                .build();
        return sendRequest(request, responseType);
    }

    public <ResponseType> ResponseType postWithoutBody(String path, Class<ResponseType> responseType)
            throws IOException {
        HttpRequest request = createRequest(path)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        return sendRequest(request, responseType);
    }

    public void delete(String path) throws IOException {
        HttpRequest request = createRequest(path).DELETE().build();
        sendRequest(request, Void.class);
    }

    private <ResponseType> ResponseType sendRequest(HttpRequest request, Class<ResponseType> responseType)
            throws IOException {
        HttpResponse<byte[]> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IOException("Yêu cầu đã bị ngắt.", exception);
        } catch (HttpTimeoutException exception) {
            throw new IOException("Máy chủ không phản hồi trong thời gian chờ.", exception);
        } catch (ConnectException exception) {
            throw new IOException("Không kết nối được backend. Hãy kiểm tra máy chủ và GYM_CLIENT_API_URL.", exception);
        }

        int status = response.statusCode();
        if (status < 200 || status >= 300) {
            throw readApiError(status, response.body());
        }
        if (responseType == Void.class) {
            return null;
        }
        try {
            return objectMapper.readValue(response.body(), responseType);
        } catch (JsonProcessingException exception) {
            throw new IOException("Máy chủ trả dữ liệu không hợp lệ.", exception);
        }
    }

    private ApiError readApiError(int status, byte[] body) {
        String defaultMessage = "Lỗi HTTP " + status + ".";
        try {
            ErrorResponse error = objectMapper.readValue(body, ErrorResponse.class);
            if (error != null) {
                String code = Objects.toString(error.code(), "");
                String message = Objects.toString(error.message(), defaultMessage);
                return new ApiError(status, code, message);
            }
        } catch (IOException exception) {
            // A proxy may return HTML or an empty body. Preserve the HTTP status.
        }
        return new ApiError(status, "", defaultMessage);
    }

    public void clearSession() {
        cookieManager.getCookieStore().removeAll();
    }

    public static final class ApiError extends IOException {
        public final int status;
        public final String code;

        public ApiError(int status, String code, String message) {
            super(message);
            this.status = status;
            this.code = code;
        }
    }
}
