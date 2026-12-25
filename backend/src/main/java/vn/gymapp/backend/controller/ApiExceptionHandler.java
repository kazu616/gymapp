package vn.gymapp.backend.controller;

import java.time.DateTimeException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.controller.dto.response.common.ErrorResponse;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.enums.ErrorCode;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(Problem.class)
    public ResponseEntity<ErrorResponse> problem(Problem e) {
        return ResponseEntity.status(e.status).body(new ErrorResponse(e.code.name(), e.getMessage()));
    }

    @ExceptionHandler({IllegalArgumentException.class,DateTimeException.class,org.springframework.http.converter.HttpMessageNotReadableException.class})
    public ResponseEntity<ErrorResponse> invalid(RuntimeException e) {
        return ResponseEntity.badRequest().body(new ErrorResponse(ErrorCode.INVALID_INPUT.name(), "Dữ liệu nhập không đúng định dạng."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> conflict(DataIntegrityViolationException e) {
        if (String.valueOf(e.getMostSpecificCause().getMessage()).contains("uq_member_branch_cccd"))
            return ResponseEntity.status(409).body(new ErrorResponse(ErrorCode.DATA_CONFLICT.name(),
                    "Số CCCD đã được sử dụng tại chi nhánh này."));
        return ResponseEntity.status(409).body(new ErrorResponse(ErrorCode.DATA_CONFLICT.name(), "Dữ liệu bị trùng, thiếu hoặc có liên kết cần giữ."));
    }
}
