package vn.gymapp.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.controller.dto.request.attendance.ScanRequest;
import vn.gymapp.backend.controller.dto.response.attendance.ScanResponse;
import vn.gymapp.backend.controller.dto.response.attendance.WorkAttendanceResponse;
import vn.gymapp.backend.controller.security.CurrentSession;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.service.account.AccessService;
import vn.gymapp.backend.service.attendance.AttendanceService;
import vn.gymapp.backend.service.attendance.WorkAttendanceService;

@RestController
@RequestMapping("/api")
public class AttendanceController {
    private final CurrentSession currentSession;
    private final AccessService access;
    private final AttendanceService attendance;
    private final WorkAttendanceService workAttendance;

    public AttendanceController(CurrentSession currentSession, AccessService access, AttendanceService attendance, WorkAttendanceService workAttendance) {
        this.currentSession = currentSession;
        this.access = access;
        this.attendance = attendance;
        this.workAttendance = workAttendance;
    }

    @PostMapping("/attendance/scan")
    public ScanResponse scan(@RequestBody ScanRequest form, HttpServletRequest request) {
        SessionUser user = currentSession.current(request);
        access.sell(user);
        String code = form.code() == null ? form.nfcUid() : form.code();
        if (code == null || code.isBlank()) throw Problem.invalid("Vui lòng nhập mã ra vào.");
        return ScanResponse.from(attendance.scan(user, code));
    }

    @GetMapping("/me/attendance")
    public WorkAttendanceResponse ownAttendance(@RequestParam(required=false) String month, HttpServletRequest request) {
        return WorkAttendanceResponse.from(workAttendance.month(currentSession.current(request), month));
    }

    @PostMapping("/me/attendance/scan")
    public ScanResponse clock(HttpServletRequest request) {
        return ScanResponse.from(workAttendance.clock(currentSession.current(request)));
    }
}
