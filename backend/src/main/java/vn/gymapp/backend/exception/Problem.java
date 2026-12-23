package vn.gymapp.backend.exception;

import vn.gymapp.backend.model.enums.ErrorCode;

public class Problem extends RuntimeException {
    public final int status;
    public final ErrorCode code;

    public Problem(int status, ErrorCode code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public static Problem invalid(String message) { return new Problem(400, ErrorCode.INVALID_INPUT, message); }
    public static Problem missing(String message) { return new Problem(404, ErrorCode.NOT_FOUND, message); }
    public static Problem conflict(String message) { return new Problem(409, ErrorCode.CONFLICT, message); }
    public static Problem forbidden() { return new Problem(403, ErrorCode.FORBIDDEN, "Bạn không có quyền thực hiện thao tác này."); }
}
