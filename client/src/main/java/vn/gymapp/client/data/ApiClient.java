package vn.gymapp.client.data;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.util.Map;

public final class ApiClient {
    private final URI base;
    private final Duration timeout;
    private final ObjectMapper json=new ObjectMapper();
    private final CookieManager cookies=new CookieManager(null,CookiePolicy.ACCEPT_ORIGINAL_SERVER);
    private final HttpClient client;

    public ApiClient() {
        base=URI.create(required("GYM_CLIENT_API_URL").replaceAll("/+$",""));
        if(!"http".equals(base.getScheme()) && !"https".equals(base.getScheme()))
            throw new IllegalArgumentException("GYM_CLIENT_API_URL phải là URL HTTP hoặc HTTPS.");
        timeout=Duration.ofSeconds(Long.parseLong(required("GYM_CLIENT_TIMEOUT_SECONDS")));
        if(timeout.isNegative() || timeout.isZero()) throw new IllegalArgumentException("Thời gian chờ phải dương.");
        client=HttpClient.newBuilder().cookieHandler(cookies).connectTimeout(timeout).build();
    }

    public JsonNode request(String method,String path,Map<String,?> body) throws IOException,InterruptedException {
        try {
            var builder=HttpRequest.newBuilder(URI.create(base.toString()+"/api"+path)).timeout(timeout)
                    .header("Accept","application/json");
            if(body!=null) builder.header("Content-Type","application/json");
            var payload=body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofByteArray(json.writeValueAsBytes(body));
            var response=client.send(builder.method(method,payload).build(),HttpResponse.BodyHandlers.ofByteArray());
            if(response.statusCode()==204) return json.nullNode();
            JsonNode data;
            try { data=json.readTree(response.body()); }
            catch(IOException e) { throw new IOException("Máy chủ trả dữ liệu không hợp lệ (HTTP "+response.statusCode()+").",e); }
            if(response.statusCode()>=400)
                throw new ApiError(response.statusCode(),data.path("code").asText(),data.path("message").asText("Lỗi HTTP "+response.statusCode()+"."));
            return data;
        } catch(HttpTimeoutException|ConnectException e) {
            throw new IOException("Không kết nối được backend. Hãy kiểm tra máy chủ và GYM_CLIENT_API_URL.",e);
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
