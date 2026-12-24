package vn.gymapp.client.repository;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

final class RequestPath {
    private RequestPath() {}

    static String encodeQueryValue(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    static String pathSegment(String value) {
        if (value == null || !value.matches("[a-zA-Z0-9_-]+")) {
            throw new IllegalArgumentException("Thành phần đường dẫn không hợp lệ.");
        }
        return value;
    }
}
