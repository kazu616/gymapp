package vn.gymapp.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.controller.dto.request.auth.BranchSelectionRequest;
import vn.gymapp.backend.controller.dto.request.auth.LoginRequest;
import vn.gymapp.backend.controller.dto.response.auth.SessionResponse;
import vn.gymapp.backend.controller.security.CurrentSession;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.service.account.AccessService;

@RestController
@RequestMapping("/api/session")
public class SessionController {
    private final AccessService access;
    private final CurrentSession currentSession;

    public SessionController(AccessService access, CurrentSession currentSession) {
        this.access = access;
        this.currentSession = currentSession;
    }

    @PostMapping
    public SessionResponse login(@RequestBody LoginRequest form, HttpServletRequest request) {
        if (form.username() == null || form.username().isBlank() || form.password() == null || form.password().isEmpty()) {
            throw Problem.invalid("Vui lòng nhập tên đăng nhập và mật khẩu.");
        }
        SessionUser user = access.login(form.username(), form.password());
        currentSession.start(request, user);
        return SessionResponse.from(user);
    }

    @GetMapping
    public SessionResponse session(HttpServletRequest request) {
        SessionUser user = currentSession.current(request);
        return SessionResponse.from(user);
    }

    @PostMapping("/branch")
    public SessionResponse selectBranch(@RequestBody BranchSelectionRequest form, HttpServletRequest request) {
        if (form.branchId() != null && form.branchId() <= 0) throw Problem.invalid("Mã chi nhánh không hợp lệ.");
        SessionUser user = currentSession.selectBranch(request, form.branchId());
        return SessionResponse.from(user);
    }

    @DeleteMapping
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        currentSession.end(request);
        return ResponseEntity.noContent().build();
    }
}
