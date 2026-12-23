package vn.gymapp.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.controller.dto.response.report.EquipmentSummaryResponse;
import vn.gymapp.backend.controller.dto.response.report.ReportResponse;
import vn.gymapp.backend.controller.security.CurrentSession;
import vn.gymapp.backend.service.report.ReportService;

@RestController
@RequestMapping("/api")
public class ReportController {
    private final CurrentSession currentSession;
    private final ReportService reports;
    private final ObjectMapper mapper;

    public ReportController(CurrentSession currentSession, ReportService reports, ObjectMapper mapper) {
        this.currentSession = currentSession;
        this.reports = reports;
        this.mapper = mapper;
    }

    @GetMapping("/reports/month")
    public ReportResponse report(@RequestParam String month, HttpServletRequest request) {
        return mapper.convertValue(reports.month(currentSession.current(request), month), ReportResponse.class);
    }

    @GetMapping("/reports/equipment")
    public List<EquipmentSummaryResponse> equipment(HttpServletRequest request) {
        return reports.equipment(currentSession.current(request)).stream()
                .map(EquipmentSummaryResponse::from).toList();
    }
}
