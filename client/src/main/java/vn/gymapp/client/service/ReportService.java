package vn.gymapp.client.service;

import java.io.IOException;
import java.util.List;
import vn.gymapp.client.dto.response.report.EquipmentResponse;
import vn.gymapp.client.dto.response.report.MonthlyReportResponse;

public interface ReportService {
    MonthlyReportResponse report(String month) throws IOException;

    List<EquipmentResponse> equipment() throws IOException;
}
