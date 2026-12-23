package vn.gymapp.backend.service;

public class Problem extends RuntimeException {
    public final int status;
    public final String code;

    public Problem(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public static Problem invalid(String message) { return new Problem(400, "INVALID_INPUT", message); }
    public static Problem missing(String message) { return new Problem(404, "NOT_FOUND", message); }
    public static Problem conflict(String message) { return new Problem(409, "CONFLICT", message); }
    public static Problem forbidden() { return new Problem(403, "FORBIDDEN", "Bạn không có quyền thực hiện thao tác này."); }
}
