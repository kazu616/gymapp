package vn.gymapp.client.data;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.ConnectException;
import java.net.UnknownHostException;
import java.util.concurrent.TimeUnit;
import okhttp3.JavaNetCookieJar;
import okhttp3.OkHttpClient;
import vn.gymapp.client.dto.response.ErrorResponse;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

public final class ApiClient {
    private final CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ORIGINAL_SERVER);
    private final ObjectMapper json = new ObjectMapper();
    private final GymApi endpoints;

    public ApiClient() {
        String base = required("GYM_CLIENT_API_URL").replaceAll("/+$", "");
        long timeout = Long.parseLong(required("GYM_CLIENT_TIMEOUT_SECONDS"));
        if (timeout <= 0) throw new IllegalArgumentException("Thời gian chờ phải dương.");
        var http = new OkHttpClient.Builder()
                .cookieJar(new JavaNetCookieJar(cookies))
                .callTimeout(timeout, TimeUnit.SECONDS)
                .connectTimeout(timeout, TimeUnit.SECONDS)
                .readTimeout(timeout, TimeUnit.SECONDS)
                .writeTimeout(timeout, TimeUnit.SECONDS)
                .retryOnConnectionFailure(false)
                .followRedirects(false)
                .build();
        endpoints = new Retrofit.Builder()
                .baseUrl(base + "/api/")
                .client(http)
                .addConverterFactory(JacksonConverterFactory.create(json))
                .validateEagerly(true)
                .build().create(GymApi.class);
    }

    public GymApi endpoints() { return endpoints; }

    public <T> T execute(Call<T> call) throws IOException {
        try {
            var response = call.execute();
            if (response.isSuccessful()) return response.body();
            int status = response.code();
            try (var body = response.errorBody()) {
                var error = body == null || body.contentLength() == 0 ? null
                        : json.readValue(body.bytes(), ErrorResponse.class);
                throw new ApiError(status, error == null || error.code() == null ? "" : error.code(),
                        error == null || error.message() == null ? "Lỗi HTTP " + status + "." : error.message());
            }
        } catch (JsonProcessingException e) {
            throw new IOException("Máy chủ trả dữ liệu không hợp lệ.", e);
        } catch (InterruptedIOException | ConnectException | UnknownHostException e) {
            throw new IOException("Không kết nối được backend. Hãy kiểm tra máy chủ và GYM_CLIENT_API_URL.", e);
        }
    }

    public void clearSession() { cookies.getCookieStore().removeAll(); }

    private String required(String name) {
        String value=System.getenv(name);
        if(value==null || value.isBlank()) throw new IllegalArgumentException("Thiếu biến môi trường "+name+".");
        return value;
    }

    public static final class ApiError extends IOException {
        public final int status;
        public final String code;
        public ApiError(int status,String code,String message) {
            super(message);
            this.status=status;
            this.code=code;
        }
    }
}
